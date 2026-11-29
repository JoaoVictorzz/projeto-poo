package jogo.entidades.powerups;

import jogo.entidades.Nave;

import java.awt.*;

public class PowerUpEscudo extends  PowerUp{
    private static final int LARGURA = 50;
    private static final int ALTURA = 50;
    private static final String CAMINHO_IMAGEM = "/imagenspowerups/shield.png";

    public PowerUpEscudo(double posicaoX, double posicaoY) {
        super(posicaoX, posicaoY, LARGURA, ALTURA, CAMINHO_IMAGEM);
    }

    @Override
    public void aplicarEfeito(Nave nave){
        nave.ativarEscudo();
    }

    @Override
    public void coletar(Nave nave) {
        if(!nave.isEscudoAtivo()) {
            aplicarEfeito(nave);
            this.ativo = false;
        }
    }

}
