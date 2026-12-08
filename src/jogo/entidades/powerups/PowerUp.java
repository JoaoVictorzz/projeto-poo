package jogo.entidades.powerups;

import jogo.entidades.Nave;
import jogo.entidades.ObjetoJogo;
import jogo.util.CarregadorImagem;

import java.awt.*;
import java.awt.image.BufferedImage;

public abstract class PowerUp implements ObjetoJogo {
    protected double posicaoX, posicaoY;
    protected int largura, altura;
    protected boolean ativo = true;
    private static final int VELOCIDADE = 5;
    private final BufferedImage imagem;

    public PowerUp(double posicaoX, double posicaoY, int largura, int altura, String caminhoImagem) {
        this.posicaoX = posicaoX;
        this.posicaoY = posicaoY;
        this.largura = largura;
        this.altura = altura;
        this.imagem = CarregadorImagem.carregar(caminhoImagem);
    }

    public abstract void aplicarEfeito(Nave nave);

    public abstract String getMensagem();

    public abstract Color getCor();

    public void coletar(Nave nave) {
        aplicarEfeito(nave);
        ativo = false;
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(imagem, (int) posicaoX, (int) posicaoY, largura, altura, null);
    }

    /**
     * @return as medidas do power up.
     */
    @Override
    public Rectangle getRetangulo() {
        return new Rectangle((int) posicaoX, (int) posicaoY, largura, altura);
    }

    @Override
    public boolean isAtivo() {
        return ativo;
    }

    public void mover() {
        posicaoY += VELOCIDADE;
    }
}