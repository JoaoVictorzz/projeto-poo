package jogo.mecanicas;

import jogo.entidades.Nave;
import jogo.entidades.Projetil;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GerenciadorTiros {

    private static final long COOLDOWN_TIRO_NAVE = 500_000_000L;

    private final List<Projetil> projeteis = new ArrayList<>();
    private long instanteUltimoDisparo = 0;

    /** Atira da ponta da nave, respeitando o intervalo mínimo entre tiros. */
    public void atirar(Nave nave) {
        long agora = System.nanoTime();
        if (agora - instanteUltimoDisparo <= COOLDOWN_TIRO_NAVE) {
            return;
        }
        projeteis.add(new Projetil(nave.getPontaX(), nave.getPontaY(), nave.getAngulo()));
        instanteUltimoDisparo = agora;
    }

    public void mover() {
        for (Projetil projetil : projeteis) {
            projetil.mover();
        }
    }

    public void desenhar(Graphics2D g) {
        for (Projetil projetil : projeteis) {
            projetil.desenhar(g);
        }
    }

    public List<Projetil> getProjeteis() {
        return projeteis;
    }

    public void limpar() {
        projeteis.clear();
        instanteUltimoDisparo = 0;
    }
}