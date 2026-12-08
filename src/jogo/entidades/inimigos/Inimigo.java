package jogo.entidades.inimigos;

import jogo.entidades.Nave;
import jogo.entidades.ObjetoJogo;
import jogo.util.CarregadorImagem;

import java.awt.*;
import java.awt.image.BufferedImage;

public abstract class Inimigo implements ObjetoJogo {
    protected double posicaoX, posicaoY;
    protected final double velocidade;
    private final int largura, altura;
    private final int pontos;
    private boolean vivo = true;
    private final BufferedImage imagemInimigo;

    public Inimigo(double posicaoX, double posicaoY,
                   double velocidade, int largura, int altura,
                   int pontos, String caminhoImagem) {
        this.posicaoX = posicaoX;
        this.posicaoY = posicaoY;
        this.velocidade = velocidade;
        this.largura = largura;
        this.altura = altura;
        this.pontos = pontos;
        this.imagemInimigo = CarregadorImagem.carregar(caminhoImagem);
    }

    //Desenha o inimigo sem rotação. Subclasses que giram sobrescrevem este método.
    @Override
    public void desenhar(Graphics2D g) {
        g.drawImage(imagemInimigo, (int) posicaoX, (int) posicaoY, largura, altura, null);
    }

    //Retorna a área ocupada pelo inimigo, usada no teste de colisões.
    @Override
    public Rectangle getRetangulo() {
        return new Rectangle((int) posicaoX, (int) posicaoY, largura, altura);
    }

    @Override
    public boolean isAtivo() {
        return vivo;
    }

    //Cada tipo de inimigo define o seu próprio padrão de movimento.
    public abstract void mover();

    //Ataque padrão: tira uma vida da nave ao encostar.
    public void atacar(Nave nave) {
        nave.receberDano();
    }

    //Sinaliza que Inimigo morreu.
    public void receberDano() {
        this.vivo = false;
    }

    public int getPontos() {
        return pontos;
    }

    public BufferedImage getImagemInimigo() {
        return imagemInimigo;
    }

    //Retornam a posição x e y do centro do inimigo.
    public double getCentroX() {
        return posicaoX + largura / 2.0;
    }

    public double getCentroY() {
        return posicaoY + altura / 2.0;
    }

    //Move o inimigo em linha reta na direção do centro da nave.
    protected void seguirNave(Nave alvo) {
        double distanciaX = alvo.getCentroX() - getCentroX();
        double distanciaY = alvo.getCentroY() - getCentroY();
        double distancia = Math.hypot(distanciaX, distanciaY);

        if (distancia > 0) {
            posicaoX += distanciaX / distancia * velocidade;
            posicaoY += distanciaY / distancia * velocidade;
        }
    }

    //Retorna o ângulo que aponta do centro do inimigo para o centro da nave.
    protected double calcularAnguloAte(Nave alvo) {
        return Math.atan2(alvo.getCentroY() - getCentroY(), alvo.getCentroX() - getCentroX());
    }
}