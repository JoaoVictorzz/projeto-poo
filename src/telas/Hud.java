package telas;

import jogo.mecanicas.Botao;

import java.awt.*;

/**
 * Informações mostradas por cima da partida: pontuação, vidas e o botão de pausa.
 */
public class Hud {
    private static final int BOTAO_PAUSAR_X = 70;
    private static final int BOTAO_PAUSAR_Y = 700;
    private static final int BOTAO_PAUSAR_LARGURA = 100;
    private static final int BOTAO_PAUSAR_ALTURA = 40;
    private static final String TEXTO_BOTAO_PAUSAR = "PAUSAR";
    private static final Font FONTE_HUD = new Font("Arial", Font.BOLD, 22);
    private static final int POSICAO_X = 30;
    private static final int PONTUACAO_Y = 40;
    private static final int VIDAS_Y = 90;

    private final Botao botaoPausar = new Botao(BOTAO_PAUSAR_X, BOTAO_PAUSAR_Y,
            BOTAO_PAUSAR_LARGURA, BOTAO_PAUSAR_ALTURA, TEXTO_BOTAO_PAUSAR);

    /**
     * Desenha a pontuação, as vidas e o botão de pausa.
     *
     * @param g         contexto gráfico onde o HUD é desenhado
     * @param pontuacao pontuação atual da partida
     * @param vidas     vidas restantes da nave
     */
    public void desenhar(Graphics2D g, int pontuacao, int vidas) {
        g.setColor(Color.WHITE);
        g.setFont(FONTE_HUD);
        g.drawString("Pontuação: " + pontuacao, POSICAO_X, PONTUACAO_Y);
        g.drawString("Vidas: " + vidas, POSICAO_X, VIDAS_Y);
        botaoPausar.desenhar(g);
    }

    /**
     * Verifica se o clique foi no botão PAUSAR.
     *
     * @param mouseX posição x do clique
     * @param mouseY posição y do clique
     * @return true se clicou no botão, false caso contrário
     */
    public boolean clicouPausar(int mouseX, int mouseY) {
        return botaoPausar.detectarClique(mouseX, mouseY);
    }
}
