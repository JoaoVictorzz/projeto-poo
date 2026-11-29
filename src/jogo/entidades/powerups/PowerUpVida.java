package jogo.entidades.powerups;

import jogo.entidades.Nave;


public class PowerUpVida extends PowerUp {
    private static final int LARGURA = 50;
    private static final int ALTURA = 50;
    private static final String CAMINHO_IMAGEM = "/imagenspowerups/Vida.png";

    public PowerUpVida(double posicaoX, double posicaoY) {
        super(posicaoX, posicaoY, LARGURA, ALTURA, CAMINHO_IMAGEM);
    }

    @Override
    public void aplicarEfeito(Nave nave){
        nave.ganharVida();
    }

    @Override
    public void coletar(Nave nave) {
        if(nave.getVida() < 3) {
            aplicarEfeito(nave);
            this.ativo = false;
        }
    }
}