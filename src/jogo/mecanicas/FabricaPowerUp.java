package jogo.mecanicas;

import jogo.entidades.powerups.PowerUp;
import jogo.entidades.powerups.PowerUpEscudo;
import jogo.entidades.powerups.PowerUpVida;
import jogo.entidades.powerups.PowerUpVelocidade;

import java.util.Random;

public class FabricaPowerUp {

    private static final int CHANCE_POWER_UP = 25;
    private static final int LIMITE_SORTEIO = 100;

    private final Random random = new Random();

    public PowerUp criarPowerUpAleatorio(int x, int y) {

        if (random.nextInt(LIMITE_SORTEIO) >= CHANCE_POWER_UP) {
            return null;
        }

        return switch (random.nextInt(3)) {
            case 0 -> new PowerUpVida(x, y);
            case 1 -> new PowerUpVelocidade(x, y);
            case 2 -> new PowerUpEscudo(x, y);
            default -> null;
        };
    }
}
