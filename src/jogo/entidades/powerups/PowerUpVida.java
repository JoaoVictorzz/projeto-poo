package jogo.entidades.powerups;

import jogo.entidades.Nave;

import java.awt.*;

public class PowerUpVida extends PowerUp {
    private static final int LARGURA = 50;
    private static final int ALTURA = 50;
    private static final String CAMINHO_IMAGEM = "/imagensPowerups/Vida.png";
    private static final Color COR = new Color(230, 60, 90);

    public PowerUpVida(double posicaoX, double posicaoY) {
        super(posicaoX, posicaoY, LARGURA, ALTURA, CAMINHO_IMAGEM);
    }

    @Override
    public void aplicarEfeito(Nave nave) {
        nave.ganharVida();
    }

    //Só pode ser coletado se a nave tiver perdido alguma vida.
    @Override
    protected boolean podeSerColetado(Nave nave) {
        return !nave.isVidaCheia();
    }

    @Override
    public String getMensagem() {
        return "+1 VIDA";
    }

    @Override
    public Color getCor() {
        return COR;
    }

}