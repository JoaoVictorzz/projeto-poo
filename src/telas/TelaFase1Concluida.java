package telas;

import jogo.mecanicas.Botao;

import java.awt.*;

public class TelaFase1Concluida {
    private final Botao botaoContinuar;
    private static final int BOTAO_LARGURA = 180;
    private static final int BOTAO_ALTURA = 55;

    public TelaFase1Concluida(int larguraTela, int alturaTela) {

        int botaoX = (larguraTela - BOTAO_LARGURA) / 2;
        int botaoY = alturaTela / 2 + 80;

        botaoContinuar = new Botao(botaoX, botaoY, BOTAO_LARGURA, BOTAO_ALTURA, "CONTINUAR");
    }

    /**
     * Desenha a tela da fase 1 concluida, com o fundo do jogo escurecido
     *
     * @param g         desenha
     * @param largura   largura da tela
     * @param altura    altura da tela
     * @param pontuacao pontuacao atual do jogo
     */
    public void desenhar(Graphics2D g, int largura, int altura, int pontuacao) {
        Composite compositeOriginal = g.getComposite();

        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.90f));

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, largura, altura);

        g.setComposite(compositeOriginal);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 48));

        UtilidadesTelas.desenharTextoCentralizado(g, "FASE 1 CONCLUÍDA", largura / 2, altura / 2 - 100);

        g.setFont(new Font("Arial", Font.BOLD, 25));

        UtilidadesTelas.desenharTextoCentralizado(g, "Pontuação: " + pontuacao, largura / 2, altura / 2 - 20);

        g.setFont(new Font("Arial", Font.BOLD, 20));
        botaoContinuar.desenhar(g);
    }

    /**
     * Verifica se o jogador clicou no botão continuar.
     *
     * @param mouseX posição horizontal do cursor do mouse
     * @param mouseY posição vertical do cursor do mouse
     * @return true se o botão foi clicado, false caso contrário
     */
    public boolean clicouContinuar(int mouseX, int mouseY) {
        return botaoContinuar.detectarClique(mouseX, mouseY);
    }
}
