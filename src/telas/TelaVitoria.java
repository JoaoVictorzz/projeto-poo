package telas;

import jogo.mecanicas.Botao;

import java.awt.*;
import java.util.List;

public class TelaVitoria {
    private static final int BOTAO_LARGURA = 160;
    private static final int BOTAO_ALTURA = 50;
    private static final int TITULO_Y = 200;
    private static final int DISTANCIA_ENTRE_ELEMENTOS = 100;
    private static final int DISTANCIA_RANKING_DO_CENTRO = 400;
    private static final Color COR_FUNDO_VITORIA = new Color(10, 10, 15);
    private final Botao botaoMenu;

    public TelaVitoria(int larguraTela, int alturaTela) {
        int xBotao = (larguraTela - BOTAO_LARGURA) / 2;
        int yBotao = (alturaTela - BOTAO_ALTURA) / 2;

        botaoMenu = new Botao(xBotao, yBotao, BOTAO_LARGURA, BOTAO_ALTURA, "MENU");
    }

    /**
     * Desenha a tela de vitória, com a pontuação final, o botão de menu e, à direita, o ranking salvo.
     *
     * @param g           contexto gráfico onde a tela é desenhada
     * @param larguraTela largura da tela
     * @param alturaTela  altura da tela
     * @param pontuacao   pontuação final da partida
     * @param ranking     melhores pontuações salvas, da maior para a menor
     */
    public void desenhar(Graphics2D g, int larguraTela, int alturaTela, int pontuacao, List<Integer> ranking) {
        g.setColor(COR_FUNDO_VITORIA);
        g.fillRect(0, 0, larguraTela, alturaTela);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        UtilidadesTelas.desenharTextoCentralizado(g, "VITÓRIA", larguraTela / 2, TITULO_Y);

        g.setFont(new Font("Arial", Font.BOLD, 30));
        UtilidadesTelas.desenharTextoCentralizado(g, "Pontuação: " + pontuacao,
                larguraTela / 2, TITULO_Y + DISTANCIA_ENTRE_ELEMENTOS);

        botaoMenu.desenhar(g);

        UtilidadesTelas.desenharRanking(g, ranking, pontuacao,
                larguraTela / 2 + DISTANCIA_RANKING_DO_CENTRO, TITULO_Y + DISTANCIA_ENTRE_ELEMENTOS);
    }

    public boolean clicouMenu(int mouseX, int mouseY) {
        return botaoMenu.detectarClique(mouseX, mouseY);
    }

}
