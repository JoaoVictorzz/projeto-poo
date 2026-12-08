package telas;

import java.awt.*;
import java.util.List;

public final class UtilidadesTelas {
    private static final Font FONTE_TITULO_RANKING = new Font("Arial", Font.BOLD, 26);
    private static final Font FONTE_RANKING = new Font("Arial", Font.PLAIN, 22);
    private static final int ESPACO_LINHA_RANKING = 34;
    private static final Color COR_DESTAQUE_RANKING = new Color(240, 190, 60);

    public static void desenharTextoCentralizado(Graphics2D g, String texto, int centroX, int y) {
        FontMetrics fm = g.getFontMetrics();
        int x = centroX - fm.stringWidth(texto) / 2;
        g.drawString(texto, x, y);
    }

    public static float aumentarOpacidade(float opacidade) {
        if (opacidade < 1.0f) {
            opacidade += 0.1f;

            if (opacidade > 1.0f) {
                opacidade = 1.0f;
            }
        }
        return opacidade;
    }

    /**
     * Desenha o título "RANKING" e as melhores pontuações salvas, uma por linha e centralizadas.
     * A pontuação da partida que acabou aparece destacada em amarelo, para o jogador ver sua posição.
     * Se ainda não houver pontuações salvas, mostra um aviso no lugar da lista.
     *
     * @param g              contexto gráfico onde o ranking é desenhado
     * @param ranking        pontuações salvas, da maior para a menor
     * @param pontuacaoAtual pontuação da partida que acabou de terminar
     * @param centroX        posição x do centro do ranking
     * @param y              posição y do título do ranking
     */
    public static void desenharRanking(Graphics2D g, List<Integer> ranking, int pontuacaoAtual, int centroX, int y) {
        g.setColor(Color.WHITE);
        g.setFont(FONTE_TITULO_RANKING);
        desenharTextoCentralizado(g, "RANKING", centroX, y);

        g.setFont(FONTE_RANKING);
        if (ranking.isEmpty()) {
            desenharTextoCentralizado(g, "Nenhuma pontuação salva ainda.", centroX, y + ESPACO_LINHA_RANKING);
            return;
        }

        boolean jaDestacou = false;
        for (int i = 0; i < ranking.size(); i++) {
            int pontos = ranking.get(i);

            //Destaca só a primeira linha igual à pontuação atual, caso existam pontuações repetidas.
            if (!jaDestacou && pontos == pontuacaoAtual) {
                g.setColor(COR_DESTAQUE_RANKING);
                jaDestacou = true;
            } else {
                g.setColor(Color.WHITE);
            }

            int posicao = i + 1;
            desenharTextoCentralizado(g, posicao + "º  -  " + pontos, centroX, y + ESPACO_LINHA_RANKING * posicao);
        }
    }
}
