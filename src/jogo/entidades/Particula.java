package jogo.entidades;

import java.awt.*;

public class Particula implements ObjetoJogo {
    private static final double ATRITO = 0.92;
    private double posicaoX, posicaoY;
    private double velocidadeX, velocidadeY;
    private final double tamanhoInicial;
    private final int vidaMaxima;
    private int vidaRestante;
    private final Color cor;

    public Particula(double posicaoX, double posicaoY, double angulo, double velocidade, double tamanho, int vida, Color cor) {
        this.posicaoX = posicaoX;
        this.posicaoY = posicaoY;
        this.velocidadeX = Math.cos(angulo) * velocidade;
        this.velocidadeY = Math.sin(angulo) * velocidade;
        this.tamanhoInicial = tamanho;
        this.vidaMaxima = vida;
        this.vidaRestante = vida;
        this.cor = cor;
    }

    public void atualizar() {
        posicaoX += velocidadeX;
        posicaoY += velocidadeY;
        velocidadeX *= ATRITO;
        velocidadeY *= ATRITO;
        vidaRestante--;
    }

    @Override
    public void desenhar(Graphics2D g) {
        float proporcaoVida = (float) vidaRestante / vidaMaxima;
        int tamanho = (int) Math.max(1, tamanhoInicial * proporcaoVida);

        Graphics2D gCopia = (Graphics2D) g.create();
        gCopia.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, proporcaoVida));
        gCopia.setColor(cor);
        gCopia.fillOval((int) posicaoX - tamanho / 2, (int) posicaoY - tamanho / 2, tamanho, tamanho);
        gCopia.dispose();
    }

    @Override
    public Rectangle getRetangulo() {
        return new Rectangle((int) posicaoX, (int) posicaoY, 1, 1);
    }

    @Override
    public boolean isAtivo() {
        return vidaRestante > 0;
    }
}
