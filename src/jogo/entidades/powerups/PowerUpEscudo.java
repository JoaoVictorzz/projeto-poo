package jogo.entidades.powerups;

import jogo.entidades.Nave;

import java.awt.*;

public class PowerUpEscudo extends PowerUp {
    private static final int LARGURA = 50;
    private static final int ALTURA = 50;
    private static final Color COR = new Color(210, 210, 220);
    private static final String CAMINHO_IMAGEM = "/imagensPowerups/Escudo.png";

    public PowerUpEscudo(double posicaoX, double posicaoY) {
        super(posicaoX, posicaoY, LARGURA, ALTURA, CAMINHO_IMAGEM);
    }

    @Override
    public void aplicarEfeito(Nave nave) {
        nave.ativarEscudo();
    }

    //Não deixa pegar outro escudo enquanto um ainda está ativo.
    @Override
    protected boolean podeSerColetado(Nave nave) {
        return !nave.isEscudoAtivo();
    }

    @Override
    public String getMensagem() {
        return "ESCUDO!";
    }

    @Override
    public Color getCor() {
        return COR;
    }

}
