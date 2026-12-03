package jogo.entidades.powerups;

import jogo.entidades.Nave;

import java.awt.*;

public class PowerUpVelocidade extends PowerUp{
    private static final int LARGURA = 50;
    private static final int ALTURA = 50;
    private static final String CAMINHO_IMAGEM = "/imagensPowerups/Velocidade.png";

    public PowerUpVelocidade(double posicaoX, double posicaoY) {
        super(posicaoX, posicaoY, LARGURA, ALTURA, CAMINHO_IMAGEM);
    }

    @Override
    public void aplicarEfeito(Nave nave) {
        nave.aumentarVelocidade();
    }

    @Override
    public String getMensagem() {
        return "VELOCIDADE!";
    }

    @Override
    public Color getCor(){
        return new Color(240,190,60);
    }
}
