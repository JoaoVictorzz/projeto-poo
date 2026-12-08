package jogo.mecanicas;

import jogo.entidades.ObjetoJogo;

import java.awt.*;

public class MensagemPowerUp implements ObjetoJogo {
    private static final double VELOCIDADE_SUBIDA = 1;
    private static final float VELOCIDADE_SUMIR = 0.02f;
    private double posicaoX, posicaoY;
    private final String texto;
    private final Color cor;
    private float opacidade = 1.0f;

    public MensagemPowerUp(double posicaoX, double posicaoY, String texto, Color cor) {
        this.posicaoX = posicaoX;
        this.posicaoY = posicaoY;
        this.texto = texto;
        this.cor = cor;
    }

    public void atualizar() {
        posicaoY -= VELOCIDADE_SUBIDA;
        opacidade -= VELOCIDADE_SUMIR;
        if (opacidade < 0) {
            opacidade = 0;
        }
    }

    @Override
    public void desenhar(Graphics2D g) {
        Composite original = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacidade));
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.setColor(cor);
        g.drawString(texto, (int) posicaoX, (int) posicaoY);
        g.setComposite(original);
    }

    @Override
    public Rectangle getRetangulo() {
        return new Rectangle((int) posicaoX, (int) posicaoY, 1, 1);
    }

    @Override
    public boolean isAtivo() {
        return opacidade > 0;
    }
}