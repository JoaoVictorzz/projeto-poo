package jogo.entidades.obstaculos;

import jogo.entidades.ObjetoJogo;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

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
        this.imagemObstaculo = carregarImagem(caminhoImagem);
    }

    private BufferedImage carregarImagem(String caminho) {
        try {
            BufferedImage imagem = ImageIO.read(getClass().getResource(caminho));

            if (imagem == null) {
                throw new IllegalArgumentException("Imagem não encontrada: " + caminho);
            }
            return imagem;

        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar imagem: " + caminho, e);
        }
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
