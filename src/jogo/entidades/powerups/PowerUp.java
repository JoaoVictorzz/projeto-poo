package jogo.entidades.powerups;

import jogo.entidades.Nave;
import jogo.entidades.ObjetoJogo;
import jogo.util.CarregadorImagem;

import java.awt.*;
import java.awt.image.BufferedImage;

public abstract class PowerUp implements ObjetoJogo {
    private static final int VELOCIDADE = 5;
    private double posicaoX, posicaoY;
    private final int largura, altura;
    private boolean ativo = true;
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

    //Aplica o efeito e some da tela, mas só se a nave puder receber esse power-up.
    public void coletar(Nave nave) {
        if (podeSerColetado(nave)) {
            aplicarEfeito(nave);
            ativo = false;
        }
    }

    //Por padrão todo power-up pode ser coletado; as subclasses mudam a regra se precisarem.
    protected boolean podeSerColetado(Nave nave) {
        return true;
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