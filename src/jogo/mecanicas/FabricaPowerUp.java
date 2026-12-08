package jogo.mecanicas;

import jogo.entidades.powerups.PowerUp;
import jogo.entidades.powerups.PowerUpEscudo;
import jogo.entidades.powerups.PowerUpVida;
import jogo.entidades.powerups.PowerUpVelocidade;

import java.util.Random;

public class FabricaPowerUp {
    private static final int CHANCE_POWER_UP = 25;
    private static final int LIMITE_SORTEIO = 100;
    private static final int QUANTIDADE_TIPOS_POWER_UP = 3;
    private static final int POWER_UP_VIDA = 0;
    private static final int POWER_UP_VELOCIDADE = 1;
    private static final int POWER_UP_ESCUDO = 2;

    private final Random random = new Random();

    //Tem CHANCE_POWER_UP% de criar um power-up aleatório na posição (x, y); senão devolve null.
    public PowerUp criarPowerUpAleatorio(int x, int y) {
        if (random.nextInt(LIMITE_SORTEIO) >= CHANCE_POWER_UP) {
            return null;
        }

        return switch (random.nextInt(QUANTIDADE_TIPOS_POWER_UP)) {
            case POWER_UP_VIDA -> new PowerUpVida(x, y);
            case POWER_UP_VELOCIDADE -> new PowerUpVelocidade(x, y);
            case POWER_UP_ESCUDO -> new PowerUpEscudo(x, y);
            default -> throw new IllegalStateException("Power-up inexistente.");
        };
    }
}
