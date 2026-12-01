package jogo.mecanicas;

import jogo.entidades.obstaculos.Asteroide;
import jogo.entidades.obstaculos.LixoEspacial;
import jogo.entidades.obstaculos.Obstaculo;

import java.util.Random;

public class FabricaObstaculo {
    private final Random random = new Random();
    private static final int TOTAL_SORTEIO = 100;
    private static final int CHANCE_ASTEROIDE = 60;

    public Obstaculo criarObstaculo(int larguraTela, int faseAtual) {
        if (random.nextInt(100) >= 20) {
            return null;
        }

        if (faseAtual < 2) {
            double posicaoXAsteroide = random.nextDouble(0, larguraTela - Asteroide.LARGURA);
            return new Asteroide(posicaoXAsteroide, -Asteroide.ALTURA);
        }

        int tipo = sortearTipoObstaculo();
        if (tipo == 1) {
            double posicaoXLixoEspacial = random.nextDouble(0, larguraTela - LixoEspacial.LARGURA);
            return new LixoEspacial(posicaoXLixoEspacial, -LixoEspacial.ALTURA);
        } else {
            double posicaoXAsteroide = random.nextDouble(0, larguraTela - Asteroide.LARGURA);
            return new Asteroide(posicaoXAsteroide, -Asteroide.ALTURA);
        }

    }

    private int sortearTipoObstaculo() {
        int indice = random.nextInt(TOTAL_SORTEIO);

        if (indice < CHANCE_ASTEROIDE) {
            return 0;
        } else {
            return 1;
        }
    }

}
