package jogo;

import base.Jogo;
import cenario.Cenario;
import jogo.entidades.Nave;
import jogo.entidades.ObjetoJogo;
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

public class SpaceSurvivor extends Jogo {
    private static final int MARGEM_FORA_DA_TELA = 100;
    private static final int MARGEM_AVISO_INFERIOR = 100;
    private static final Font FONTE_AVISO = new Font("Arial", Font.BOLD, 20);
    private static final float OPACIDADE_MAXIMA_TRANSICAO = 1.0f;
    private static final String MENSAGEM_FALHA_RANKING = "Não foi possível salvar o ranking.";

    private final Controles controles = new Controles();
    private final GerenciadorRanking gerenciadorRanking = new GerenciadorRanking();
    private final GeradorParticulas geradorParticulas = new GeradorParticulas();
    private final GerenciadorColisoes gerenciadorColisoes = new GerenciadorColisoes(geradorParticulas);
    private GerenciadorPowerUps gerenciadorPowerUps;
    private final GerenciadorSpawn gerenciadorSpawn = new GerenciadorSpawn();
    private final GerenciadorTiros gerenciadorTiros = new GerenciadorTiros();
    private final GerenciadorFase gerenciadorFase = new GerenciadorFase();
    private final Hud hud = new Hud();

    private TelaInicial telaInicial;
    private TelaFimDeJogo telaFimDeJogo;
    private TelaPausa telaPausa;
    private TelaFase1Concluida telaFase1Concluida;
    private TelaVitoria telaVitoria;
    private Cenario cenario;

