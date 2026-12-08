package jogo.entidades.obstaculos;

import jogo.entidades.ObjetoJogo;
import jogo.util.CarregadorImagem;

import java.awt.*;
import java.awt.image.BufferedImage;

public abstract class Obstaculo implements ObjetoJogo {
    private final BufferedImage imagemObstaculo;
    private double posicaoX, posicaoY;
    private final double velocidade;
    private final int largura, altura;

    public Obstaculo(double posicaoX, double posicaoY, double velocidade, int largura, int altura, String caminhoImagem) {
        this.posicaoX = posicaoX;
        this.posicaoY = posicaoY;
        this.velocidade = velocidade;
        this.largura = largura;
        this.altura = altura;
        this.imagemObstaculo = CarregadorImagem.carregar(caminhoImagem);
    }

    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(imagemObstaculo, (int) posicaoX, (int) posicaoY, largura, altura, null);
    }

    @Override
    public boolean isAtivo() {
        return true;
    }

    @Override
    public Rectangle getRetangulo() {
        return new Rectangle((int) posicaoX, (int) posicaoY, largura, altura);
    }

    public void mover() {
        posicaoY += velocidade;
    }

}
