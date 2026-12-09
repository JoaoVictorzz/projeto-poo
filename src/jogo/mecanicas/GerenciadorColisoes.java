package jogo.mecanicas;

import jogo.entidades.Nave;
import jogo.entidades.Projetil;
import jogo.entidades.inimigos.Inimigo;
import jogo.entidades.obstaculos.Obstaculo;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Verifica as colisões da partida (tiros contra inimigos e obstáculos, nave contra inimigos e obstáculos)
 * e controla o intervalo mínimo entre um dano e outro na nave.
 */
public class GerenciadorColisoes {
    private static final long COOLDOWN_DANO_RECEBIDO = 1_000_000_000L;

    private final GeradorParticulas geradorParticulas;
    private long instanteUltimoDanoRecebido = 0;

    /**
     * @param geradorParticulas usado para mostrar o dano na nave e a explosão dos inimigos
     */
    public GerenciadorColisoes(GeradorParticulas geradorParticulas) {
        this.geradorParticulas = geradorParticulas;
    }

    /**
     * Verifica se algum projétil atingiu um inimigo. Cada projétil acerta no máximo um inimigo
     * e é marcado como colidido; o inimigo atingido recebe dano e, se morrer, explode.
     *
     * @param projeteis projéteis do jogador
     * @param inimigos  inimigos na tela
     * @return os inimigos que morreram neste quadro, para o jogo somar os pontos e sortear power-ups
     */
    public List<Inimigo> processarTirosContraInimigos(List<Projetil> projeteis, List<Inimigo> inimigos) {
        List<Inimigo> mortos = new ArrayList<>();

        for (Projetil projetil : projeteis) {
            for (Inimigo inimigo : inimigos) {
                if (projetil.isAtivo() && inimigo.isAtivo()
                        && projetil.getRetangulo().intersects(inimigo.getRetangulo())) {
                    inimigo.receberDano();
                    if (!inimigo.isAtivo()) {
                        explodir(inimigo);
                        mortos.add(inimigo);
                    }
                    projetil.marcarColidiu();
                    break;
                }
            }
        }
        return mortos;
    }

    /**
     * Obstáculos não são destruídos, mas bloqueiam os tiros que acertam neles.
     *
     * @param projeteis  projéteis do jogador
     * @param obstaculos obstáculos na tela
     */
    public void processarTirosContraObstaculos(List<Projetil> projeteis, List<Obstaculo> obstaculos) {
        for (Projetil projetil : projeteis) {
            for (Obstaculo obstaculo : obstaculos) {
                if (projetil.isAtivo() && projetil.getRetangulo().intersects(obstaculo.getRetangulo())) {
                    projetil.marcarColidiu();
                    break;
                }
            }
        }
    }

    /**
     * Verifica se a nave encostou em algum inimigo. O inimigo ataca a nave (cada tipo do seu jeito),
     * respeitando o intervalo mínimo entre um dano e outro. Se o inimigo morrer no ataque
     * (como o kamikaze), ele explode.
     *
     * @param nave     nave do jogador
     * @param inimigos inimigos na tela
     */
    public void processarColisaoNaveComInimigos(Nave nave, List<Inimigo> inimigos) {
        long agora = System.nanoTime();
        if (!podeReceberDano(agora)) {
            return;
        }

        for (Inimigo inimigo : inimigos) {
            if (inimigo.isAtivo() && inimigo.getRetangulo().intersects(nave.getRetangulo())) {
                inimigo.atacar(nave);
                registrarDano(nave, agora);
                if (!inimigo.isAtivo()) {
                    explodir(inimigo);
                }
                return;
            }
        }
    }

    /**
     * Encostar num obstáculo tira uma vida da nave, respeitando o mesmo intervalo de dano dos inimigos.
     *
     * @param nave       nave do jogador
     * @param obstaculos obstáculos na tela
     */
    public void processarColisaoNaveComObstaculos(Nave nave, List<Obstaculo> obstaculos) {
        long agora = System.nanoTime();
        if (!podeReceberDano(agora)) {
            return;
        }

        for (Obstaculo obstaculo : obstaculos) {
            if (obstaculo.getRetangulo().intersects(nave.getRetangulo())) {
                nave.receberDano();
                registrarDano(nave, agora);
                return;
            }
        }
    }

    /**
     * Zera o intervalo de dano, para a próxima partida ou fase começar sem esperar.
     */
    public void reiniciarCooldown() {
        instanteUltimoDanoRecebido = 0;
    }

    /**
     * @param agora instante atual, em nanossegundos
     * @return true se já passou o intervalo mínimo desde o último dano
     */
    private boolean podeReceberDano(long agora) {
        return agora - instanteUltimoDanoRecebido > COOLDOWN_DANO_RECEBIDO;
    }

    /**
     * Mostra as partículas de dano na nave e guarda o instante, para começar a contar o intervalo.
     *
     * @param nave  nave que foi atingida
     * @param agora instante do dano, em nanossegundos
     */
    private void registrarDano(Nave nave, long agora) {
        geradorParticulas.criarDano(nave.getCentroX(), nave.getCentroY(), nave.isEscudoAtivo());
        instanteUltimoDanoRecebido = agora;
    }

    /**
     * Cria a explosão de partículas no centro do inimigo que morreu.
     *
     * @param inimigo inimigo que acabou de morrer
     */
    private void explodir(Inimigo inimigo) {
        Rectangle retangulo = inimigo.getRetangulo();
        geradorParticulas.criarExplosao(retangulo.getCenterX(), retangulo.getCenterY());
    }
}
