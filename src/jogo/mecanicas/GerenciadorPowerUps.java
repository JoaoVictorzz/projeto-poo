package jogo.mecanicas;

import jogo.entidades.MensagemPowerUp;
import jogo.entidades.Nave;
import jogo.entidades.powerups.PowerUp;
import jogo.entidades.powerups.PowerUpEscudo;
import jogo.entidades.powerups.PowerUpVelocidade;
import jogo.entidades.powerups.PowerUpVida;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Cuida dos power-ups da partida: sorteia quando um aparece, move, verifica a coleta pela nave
 * e mostra a mensagem flutuante de cada power-up coletado.
 */
public class GerenciadorPowerUps {
    private static final int CHANCE_POWER_UP = 25;
    private static final int LIMITE_SORTEIO = 100;
    private static final int QUANTIDADE_TIPOS_POWER_UP = 3;
    private static final int POWER_UP_VIDA = 0;
    private static final int POWER_UP_VELOCIDADE = 1;
    private static final int POWER_UP_ESCUDO = 2;
    private static final int MARGEM_FORA_DA_TELA = 100;

    private final Random random = new Random();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private final List<MensagemPowerUp> mensagens = new ArrayList<>();
    private final int alturaTela;

    /**
     * @param alturaTela altura da área de jogo, usada para remover os power-ups que caíram para fora da tela
     */
    public GerenciadorPowerUps(int alturaTela) {
        this.alturaTela = alturaTela;
    }

    /**
     * Tem CHANCE_POWER_UP% de criar um power-up aleatório na posição (x, y).
     *
     * @param x posição x onde o power-up aparece
     * @param y posição y onde o power-up aparece
     */
    public void tentarCriar(int x, int y) {
        if (random.nextInt(LIMITE_SORTEIO) >= CHANCE_POWER_UP) {
            return;
        }

        PowerUp powerUp = switch (random.nextInt(QUANTIDADE_TIPOS_POWER_UP)) {
            case POWER_UP_VIDA -> new PowerUpVida(x, y);
            case POWER_UP_VELOCIDADE -> new PowerUpVelocidade(x, y);
            case POWER_UP_ESCUDO -> new PowerUpEscudo(x, y);
            default -> throw new IllegalStateException("Power-up inexistente.");
        };
        powerUps.add(powerUp);
    }

    /**
     * Move os power-ups e, se a nave encostar em algum, aplica o efeito e cria a mensagem
     * na cor dele. Também anima as mensagens e remove o que sumiu ou saiu da tela.
     *
     * @param nave nave do jogador
     */
    public void atualizar(Nave nave) {
        for (PowerUp powerUp : powerUps) {
            powerUp.mover();

            if (powerUp.isAtivo() && powerUp.getRetangulo().intersects(nave.getRetangulo())) {
                powerUp.coletar(nave);
                if (!powerUp.isAtivo()) {
                    Rectangle retangulo = powerUp.getRetangulo();
                    mensagens.add(new MensagemPowerUp(retangulo.x, retangulo.y,
                            powerUp.getMensagem(), powerUp.getCor()));
                }
            }
        }

        for (MensagemPowerUp mensagem : mensagens) {
            mensagem.atualizar();
        }

        powerUps.removeIf(powerUp -> !powerUp.isAtivo() || saiuPorBaixo(powerUp));
        mensagens.removeIf(mensagem -> !mensagem.isAtivo());
    }

    /**
     * Desenha os power-ups e, por cima deles, as mensagens de coleta.
     *
     * @param g contexto gráfico onde os power-ups são desenhados
     */
    public void desenhar(Graphics2D g) {
        for (PowerUp powerUp : powerUps) {
            powerUp.desenhar(g);
        }

        for (MensagemPowerUp mensagem : mensagens) {
            mensagem.desenhar(g);
        }
    }

    /**
     * Remove todos os power-ups e mensagens, usado ao reiniciar a partida ou trocar de fase.
     */
    public void limpar() {
        powerUps.clear();
        mensagens.clear();
    }

    /**
     * @param powerUp power-up que está caindo
     * @return true se ele já passou da parte de baixo da tela
     */
    private boolean saiuPorBaixo(PowerUp powerUp) {
        return powerUp.getRetangulo().y > alturaTela + MARGEM_FORA_DA_TELA;
    }
}