    private Nave nave;
    private EstadosDoJogo estado = EstadosDoJogo.MENU;
    private int pontuacao = 0;
    private boolean falhaAoSalvarRanking;
    private List<Integer> ranking = new ArrayList<>();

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
        switch (estado) {
            case TRANSICAO -> atualizarTransicao();
            case FIM_DE_JOGO -> telaFimDeJogo.aumentarOpacidade();
            case JOGO_EM_ANDAMENTO -> atualizarPartida();
            default -> {
            } // pausa, fase concluída e vitória não atualizam nada
        }
    }

    /**
     * Avança o escurecimento da tela inicial e começa a partida quando ele termina.
     */
    private void atualizarTransicao() {
        telaInicial.aumentarOpacidade();
        if (telaInicial.getOpacidade() >= OPACIDADE_MAXIMA_TRANSICAO) {
            estado = EstadosDoJogo.JOGO_EM_ANDAMENTO;
        }
    }

    /**
     * Um quadro da partida: move as entidades, trata as colisões, verifica derrota, vitória
     * e troca de fase, remove o que saiu da tela e cria novos inimigos e obstáculos.
     * A ordem das etapas importa, porque os retornos antecipados dependem dela.
     */
    private void atualizarPartida() {
        atualizarEntidades();

        gerenciadorColisoes.processarColisaoNaveComInimigos(nave, inimigos);
        gerenciadorColisoes.processarColisaoNaveComObstaculos(nave, obstaculos);

        if (nave.getVida() <= 0) {
            finalizarPartida(EstadosDoJogo.FIM_DE_JOGO);
            return;
        }

        gerenciadorColisoes.processarTirosContraObstaculos(gerenciadorTiros.getProjeteis(), obstaculos);
        recompensarInimigosMortos(gerenciadorColisoes.processarTirosContraInimigos(gerenciadorTiros.getProjeteis(), inimigos));

        if (verificarProgressoDeFase()) {
            return;
        }

        removerObjetosInativos(inimigos);
        removerObjetosInativos(gerenciadorTiros.getProjeteis());
        removerObjetosInativos(obstaculos);

        gerenciadorSpawn.atualizar(getLargura(), getAltura(), pontuacao,
                gerenciadorFase.getFaseAtual(), nave, inimigos, obstaculos);
    }

    /**
     * Move a nave, os tiros, os inimigos, os power-ups, os obstáculos e as partículas.
     */
    private void atualizarEntidades() {
        moverNave();
        nave.guiarDirecaoNave(controles.getMouseX(), controles.getMouseY());
        gerenciadorTiros.mover();

        for (Inimigo inimigo : inimigos) {
            inimigo.mover();
        }

        gerenciadorPowerUps.atualizar(nave);

        for (Obstaculo obstaculo : obstaculos) {
            obstaculo.mover();
        }

        nave.atualizarPowerUps();
        geradorParticulas.atualizar();
    }

    /**
     * Pergunta ao GerenciadorFase se a pontuação levou à vitória ou ao fim da fase 1.
     *
     * @return true se o estado do jogo mudou e o quadro deve terminar aqui
     */
    private boolean verificarProgressoDeFase() {
        if (gerenciadorFase.venceu(pontuacao)) {
            finalizarPartida(EstadosDoJogo.VITORIA);
            return true;
        }
        if (gerenciadorFase.terminouFase1(pontuacao)) {
            estado = EstadosDoJogo.FASE_CONCLUIDA1;
            return true;
        }
        return false;
    }

    /**
     * Encerra a partida: grava a pontuação no ranking e muda para o estado final.
     *
     * @param estadoFinal FIM_DE_JOGO ou VITORIA
     */
    private void finalizarPartida(EstadosDoJogo estadoFinal) {
        registrarPontuacao();
        estado = estadoFinal;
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
            desenharMenu(g);
            return;
        }
        cenario.desenhar(g, getLargura(), getAltura(), gerenciadorFase.getFaseAtual());
        nave.desenhar(g);
        desenharEntidades(g);
        if (estado == EstadosDoJogo.JOGO_EM_ANDAMENTO) {
            hud.desenhar(g, pontuacao, nave.getVida());
        }
        desenharTelasDeEstado(g);
    }

    /**
     * Desenha a tela inicial e, durante a transição, o escurecimento por cima dela.
     *
     * @param g contexto gráfico onde o menu é desenhado
     */
    private void desenharMenu(Graphics2D g) {
        telaInicial.desenhar(g, getLargura(), getAltura());
        if (estado == EstadosDoJogo.TRANSICAO) {
            telaInicial.desenharEscurecimento(g, getLargura(), getAltura());
        }
    }

    /**
     * Desenha tudo o que se move na partida: partículas, tiros, inimigos, obstáculos,
     * power-ups e as mensagens dos power-ups.
     *
     * @param g contexto gráfico onde as entidades são desenhadas
     */
    private void desenharEntidades(Graphics2D g) {
        geradorParticulas.desenhar(g);

        gerenciadorTiros.desenhar(g);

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
        switch (estado) {
            case PAUSADO -> telaPausa.desenhar(g, getLargura(), getAltura(), pontuacao);
            case FASE_CONCLUIDA1 -> telaFase1Concluida.desenhar(g, getLargura(), getAltura(), pontuacao);
            case VITORIA -> {
                telaVitoria.desenhar(g, getLargura(), getAltura(), pontuacao, ranking);
                desenharAvisoFalhaRanking(g);
            }
            case FIM_DE_JOGO -> {
                telaFimDeJogo.desenhar(g, getLargura(), getAltura(), pontuacao, ranking);
                desenharAvisoFalhaRanking(g);
            }
            default -> {
            }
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
        switch (estado) {
            case MENU -> cliqueNoMenu(evento);
            case PAUSADO -> cliqueNaPausa(evento);
            case FIM_DE_JOGO -> cliqueNoFimDeJogo(evento);
            case JOGO_EM_ANDAMENTO -> cliqueNoJogoEmAndamento(evento);
            case FASE_CONCLUIDA1 -> cliqueNaFase1Concluida(evento);
            case VITORIA -> cliqueNaVitoria(evento);
            default -> {
            } // na transição os cliques são ignorados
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
     * Verifica se houve clique e dispara um tiro.
     *
     * @param evento evento do clique do mouse
     */
    private void cliqueNoJogoEmAndamento(MouseEvent evento) {
        if (hud.clicouPausar(evento.getX(), evento.getY())) {
            estado = EstadosDoJogo.PAUSADO;
            return;
        }

        if (evento.getButton() == MouseEvent.BUTTON1) {
            gerenciadorTiros.atirar(nave);
        }
    }

    /**
     * Na tela de fase concluída: começa a fase 2.
     *
     * @param evento evento do clique do mouse
     */
    private void cliqueNaFase1Concluida(MouseEvent evento) {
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
        gerenciadorFase.reiniciar();
        falhaAoSalvarRanking = false;
    }

    /**
     * Começa a fase 2 mantendo a pontuação, com a tela limpa e a nave recuperada.
     */
    private void avancarFase2() {
        limparDados();
        nave = criarNaveNoCentro();
        gerenciadorFase.avancarParaFase2();
    }

    /**
     * Remove tudo o que está na tela e zera os contadores usados durante a partida.
     */
    private void limparDados() {
        inimigos.clear();
        gerenciadorTiros.limpar();
        gerenciadorPowerUps.limpar();
        geradorParticulas.limpar();
        gerenciadorSpawn.reiniciar();
        gerenciadorColisoes.reiniciarCooldown();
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
        UtilidadesTelas.desenharTextoCentralizado(g, MENSAGEM_FALHA_RANKING,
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