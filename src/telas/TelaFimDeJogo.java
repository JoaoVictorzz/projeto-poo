
package telas;

import jogo.mecanicas.Botao;

import java.awt.*;
import java.util.List;

public class TelaFimDeJogo {
    private static final int BOTAO_LARGURA = 160;
    private static final int BOTAO_ALTURA = 50;
    private static final int TITULO_Y = 200;
    private static final int DISTANCIA_ENTRE_ELEMENTOS = 100;
    private static final int DISTANCIA_RANKING_DO_CENTRO = 400;
    private static final Color COR_TITULO = new Color(120, 10, 10);
    private static final Color COR_FUNDO_FIM_DE_JOGO = new Color(10, 10, 15);
    private float opacidade = 0.0f;
    private final Botao botaoReiniciar;
    private final Botao botaoMenu;

    public TelaFimDeJogo(int larguraTela, int alturaTela) {
        int xBotao = (larguraTela - BOTAO_LARGURA) / 2;
        int yBotao = (alturaTela - BOTAO_ALTURA) / 2;

        botaoReiniciar = new Botao(xBotao, yBotao, BOTAO_LARGURA, BOTAO_ALTURA, "REINICIAR");
        botaoMenu = new Botao(xBotao, yBotao + DISTANCIA_ENTRE_ELEMENTOS, BOTAO_LARGURA, BOTAO_ALTURA, "MENU");
    }

    /**
     * Desenha a tela de fim de jogo, com a pontuação da partida, os botões e, à direita, o ranking salvo.
     *
     * @param g         desenha
     * @param largura   largura da tela
     * @param altura    altura da tela
     * @param pontuacao pontuacao atual do jogo
     * @param ranking   melhores pontuações salvas, da maior para a menor
     */
    private void desenharConteudo(Graphics2D g, int largura,
                         int altura, int pontuacao, List<Integer> ranking) {
        g.setColor(COR_FUNDO_FIM_DE_JOGO);
        g.fillRect(0, 0, largura, altura);

        g.setColor(COR_TITULO);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        UtilidadesTelas.desenharTextoCentralizado(g, "FIM DE JOGO", largura / 2, TITULO_Y);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));

        UtilidadesTelas.desenharTextoCentralizado(g, "Pontuação: " + pontuacao,
                largura / 2, TITULO_Y + DISTANCIA_ENTRE_ELEMENTOS);

        botaoReiniciar.desenhar(g);
        botaoMenu.desenhar(g);

        UtilidadesTelas.desenharRanking(g, ranking, pontuacao,
                largura / 2 + DISTANCIA_RANKING_DO_CENTRO, TITULO_Y + DISTANCIA_ENTRE_ELEMENTOS);
    }

    public void desenhar(Graphics2D g, int largura, int altura,
                         int pontuacao, List<Integer> ranking) {

        Composite compositeOriginal = g.getComposite();

        g.setComposite(AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER, opacidade));

        desenharConteudo(g, largura, altura, pontuacao, ranking);

        g.setComposite(compositeOriginal);
    }

    /**
     * Verifica se o botão reiniciar foi clicado
     *
     * @param mouseX coordenada x do mouse
     * @param mouseY coordenada y do mouse
     * @return true se clicou, false se não detectou clique
     */
    public boolean clicouReiniciar(int mouseX, int mouseY) {
        return botaoReiniciar.detectarClique(mouseX, mouseY);
    }

    /**
     * Verifica se o botão menu foi clicado
     *
     * @param mouseX coordenada x do mouse
     * @param mouseY coordenada y do mouse
     * @return true se clicou, false se não detectou clique
     */
    public boolean clicouMenu(int mouseX, int mouseY) {
        return botaoMenu.detectarClique(mouseX, mouseY);
    }

    public float getOpacidade() {
        return opacidade;
    }

    public void aumentarOpacidade() {
        opacidade = UtilidadesTelas.aumentarOpacidade(opacidade);
    }

    public void reiniciarOpacidade() {
        opacidade = 0.0f;
    }
}
