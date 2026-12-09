package jogo.mecanicas;

import jogo.entidades.Nave;
import jogo.entidades.inimigos.Inimigo;
import jogo.entidades.obstaculos.Obstaculo;

import java.util.List;
import java.util.Random;

public class GerenciadorSpawn {
    private static final int CHANCE_SPAWN_OBSTACULO = 20;
    private static final int LIMITE_SORTEIO_PERCENTUAL = 100;

    private final Dificuldade dificuldade = new Dificuldade();
    private final FabricaInimigos fabricaInimigos = new FabricaInimigos();
    private final FabricaObstaculo fabricaObstaculo = new FabricaObstaculo();
    private final Random random = new Random();
    private int framesDesdeUltimoSpawn = 0;

    /**
     * Conta um quadro e, se já passou o intervalo da dificuldade, cria um inimigo
     * (e às vezes um obstáculo) nas listas recebidas.
     */
    public void atualizar(int largura, int altura, int pontuacao, int fase, Nave nave,
                          List<Inimigo> inimigos, List<Obstaculo> obstaculos) {
        framesDesdeUltimoSpawn++;
        if (framesDesdeUltimoSpawn <= dificuldade.intervaloSpawn(pontuacao)
                || !dificuldade.deveSpawnar(pontuacao)) {
            return;
        }
        inimigos.add(fabricaInimigos.criarInimigo(largura, altura, nave, fase));
        if (random.nextInt(LIMITE_SORTEIO_PERCENTUAL) < CHANCE_SPAWN_OBSTACULO) {
            obstaculos.add(fabricaObstaculo.criarObstaculo(largura, fase));
        }
        framesDesdeUltimoSpawn = 0;
    }

    public void reiniciar() {
        framesDesdeUltimoSpawn = 0;
    }
}
