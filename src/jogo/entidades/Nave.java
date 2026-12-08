package jogo.entidades;

import jogo.util.CarregadorImagem;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Nave implements ObjetoJogo {
    private static final double VELOCIDADE = 12;
    private static final double MULTIPLICADOR_VELOCIDADE = 1.3;
    private static final int VIDA_INICIAL = 3;
    private static final int LARGURA = 60;
    private static final int ALTURA = 50;
    private static final String CAMINHO_IMAGEM_NAVE = "/imagemNave/NaveJogador.png";
    private static final String CAMINHO_IMAGEM_ESCUDO = "/imagensPowerups/Escudo.png";
    private static final int TAMANHO_ESCUDO = 100;
    private static final float OPACIDADE_ESCUDO = 0.6f;
    private static final int DURACAO_VELOCIDADE_QUADROS = 480;
    private static final int DURACAO_ESCUDO_QUADROS = 600;
    private final BufferedImage imagemNave;
    private final BufferedImage imagemEscudo;
    private double posicaoX, posicaoY;
    private int vida;
    private double rotacao;
    private double velocidadeAtual = VELOCIDADE;
    private int quadrosRestantesVelocidade;
    private int quadrosRestantesEscudo;
    private boolean escudoAtivo = false;

    public Nave(double posicaoX, double posicaoY) {
        this.posicaoX = posicaoX;
        this.posicaoY = posicaoY;
        this.vida = VIDA_INICIAL;
        this.imagemNave = CarregadorImagem.carregar(CAMINHO_IMAGEM_NAVE);
        this.imagemEscudo = CarregadorImagem.carregar(CAMINHO_IMAGEM_ESCUDO);
    }

    //Desenha a nave girada em relação ao seu centro, depois o escudo (sem girar), se ativo.
    @Override
    public void desenhar(Graphics2D g) {
        Graphics2D gCopia = (Graphics2D) g.create();
        gCopia.rotate(rotacao, getCentroX(), getCentroY());
        gCopia.drawImage(imagemNave, (int) posicaoX, (int) posicaoY, LARGURA, ALTURA, null);
        gCopia.dispose();

        if (escudoAtivo && imagemEscudo != null) {
            desenharEscudo(g);
        }
    }

    //Desenha a imagem do escudo translúcida e centralizada na nave.
    private void desenharEscudo(Graphics2D g) {
        Graphics2D gEscudo = (Graphics2D) g.create();
        gEscudo.setComposite(AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER, OPACIDADE_ESCUDO));

        int x = (int) getCentroX() - TAMANHO_ESCUDO / 2;
        int y = (int) getCentroY() - TAMANHO_ESCUDO / 2;
        gEscudo.drawImage(imagemEscudo, x, y, TAMANHO_ESCUDO, TAMANHO_ESCUDO, null);
        gEscudo.dispose();
    }

    @Override
    public boolean isAtivo() {
        return vida > 0;
    }

    @Override
    public Rectangle getRetangulo() {
        return new Rectangle((int) posicaoX, (int) posicaoY, LARGURA, ALTURA);
    }

    // Move a nave na direção indicada (-1, 0 ou 1 por eixo) e a mantém dentro da tela.
    // larguraTela e alturaTela são o tamanho atual da área de jogo.
    public void mover(int direcaoX, int direcaoY, int larguraTela, int alturaTela) {
        posicaoX += direcaoX * velocidadeAtual;
        posicaoY += direcaoY * velocidadeAtual;

        posicaoX = Math.max(0, Math.min(posicaoX, larguraTela - LARGURA));
        posicaoY = Math.max(0, Math.min(posicaoY, alturaTela - ALTURA));
    }

    //Gira a ponta da nave para o mouse, facilita a jogabilidade
    public void guiarDirecaoNave(int mouseX, int mouseY) {
        rotacao = Math.atan2(mouseY - getCentroY(), mouseX - getCentroX());
    }

    //Retorna o ângulo atual da nave, usado para posicionar o projétil corretamente.
    public double getAngulo() {
        return rotacao;
    }

    public int getVida() {
        return vida;
    }

    //Tira uma vida, a não ser que o escudo esteja ativo.
    public void receberDano() {
        if (!escudoAtivo) {
            vida -= 1;
        }
    }

    //Retorna true se a nave já está com o máximo de vidas.
    public boolean isVidaCheia() {
        return vida >= VIDA_INICIAL;
    }

    //Recupera uma vida, sem passar do máximo inicial.
    public void ganharVida() {
        if (!isVidaCheia()) {
            vida += 1;
        }
    }

    //Deixa a nave mais rápida por DURACAO_VELOCIDADE_QUADROS quadros.
    public void aumentarVelocidade() {
        this.velocidadeAtual = VELOCIDADE * MULTIPLICADOR_VELOCIDADE;
        quadrosRestantesVelocidade = DURACAO_VELOCIDADE_QUADROS;
    }

    //Liga o escudo por DURACAO_ESCUDO_QUADROS quadros.
    public void ativarEscudo() {
        escudoAtivo = true;
        quadrosRestantesEscudo = DURACAO_ESCUDO_QUADROS;
    }

    //Chamado a cada quadro: conta o tempo dos power-ups e os desliga quando acabam.
    public void atualizarPowerUps() {
        if (quadrosRestantesVelocidade > 0) {
            quadrosRestantesVelocidade--;
            if (quadrosRestantesVelocidade == 0) {
                velocidadeAtual = VELOCIDADE;
            }
        }

        if (quadrosRestantesEscudo > 0) {
            quadrosRestantesEscudo--;
            if (quadrosRestantesEscudo == 0) {
                escudoAtivo = false;
            }
        }
    }

    //Retornam respectivamente as posições x e y do centro da nave
    public double getCentroX() {
        return posicaoX + LARGURA / 2.0;
    }

    public double getCentroY() {
        return posicaoY + ALTURA / 2.0;
    }

    //Retornam as posições das pontas da nave, onde nascem os projéteis da nave.
    public double getPontaX() {
        return getCentroX() + Math.cos(rotacao) * (LARGURA / 2.0);
    }

    public double getPontaY() {
        return getCentroY() + Math.sin(rotacao) * (LARGURA / 2.0);
    }

    public boolean isEscudoAtivo() {
        return escudoAtivo;
    }
}