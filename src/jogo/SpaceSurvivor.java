package jogo;

import base.Jogo;
import cenario.Cenario;
import jogo.entidades.Nave;
import jogo.entidades.ObjetoJogo;
import jogo.entidades.Particula;
import jogo.entidades.Projetil;
import jogo.entidades.inimigos.Inimigo;
import jogo.entidades.obstaculos.Obstaculo;
import jogo.entidades.powerups.PowerUp;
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
    private static final int QUANTIDADE_PARTICULAS_DANO = 25;
    private static final int QUANTIDADE_PARTICULAS_EXPLOSAO = 30;
    private static final long COOLDOWN_DANO_RECEBIDO = 1_000_000_000L;
    private static final long COOLDOWN_TIRO_NAVE = 500_000_000L;
    private static final int BOTAO_PAUSAR_X = 70;
    private static final int BOTAO_PAUSAR_Y = 700;
    private static final int BOTAO_PAUSAR_LARGURA = 100;
    private static final int BOTAO_PAUSAR_ALTURA = 40;
    private static final String TEXTO_BOTAO_PAUSAR = "PAUSAR";
    private static final Font FONTE_HUD = new Font("Arial", Font.BOLD, 22);
    private static final int HUD_POSICAO_X = 30;
    private static final int HUD_PONTUACAO_Y = 40;
    private static final int HUD_VIDAS_Y = 90;
    private static final float OPACIDADE_MAXIMA_TRANSICAO = 1.0f;
    private static final int LIMITE_SORTEIO_PERCENTUAL = 100;

    //Dependências
    private final Dificuldade dificuldade = new Dificuldade();
    private final FabricaInimigos fabricaInimigos = new FabricaInimigos();
    private final FabricaObstaculo fabricaObstaculo = new FabricaObstaculo();
    private final FabricaPowerUp fabricaPowerUp = new FabricaPowerUp();
    private final Controles controles = new Controles();
    private final GerenciadorRanking gerenciadorRanking = new GerenciadorRanking();
    private final Botao botaoPausar = new Botao(BOTAO_PAUSAR_X, BOTAO_PAUSAR_Y, BOTAO_PAUSAR_LARGURA, BOTAO_PAUSAR_ALTURA, TEXTO_BOTAO_PAUSAR);
    private final Random random = new Random();

    //Telas e cenário
    private TelaInicial telaInicial;
    private TelaFimDeJogo telaFimDeJogo;
    private TelaPausa telaPausa;
    private TelaFase1Concluida telaFase1Concluida;
    private TelaVitoria telaVitoria;
    private Cenario cenario;

    //Estado da partida
    private Nave nave;
    private EstadosDoJogo estado = EstadosDoJogo.MENU;
    private int faseAtual = 1;
    private int pontuacao = 0;
    private int framesDesdeUltimoSpawn = 0;
    private long instanteUltimoDanoRecebidoPorColisao = 0;
    private long instanteUltimoDisparo = 0;
    private boolean falhaAoSalvarRanking;

    //Entidades
    private final List<Projetil> projeteisJogador = new ArrayList<>();
    private final List<Inimigo> inimigos = new ArrayList<>();
    private final List<Obstaculo> obstaculos = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private final List<MensagemPowerUp> mensagens = new ArrayList<>();
    private final List<Particula> particulas = new ArrayList<>();

    @Override
    public void inicializar(int largura, int altura) {
        super.inicializar(largura, altura);
        telaPausa = new TelaPausa(getLargura(), getAltura());
        telaInicial = new TelaInicial(getLargura(), getAltura());
        telaFimDeJogo = new TelaFimDeJogo(getLargura(), getAltura());
        telaFase1Concluida = new TelaFase1Concluida(getLargura(), getAltura());
        telaVitoria = new TelaVitoria(getLargura(), getAltura());
        cenario = new Cenario();
        nave = criarNaveNoCentro();
    }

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

        for (PowerUp powerUp : powerUps) {
            powerUp.mover();

            if (powerUp.isAtivo() && powerUp.getRetangulo().intersects(nave.getRetangulo())) {
                powerUp.coletar(nave);
                if (!powerUp.isAtivo()) {
                    Rectangle retangulo = powerUp.getRetangulo();
                    mensagens.add(new MensagemPowerUp(retangulo.x, retangulo.y, powerUp.getMensagem(), powerUp.getCor()));
                }
            }
        }

        for (Obstaculo obstaculo : obstaculos) {
            obstaculo.mover();
        }

        for (MensagemPowerUp mensagemPowerUp : mensagens) {
            mensagemPowerUp.atualizar();
        }
        removerObjetosInativos(mensagens);

        nave.atualizarPowerUps();

        for (Particula particula : particulas) {
            particula.atualizar();
        }

        removerObjetosInativos(particulas);
        removerObjetosInativos(powerUps);
        processarColisaoNaveComInimigos();
        processarColisaoNaveComObstaculos();

        if (nave.getVida() <= 0) {
            registrarPontuacao();
            estado = EstadosDoJogo.FIM_DE_JOGO;
            return;
        }

        processarTirosContraObstaculos();
        processarTirosContraInimigos();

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
            desenharHud(g);
        }

        desenharTelasDeEstado(g);
    }

    private void desenharEntidades(Graphics2D g) {
        for (Particula particula : particulas) {
            particula.desenhar(g);
        }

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

        for (PowerUp powerUp : powerUps) {
            powerUp.desenhar(g);
        }

        for (MensagemPowerUp mensagemPowerUp : mensagens) {
            mensagemPowerUp.desenhar(g);
        }
    }

    private void desenharHud(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(FONTE_HUD);
        g.drawString("Pontuação: " + pontuacao, HUD_POSICAO_X, HUD_PONTUACAO_Y);
        g.drawString("Vidas: " + nave.getVida(), HUD_POSICAO_X, HUD_VIDAS_Y);
        botaoPausar.desenhar(g);
    }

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
            telaVitoria.desenhar(g, getLargura(), getAltura(), pontuacao);
            desenharAvisoFalhaRanking(g);
            return;
        }

        if (estado == EstadosDoJogo.FIM_DE_JOGO) {
            Composite compositeOriginal = g.getComposite();

            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, telaFimDeJogo.getOpacidade()));
            telaFimDeJogo.desenhar(g, getLargura(), getAltura(), pontuacao);
            desenharAvisoFalhaRanking(g);

            g.setComposite(compositeOriginal);
        }
    }

    @Override
    public void teclaPressionada(KeyEvent e) {
        controles.teclaPressionada(e);
    }

    @Override
    public void teclaLiberada(KeyEvent e) {
        controles.teclaLiberada(e);
    }

    @Override
    public void mouseMovido(MouseEvent evento) {
        controles.atualizarPosicaoMouse(evento);
    }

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
        }

        if (estado == EstadosDoJogo.FASE_CONCLUIDA1) {
            cliqueFase1Concluida(evento);
            return;
        }

        if (estado == EstadosDoJogo.VITORIA) {
            cliqueNaVitoria(evento);
            return;
        }

        long agora = System.nanoTime();
        if (estado == EstadosDoJogo.JOGO_EM_ANDAMENTO && evento.getButton() == MouseEvent.BUTTON1 && agora - instanteUltimoDisparo > COOLDOWN_TIRO_NAVE) {
            adicionarProjetilJogador();
            instanteUltimoDisparo = agora;
        }
    }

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

    private void cliqueNaPausa(MouseEvent evento) {
        if (telaPausa.clicouContinuar(evento.getX(), evento.getY())) {
            estado = EstadosDoJogo.JOGO_EM_ANDAMENTO;
        } else if (telaPausa.clicouMenu(evento.getX(), evento.getY())) {
            voltarAoMenu();
        }
    }

    private void cliqueNoFimDeJogo(MouseEvent evento) {
        if (telaFimDeJogo.clicouReiniciar(evento.getX(), evento.getY())) {
            reiniciar();
            estado = EstadosDoJogo.JOGO_EM_ANDAMENTO;
        } else if (telaFimDeJogo.clicouMenu(evento.getX(), evento.getY())) {
            voltarAoMenu();
        }
    }

    private void cliqueJogoEmAndamento(MouseEvent evento) {
        if (botaoPausar.detectarClique(evento.getX(), evento.getY())) {
            estado = EstadosDoJogo.PAUSADO;
        }
    }

    private void cliqueFase1Concluida(MouseEvent evento) {
        if (telaFase1Concluida.clicouContinuar(evento.getX(), evento.getY())) {
            avancarFase2();
            estado = EstadosDoJogo.JOGO_EM_ANDAMENTO;
        }
    }

    private void cliqueNaVitoria(MouseEvent evento) {
        if (telaVitoria.clicouMenu(evento.getX(), evento.getY())) {
            voltarAoMenu();
        }
    }

    //Move a nave em 4 direções:
    //cima {x = 0, y = -1}
    //baixo {x = 0, y = 1}
    //direita {x = 1, y = 0}
    //esquerda {x = -1, y = 0}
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

    //Adiciona um projetil à lista de projéteis do jogador,
    //acionado pelo botão esquerdo do mouse.
    private void adicionarProjetilJogador() {
        projeteisJogador.add(new Projetil(nave.getPontaX(), nave.getPontaY(), nave.getAngulo()));
    }

    //Verifica se um dos projéteis atingiu algum inimigo,
    //se atingiu, inimigo recebe dano(vivo = false) e adiciona a pontuação do inimigo.
    //O projétil é marcado como colidido.
    private void processarTirosContraInimigos() {
        for (Projetil projetil : projeteisJogador) {
            for (Inimigo inimigo : inimigos) {
                if (projetil.isAtivo() && projetil.getRetangulo().intersects(inimigo.getRetangulo())) {
                    if (inimigo.isAtivo()) {
                        inimigo.receberDano();
                        if (!inimigo.isAtivo()) {
                            pontuacao += inimigo.getPontos();
                            explodirInimigo(inimigo);
                            Rectangle retangulo = inimigo.getRetangulo();
                            PowerUp powerUp = fabricaPowerUp.criarPowerUpAleatorio(retangulo.x, retangulo.y);
                            if (powerUp != null) {
                                powerUps.add(powerUp);
                            }
                        }
                        projetil.marcarColidiu();
                        break;
                    }
                }
            }
        }
    }

    private void criarParticulasDano() {
        for (int i = 0; i < QUANTIDADE_PARTICULAS_DANO; i++) {
            double angulo = random.nextDouble(0, Math.PI * 2);
            double velocidade = random.nextDouble(2, 7);
            double tamanho = random.nextDouble(4, 10);
            int vida = random.nextInt(25, 45);

            Color cor;
            if (nave.isEscudoAtivo()) {
                cor = new Color(120, 200, 255);
            } else if (random.nextBoolean()) {
                cor = new Color(255, 70, 40);
            } else {
                cor = new Color(255, 170, 40);
            }
            particulas.add(new Particula(nave.getCentroX(), nave.getCentroY(), angulo, velocidade, tamanho, vida, cor));
        }
    }

    private void criarParticulasExplosao(double centroX, double centroY) {
        for (int i = 0; i < QUANTIDADE_PARTICULAS_EXPLOSAO; i++) {
            double angulo = random.nextDouble(0, Math.PI * 2);
            double velocidade = random.nextDouble(3, 9); // Velocidades que as particulas se espalham
            double tamanho = random.nextDouble(3, 8); // Tamanhos
            int vida = random.nextInt(20, 40);

            Color cor;
            int sorteio = random.nextInt(3);
            if (sorteio == 0) {
                cor = new Color(255, 255, 200);
            } else if (sorteio == 1) {
                cor = new Color(225, 220, 60);
            } else {
                cor = new Color(255, 120, 30);
            }
            particulas.add(new Particula(centroX, centroY, angulo, velocidade, tamanho, vida, cor));
        }
    }

    private void processarTirosContraObstaculos() {
        for (Projetil projetil : projeteisJogador) {
            for (Obstaculo obstaculo : obstaculos) {
                if (projetil.isAtivo() && projetil.getRetangulo().intersects(obstaculo.getRetangulo())) {
                    projetil.marcarColidiu();
                    break;
                }
            }
        }
    }

    //Todo inimigo causa dano por colisão, verifica se houve colisão entre a nave e qualquer inimigo.
    private void processarColisaoNaveComInimigos() {
        long agora = System.nanoTime();
        for (Inimigo inimigo : inimigos) {
            if (inimigo.getRetangulo().intersects(nave.getRetangulo())
                    && agora - instanteUltimoDanoRecebidoPorColisao > COOLDOWN_DANO_RECEBIDO
                    && inimigo.isAtivo()) {
                inimigo.atacar(nave);
                criarParticulasDano();
                if (!inimigo.isAtivo()) {
                    explodirInimigo(inimigo);
                }
                instanteUltimoDanoRecebidoPorColisao = agora;
                break;
            }
        }
    }

    private void  processarColisaoNaveComObstaculos() {
        long agora = System.nanoTime();
        for (Obstaculo obstaculo : obstaculos) {
            if (obstaculo.getRetangulo().intersects(nave.getRetangulo()) && agora - instanteUltimoDanoRecebidoPorColisao > COOLDOWN_DANO_RECEBIDO) {
                nave.receberDano();
                criarParticulasDano();
                instanteUltimoDanoRecebidoPorColisao = agora;
                break;
            }
        }
    }

    //Remove objetos inativos ou que saíram da tela.
    private void removerObjetosInativos(List<? extends ObjetoJogo> lista) {
        lista.removeIf(objetoJogo -> !objetoJogo.isAtivo() || saiuDaTela(objetoJogo.getRetangulo()));
    }

    //Retorna true se o retângulo passou da tela, considera uma margem adicional (usada para o inimigo
    //nascer acima da tela sem ser removido).
    private boolean saiuDaTela(Rectangle retangulo) {
        return retangulo.x + retangulo.width < -MARGEM_FORA_DA_TELA || retangulo.y + retangulo.height < -MARGEM_FORA_DA_TELA || retangulo.x > getLargura() + MARGEM_FORA_DA_TELA || retangulo.y > getAltura() + MARGEM_FORA_DA_TELA;

    }

    private void reiniciar() {
        limparDados();
        nave = criarNaveNoCentro();
        pontuacao = 0;
        telaFimDeJogo.reiniciarOpacidade();
        faseAtual = 1;
        particulas.clear();
        falhaAoSalvarRanking = false;
    }

    private void avancarFase2() {
        limparDados();
        nave = criarNaveNoCentro();
        faseAtual = 2;
    }

    private void limparDados() {
        inimigos.clear();
        projeteisJogador.clear();
        powerUps.clear();
        mensagens.clear();
        framesDesdeUltimoSpawn = 0;
        instanteUltimoDanoRecebidoPorColisao = 0;
        instanteUltimoDisparo = 0;
        controles.reiniciar();
        obstaculos.clear();
    }

    private void desenharAvisoFalhaRanking(Graphics2D g) {
        if (!falhaAoSalvarRanking) {
            return;
        }
        g.setColor(Color.RED);
        g.setFont(FONTE_AVISO);
        UtilidadesTelas.desenharTextoCentralizado(g, "Não foi possível salvar o ranking.", getLargura() / 2, getAltura() - MARGEM_AVISO_INFERIOR);
    }

    private void registrarPontuacao() {
        falhaAoSalvarRanking = !gerenciadorRanking.registrar(pontuacao);
    }

    private Nave criarNaveNoCentro() {
        return new Nave(getLargura() / 2.0, getAltura() / 2.0);
    }

    private void voltarAoMenu() {
        reiniciar();
        estado = EstadosDoJogo.MENU;
    }

    private void explodirInimigo(Inimigo inimigo) {
        Rectangle retangulo = inimigo.getRetangulo();
        criarParticulasExplosao(retangulo.getCenterX(), retangulo.getCenterY());
    }
}
