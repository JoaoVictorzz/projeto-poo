package jogo.mecanicas;

import jogo.entidades.Particula;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Cria, atualiza e desenha as partículas dos efeitos visuais do jogo:
 * o dano recebido pela nave e a explosão dos inimigos.
 */
public class GeradorParticulas {
    private static final int QUANTIDADE_PARTICULAS_DANO = 25;
    private static final int QUANTIDADE_PARTICULAS_EXPLOSAO = 30;
    private static final int QUANTIDADE_CORES_EXPLOSAO = 3;

    private static final Color COR_DANO_COM_ESCUDO = new Color(120, 200, 255);
    private static final Color COR_DANO_VERMELHA = new Color(255, 70, 40);
    private static final Color COR_DANO_LARANJA = new Color(255, 170, 40);
    private static final Color COR_EXPLOSAO_CLARA = new Color(255, 255, 200);
    private static final Color COR_EXPLOSAO_AMARELA = new Color(225, 220, 60);
    private static final Color COR_EXPLOSAO_LARANJA = new Color(255, 120, 30);

    private static final double VELOCIDADE_MINIMA_DANO = 2;
    private static final double VELOCIDADE_MAXIMA_DANO = 7;
    private static final double TAMANHO_MINIMO_DANO = 4;
    private static final double TAMANHO_MAXIMO_DANO = 10;
    private static final int VIDA_MINIMA_DANO = 25;
    private static final int VIDA_MAXIMA_DANO = 45;

    private static final double VELOCIDADE_MINIMA_EXPLOSAO = 3;
    private static final double VELOCIDADE_MAXIMA_EXPLOSAO = 9;
    private static final double TAMANHO_MINIMO_EXPLOSAO = 3;
    private static final double TAMANHO_MAXIMO_EXPLOSAO = 8;
    private static final int VIDA_MINIMA_EXPLOSAO = 20;
    private static final int VIDA_MAXIMA_EXPLOSAO = 40;

    private final Random random = new Random();
    private final List<Particula> particulas = new ArrayList<>();

    /**
     * Solta partículas a partir do centro da nave quando ela é atingida.
     * São azuis se o escudo estiver ativo e vermelhas/laranjas se não estiver.
     *
     * @param centroX     posição x do centro da nave
     * @param centroY     posição y do centro da nave
     * @param escudoAtivo true se o escudo estava ativo no momento do golpe
     */
    public void criarDano(double centroX, double centroY, boolean escudoAtivo) {
        for (int i = 0; i < QUANTIDADE_PARTICULAS_DANO; i++) {
            Color cor;
            if (escudoAtivo) {
                cor = COR_DANO_COM_ESCUDO;
            } else if (random.nextBoolean()) {
                cor = COR_DANO_VERMELHA;
            } else {
                cor = COR_DANO_LARANJA;
            }

            particulas.add(new Particula(centroX, centroY, sortearAngulo(),
                    random.nextDouble(VELOCIDADE_MINIMA_DANO, VELOCIDADE_MAXIMA_DANO),
                    random.nextDouble(TAMANHO_MINIMO_DANO, TAMANHO_MAXIMO_DANO),
                    random.nextInt(VIDA_MINIMA_DANO, VIDA_MAXIMA_DANO), cor));
        }
    }

    /**
     * Cria uma explosão de partículas em cores de fogo no ponto informado.
     *
     * @param centroX posição x de onde as partículas saem
     * @param centroY posição y de onde as partículas saem
     */
    public void criarExplosao(double centroX, double centroY) {
        for (int i = 0; i < QUANTIDADE_PARTICULAS_EXPLOSAO; i++) {
            particulas.add(new Particula(centroX, centroY, sortearAngulo(),
                    random.nextDouble(VELOCIDADE_MINIMA_EXPLOSAO, VELOCIDADE_MAXIMA_EXPLOSAO),
                    random.nextDouble(TAMANHO_MINIMO_EXPLOSAO, TAMANHO_MAXIMO_EXPLOSAO),
                    random.nextInt(VIDA_MINIMA_EXPLOSAO, VIDA_MAXIMA_EXPLOSAO), sortearCorExplosao()));
        }
    }

    /**
     * Move todas as partículas e remove as que já terminaram de sumir.
     */
    public void atualizar() {
        for (Particula particula : particulas) {
            particula.atualizar();
        }
        particulas.removeIf(particula -> !particula.isAtivo());
    }

    /**
     * Desenha todas as partículas ativas.
     *
     * @param g contexto gráfico onde as partículas são desenhadas
     */
    public void desenhar(Graphics2D g) {
        for (Particula particula : particulas) {
            particula.desenhar(g);
        }
    }

    /**
     * Remove todas as partículas, usado ao reiniciar a partida ou trocar de fase.
     */
    public void limpar() {
        particulas.clear();
    }

    /**
     * Sorteia uma direção qualquer, em radianos, para a partícula sair.
     *
     * @return ângulo entre 0 e 2π
     */
    private double sortearAngulo() {
        return random.nextDouble(0, Math.PI * 2);
    }

    /**
     * Sorteia uma das três cores de fogo da explosão.
     *
     * @return a cor sorteada
     */
    private Color sortearCorExplosao() {
        return switch (random.nextInt(QUANTIDADE_CORES_EXPLOSAO)) {
            case 0 -> COR_EXPLOSAO_CLARA;
            case 1 -> COR_EXPLOSAO_AMARELA;
            default -> COR_EXPLOSAO_LARANJA;
        };
    }
}
