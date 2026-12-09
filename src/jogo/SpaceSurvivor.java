package jogo;

import base.Jogo;
import cenario.Cenario;
import jogo.entidades.Nave;
import jogo.entidades.ObjetoJogo;
import jogo.entidades.Projetil;
import jogo.entidades.inimigos.Inimigo;
import jogo.entidades.obstaculos.Obstaculo;
import jogo.mecanicas.*;
import jogo.persistencia.GerenciadorRanking;
import telas.*;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SpaceSurvivor extends Jogo {

    //Constantes
    private static final int MARGEM_FORA_DA_TELA = 100;
    private static final int MARGEM_AVISO_INFERIOR = 100;
    private static final Font FONTE_AVISO = new Font("Arial", Font.BOLD, 20);
    private static final int PONTUACAO_FASE_2 = 1300;
    private static final int PONTUACAO_VITORIA = 1800;
    private static final int CHANCE_SPAWN_OBSTACULO = 20;
    private static final long COOLDOWN_TIRO_NAVE = 500_000_000L;
    private static final float OPACIDADE_MAXIMA_TRANSICAO = 1.0f;
    private static final int LIMITE_SORTEIO_PERCENTUAL = 100;

    //Dependências
    private final Dificuldade dificuldade = new Dificuldade();
    private final FabricaInimigos fabricaInimigos = new FabricaInimigos();
    private final FabricaObstaculo fabricaObstaculo = new FabricaObstaculo();
    private final Controles controles = new Controles();
    private final GerenciadorRanking gerenciadorRanking = new GerenciadorRanking();
    private final GeradorParticulas geradorParticulas = new GeradorParticulas();
    private final GerenciadorColisoes gerenciadorColisoes = new GerenciadorColisoes(geradorParticulas);
    private final Hud hud = new Hud();
    private final Random random = new Random();

    //Telas e cenário
    private TelaInicial telaInicial;
    private TelaFimDeJogo telaFimDeJogo;
    private TelaPausa telaPausa;
    private TelaFase1Concluida telaFase1Concluida;
    private TelaVitoria telaVitoria;
    private Cenario cenario;
    private GerenciadorPowerUps gerenciadorPowerUps;

    //Estado da partida
    private Nave nave;
    private EstadosDoJogo estado = EstadosDoJogo.MENU;
    private int faseAtual = 1;
    private int pontuacao = 0;
    private int framesDesdeUltimoSpawn = 0;
    private long instanteUltimoDisparo = 0;
    private boolean falhaAoSalvarRanking;
    private List<Integer> ranking = new ArrayList<>();

    //Entidades
    private final List<Projetil> projeteisJogador = new ArrayList<>();
    private final List<Inimigo> inimigos = new ArrayList<>();
    private final List<Obstaculo> obstaculos = new ArrayList<>();

    /**
     * Cria as telas, o cenário, o gerenciador de power-ups e a nave assim que o tamanho da janela é conhecido.
     *
     * @param largura largura da área de jogo
     * @param altura  altura da área de jogo
     */
    @Override
    public void inicializar(int largura, int altura) {
        super.inicializar(largura, altura);
        telaPausa = new TelaPausa(getLargura(), getAltura());
        telaInicial = new TelaInicial(getLargura(), getAltura());
        telaFimDeJogo = new TelaFimDeJogo(getLargura(), getAltura());
        telaFase1Concluida = new TelaFase1Concluida(getLargura(), getAltura());
        telaVitoria = new TelaVitoria(getLargura(), getAltura());
        cenario = new Cenario();
        gerenciadorPowerUps = new GerenciadorPowerUps(getAltura());
        nave = criarNaveNoCentro();
    }

    /**
     * Executado a cada quadro. Na transição e no fim de jogo só avança o efeito de opacidade;
     * durante a partida move a nave, os tiros, os inimigos, os power-ups e os obstáculos,
     * trata as colisões, verifica fim de jogo, vitória e troca de fase, e cria novos inimigos
     * e obstáculos conforme a dificuldade.
     */
    @Override
    public void atualizar() {

        if (estado == EstadosDoJogo.TRANSICAO) {
            telaInicial.aumentarOpacidade();

            if (telaInicial.getOpacidade() >= OPACIDADE_MAXIMA_TRANSICAO) {
                estado = EstadosDoJogo.JOGO_EM_ANDAMENTO;
            }

            return;
        }

        if (estado == EstadosDoJogo.FIM_DE_JOGO) {
            telaFimDeJogo.aumentarOpacidade();
            return;
        }

        if (estado != EstadosDoJogo.JOGO_EM_ANDAMENTO) {
            return;
        }

        framesDesdeUltimoSpawn++;
        moverNave();
        nave.guiarDirecaoNave(controles.getMouseX(), controles.getMouseY());

        for (Projetil projetil : projeteisJogador) {
            projetil.mover();
        }

        for (Inimigo inimigo : inimigos) {
            inimigo.mover();
        }

        gerenciadorPowerUps.atualizar(nave);

        for (Obstaculo obstaculo : obstaculos) {
            obstaculo.mover();
        }

        nave.atualizarPowerUps();
        geradorParticulas.atualizar();

        gerenciadorColisoes.processarColisaoNaveComInimigos(nave, inimigos);
        gerenciadorColisoes.processarColisaoNaveComObstaculos(nave, obstaculos);

        if (nave.getVida() <= 0) {
            registrarPontuacao();
            estado = EstadosDoJogo.FIM_DE_JOGO;
            return;
        }

        gerenciadorColisoes.processarTirosContraObstaculos(projeteisJogador, obstaculos);
        recompensarInimigosMortos(gerenciadorColisoes.processarTirosContraInimigos(projeteisJogador, inimigos));

        if (pontuacao >= PONTUACAO_VITORIA && faseAtual == 2) {
            registrarPontuacao();
            estado = EstadosDoJogo.VITORIA;
            return;
        }

        if (pontuacao >= PONTUACAO_FASE_2 && faseAtual < 2) {
            estado = EstadosDoJogo.FASE_CONCLUIDA1;
            return;
        }

        removerObjetosInativos(inimigos);
        removerObjetosInativos(projeteisJogador);
        removerObjetosInativos(obstaculos);

        if (framesDesdeUltimoSpawn > dificuldade.intervaloSpawn(pontuacao) && dificuldade.deveSpawnar(pontuacao)) {

            inimigos.add(fabricaInimigos.criarInimigo(getLargura(), getAltura(), nave, faseAtual));

            if (random.nextInt(LIMITE_SORTEIO_PERCENTUAL) < CHANCE_SPAWN_OBSTACULO) {
                obstaculos.add(fabricaObstaculo.criarObstaculo(getLargura(), faseAtual));
            }
            framesDesdeUltimoSpawn = 0;
        }
    }

    /**
     * Desenha o quadro atual: a tela inicial (com o escurecimento da transição) ou,
     * durante a partida, o cenário, a nave, as entidades, o HUD e a tela do estado atual.
     *
     * @param g contexto gráfico onde o jogo é desenhado
     */
    @Override
    public void desenhar(Graphics2D g) {

        if (estado == EstadosDoJogo.MENU || estado == EstadosDoJogo.TRANSICAO) {

            telaInicial.desenhar(g, getLargura(), getAltura());

            if (estado == EstadosDoJogo.TRANSICAO) {
                g.setColor(Color.BLACK);
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, telaInicial.getOpacidade()));
                g.fillRect(0, 0, getLargura(), getAltura());
                g.setComposite(AlphaComposite.SrcOver);
            }

            return;
        }
        cenario.desenhar(g, getLargura(), getAltura(), faseAtual);
        nave.desenhar(g);

        desenharEntidades(g);

        if (estado == EstadosDoJogo.JOGO_EM_ANDAMENTO) {
            hud.desenhar(g, pontuacao, nave.getVida());
        }

        desenharTelasDeEstado(g);
    }

    /**
     * Desenha tudo o que se move na partida: partículas, tiros, inimigos, obstáculos,
     * power-ups e as mensagens dos power-ups.
     *
     * @param g contexto gráfico onde as entidades são desenhadas
     */
    private void desenharEntidades(Graphics2D g) {
        geradorParticulas.desenhar(g);

        for (Projetil projetil : projeteisJogador) {
            projetil.desenhar(g);
        }

        for (Inimigo inimigo : inimigos) {
            if (inimigo.isAtivo()) {
                inimigo.desenhar(g);
            }
        }

        for (Obstaculo obstaculo : obstaculos) {
            obstaculo.desenhar(g);
        }

        gerenciadorPowerUps.desenhar(g);
    }

    /**
     * Desenha por cima do jogo a tela do estado atual (pausa, fase concluída, vitória ou fim de jogo).
     *
     * @param g contexto gráfico onde a tela é desenhada
     */
    private void desenharTelasDeEstado(Graphics2D g) {
        if (estado == EstadosDoJogo.PAUSADO) {
            telaPausa.desenhar(g, getLargura(), getAltura(), pontuacao);
            return;
        }

        if (estado == EstadosDoJogo.FASE_CONCLUIDA1) {
            telaFase1Concluida.desenhar(g, getLargura(), getAltura(), pontuacao);
            return;
        }

        if (estado == EstadosDoJogo.VITORIA) {
            telaVitoria.desenhar(g, getLargura(), getAltura(), pontuacao, ranking);
            desenharAvisoFalhaRanking(g);
            return;
        }

        if (estado == EstadosDoJogo.FIM_DE_JOGO) {
            Composite compositeOriginal = g.getComposite();

            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, telaFimDeJogo.getOpacidade()));
            telaFimDeJogo.desenhar(g, getLargura(), getAltura(), pontuacao, ranking);
            desenharAvisoFalhaRanking(g);

            g.setComposite(compositeOriginal);
        }
    }

    /**
     * Repassa a tecla pressionada para os controles de movimento.
     *
     * @param e evento da tecla pressionada
     */
    @Override
    public void teclaPressionada(KeyEvent e) {
        controles.teclaPressionada(e);
    }

    /**
     * Repassa a tecla liberada para os controles de movimento.
     *
     * @param e evento da tecla liberada
     */
    @Override
    public void teclaLiberada(KeyEvent e) {
        controles.teclaLiberada(e);
    }

    /**
     * Guarda a posição do mouse, usada para apontar a nave.
     *
     * @param evento evento de movimento do mouse
     */
    @Override
    public void mouseMovido(MouseEvent evento) {
        controles.atualizarPosicaoMouse(evento);
    }

    /**
     * Encaminha o clique para o método que trata a tela do estado atual.
     *
     * @param evento evento do clique do mouse
     */
    @Override
    public void mousePressionado(MouseEvent evento) {

        if (estado == EstadosDoJogo.MENU) {
            cliqueNoMenu(evento);
            return;
        }

        if (estado == EstadosDoJogo.PAUSADO) {
            cliqueNaPausa(evento);
            return;
        }

        if (estado == EstadosDoJogo.FIM_DE_JOGO) {
            cliqueNoFimDeJogo(evento);
            return;
        }

        if (estado == EstadosDoJogo.JOGO_EM_ANDAMENTO) {
            cliqueJogoEmAndamento(evento);
            return;
        }

        if (estado == EstadosDoJogo.FASE_CONCLUIDA1) {
            cliqueFase1Concluida(evento);
            return;
        }

        if (estado == EstadosDoJogo.VITORIA) {
            cliqueNaVitoria(evento);
        }
    }

    /**
     * No menu: inicia a transição para o jogo, fecha o jogo ou mostra/esconde os controles.
     *
     * @param evento evento do clique do mouse
     */
    private void cliqueNoMenu(MouseEvent evento) {
        if (telaInicial.clicouJogar(evento.getX(), evento.getY())) {
            telaInicial.reiniciarOpacidade();
            estado = EstadosDoJogo.TRANSICAO;
        } else if (telaInicial.clicouSair(evento.getX(), evento.getY())) {
            System.exit(0);
        } else if (telaInicial.clicouControles(evento.getX(), evento.getY())) {
            telaInicial.alternarControles();
        }
    }

    /**
     * Na pausa: continua a partida ou volta ao menu.
     *
     * @param evento evento do clique do mouse
     */
    private void cliqueNaPausa(MouseEvent evento) {
        if (telaPausa.clicouContinuar(evento.getX(), evento.getY())) {
            estado = EstadosDoJogo.JOGO_EM_ANDAMENTO;
        } else if (telaPausa.clicouMenu(evento.getX(), evento.getY())) {
            voltarAoMenu();
        }
    }

    /**
     * No fim de jogo: recomeça a partida do zero ou volta ao menu.
     *
     * @param evento evento do clique do mouse
     */
    private void cliqueNoFimDeJogo(MouseEvent evento) {
        if (telaFimDeJogo.clicouReiniciar(evento.getX(), evento.getY())) {
            reiniciar();
            estado = EstadosDoJogo.JOGO_EM_ANDAMENTO;
        } else if (telaFimDeJogo.clicouMenu(evento.getX(), evento.getY())) {
            voltarAoMenu();
        }
    }

    /**
     * Durante a partida: clicar no botão pausa o jogo; clicar com o botão esquerdo
     * em qualquer outro lugar atira, respeitando o intervalo entre tiros.
     *
     * @param evento evento do clique do mouse
     */
    private void cliqueJogoEmAndamento(MouseEvent evento) {
        if (hud.clicouPausar(evento.getX(), evento.getY())) {
            estado = EstadosDoJogo.PAUSADO;
            return;
        }

        long agora = System.nanoTime();
        if (evento.getButton() == MouseEvent.BUTTON1 && agora - instanteUltimoDisparo > COOLDOWN_TIRO_NAVE) {
            adicionarProjetilJogador();
            instanteUltimoDisparo = agora;
        }
    }

    /**
     * Na tela de fase concluída: começa a fase 2.
     *
     * @param evento evento do clique do mouse
     */
    private void cliqueFase1Concluida(MouseEvent evento) {
        if (telaFase1Concluida.clicouContinuar(evento.getX(), evento.getY())) {
            avancarFase2();
            estado = EstadosDoJogo.JOGO_EM_ANDAMENTO;
        }
    }

    /**
     * Na tela de vitória: volta ao menu.
     *
     * @param evento evento do clique do mouse
     */
    private void cliqueNaVitoria(MouseEvent evento) {
        if (telaVitoria.clicouMenu(evento.getX(), evento.getY())) {
            voltarAoMenu();
        }
    }

    /**
     * Move a nave conforme as teclas pressionadas, em 4 direções:
     * cima (x = 0, y = -1), baixo (x = 0, y = 1),
     * direita (x = 1, y = 0) e esquerda (x = -1, y = 0).
     */
    private void moverNave() {
        if (controles.isCima()) {
            nave.mover(0, -1, getLargura(), getAltura());
        }
        if (controles.isBaixo()) {
            nave.mover(0, 1, getLargura(), getAltura());
        }
        if (controles.isDireita()) {
            nave.mover(1, 0, getLargura(), getAltura());
        }
        if (controles.isEsquerda()) {
            nave.mover(-1, 0, getLargura(), getAltura());
        }
    }

    /**
     * Cria um projétil na ponta da nave, apontado para a mesma direção dela.
     */
    private void adicionarProjetilJogador() {
        projeteisJogador.add(new Projetil(nave.getPontaX(), nave.getPontaY(), nave.getAngulo()));
    }

    /**
     * Soma os pontos de cada inimigo morto pelos tiros neste quadro e tenta criar um power-up
     * no lugar onde ele morreu.
     *
     * @param mortos inimigos que morreram neste quadro
     */
    private void recompensarInimigosMortos(List<Inimigo> mortos) {
        for (Inimigo inimigo : mortos) {
            pontuacao += inimigo.getPontos();
            Rectangle retangulo = inimigo.getRetangulo();
            gerenciadorPowerUps.tentarCriar(retangulo.x, retangulo.y);
        }
    }

    /**
     * Remove da lista os objetos inativos ou que saíram da tela.
     *
     * @param lista lista de objetos do jogo que será limpa
     */
    private void removerObjetosInativos(List<? extends ObjetoJogo> lista) {
        lista.removeIf(objetoJogo -> !objetoJogo.isAtivo() || saiuDaTela(objetoJogo.getRetangulo()));
    }

    /**
     * Verifica se o retângulo passou da tela. Considera uma margem adicional, usada para o
     * inimigo nascer acima da tela sem ser removido.
     *
     * @param retangulo área ocupada pelo objeto
     * @return true se o objeto saiu da tela, false caso contrário
     */
    private boolean saiuDaTela(Rectangle retangulo) {
        return retangulo.x + retangulo.width < -MARGEM_FORA_DA_TELA
                || retangulo.y + retangulo.height < -MARGEM_FORA_DA_TELA
                || retangulo.x > getLargura() + MARGEM_FORA_DA_TELA
                || retangulo.y > getAltura() + MARGEM_FORA_DA_TELA;
    }

    /**
     * Volta a partida ao início: fase 1, pontuação zerada e nave nova.
     */
    private void reiniciar() {
        limparDados();
        nave = criarNaveNoCentro();
        pontuacao = 0;
        telaFimDeJogo.reiniciarOpacidade();
        faseAtual = 1;
        falhaAoSalvarRanking = false;
    }

    /**
     * Começa a fase 2 mantendo a pontuação, com a tela limpa e a nave recuperada.
     */
    private void avancarFase2() {
        limparDados();
        nave = criarNaveNoCentro();
        faseAtual = 2;
    }

    /**
     * Remove tudo o que está na tela e zera os contadores usados durante a partida.
     */
    private void limparDados() {
        inimigos.clear();
        projeteisJogador.clear();
        gerenciadorPowerUps.limpar();
        geradorParticulas.limpar();
        framesDesdeUltimoSpawn = 0;
        gerenciadorColisoes.reiniciarCooldown();
        instanteUltimoDisparo = 0;
        controles.reiniciar();
        obstaculos.clear();
    }

    /**
     * Mostra um aviso em vermelho na tela final se o ranking não pôde ser salvo.
     *
     * @param g contexto gráfico onde o aviso é desenhado
     */
    private void desenharAvisoFalhaRanking(Graphics2D g) {
        if (!falhaAoSalvarRanking) {
            return;
        }
        g.setColor(Color.RED);
        g.setFont(FONTE_AVISO);
        UtilidadesTelas.desenharTextoCentralizado(g, "Não foi possível salvar o ranking.",
                getLargura() / 2, getAltura() - MARGEM_AVISO_INFERIOR);
    }

    /**
     * Salva a pontuação no ranking e guarda se falhou, para avisar o jogador na tela final.
     * Depois lê o arquivo de novo, para a tela final mostrar o ranking atualizado.
     */
    private void registrarPontuacao() {
        falhaAoSalvarRanking = !gerenciadorRanking.registrar(pontuacao);
        ranking = gerenciadorRanking.carregar();
    }

    /**
     * Cria uma nave nova posicionada no centro da tela.
     *
     * @return a nave criada
     */
    private Nave criarNaveNoCentro() {
        return new Nave(getLargura() / 2.0, getAltura() / 2.0);
    }

    /**
     * Reinicia a partida e volta para a tela inicial.
     */
    private void voltarAoMenu() {
        reiniciar();
        estado = EstadosDoJogo.MENU;
    }
}
