package cenario;

import jogo.util.CarregadorImagem;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

public class Cenario {

    private static final int QUANTIDADE_ESTRELAS = 150;
    private static final int TAMANHO_MAXIMO_ESTRELA = 3;
    private static final String CAMINHO_IMAGEM_PLANETA_ROXO = "/imagensPlanetas/planetaRoxo.png";
    private static final String CAMINHO_IMAGEM_PLANETA_AMARELO = "/imagensPlanetas/planetaAmarelo.png";
    private static final Color COR_FASE_1 = new Color(36, 19, 56);
    private static final Color COR_FASE_2 = new Color(45, 0, 0);
    private static final int PLANETA_ROXO_X = 80;
    private static final int PLANETA_ROXO_Y = 20;
    private static final int PLANETA_ROXO_TAMANHO = 300;
    private static final int PLANETA_AMARELO_X = 1200;
    private static final int PLANETA_AMARELO_Y = -300;
    private static final int PLANETA_AMARELO_TAMANHO = 700;

    private final double[] posicaoEstrelasX = new double[QUANTIDADE_ESTRELAS];
    private final double[] posicaoEstrelasY = new double[QUANTIDADE_ESTRELAS];
    private final int[] tamanhoEstrelas = new int[QUANTIDADE_ESTRELAS];
    private final BufferedImage imagemPlanetaRoxo;
    private final BufferedImage imagemPlanetaAmarelo;
    private final Random random = new Random();

    /**
     * Inicializa as posições e os tamanhos das estrelas,
     * carrega as imagens dos planetas.
     */
    public Cenario() {
        for (int i = 0; i < QUANTIDADE_ESTRELAS; i++) {
            posicaoEstrelasX[i] = random.nextDouble();
            posicaoEstrelasY[i] = random.nextDouble();
            tamanhoEstrelas[i] = random.nextInt(TAMANHO_MAXIMO_ESTRELA) + 1;
        }

        imagemPlanetaRoxo = CarregadorImagem.carregar(CAMINHO_IMAGEM_PLANETA_ROXO);
        imagemPlanetaAmarelo = CarregadorImagem.carregar(CAMINHO_IMAGEM_PLANETA_AMARELO);
    }

    /**
     * Desenha o fundo, as estrelas e o planeta da fase atual.
     *
     * @param g         contexto gráfico onde o cenário é desenhado
     * @param largura   largura da tela
     * @param altura    altura da tela
     * @param faseAtual fase do jogo (o cenário muda em cada fase)
     */
    public void desenhar(Graphics2D g, int largura, int altura, int faseAtual) {
        if (faseAtual == 1) {
            desenharFundo(g, largura, altura, COR_FASE_1);

            g.setColor(Color.WHITE);
            desenharEstrelas(g, largura, altura);

            g.drawImage(imagemPlanetaRoxo, PLANETA_ROXO_X, PLANETA_ROXO_Y,
                    PLANETA_ROXO_TAMANHO, PLANETA_ROXO_TAMANHO, null);
        } else if (faseAtual == 2) {
            desenharFundo(g, largura, altura, COR_FASE_2);

            g.setColor(Color.YELLOW);
            desenharEstrelas(g, largura, altura);

            g.drawImage(imagemPlanetaAmarelo, PLANETA_AMARELO_X, PLANETA_AMARELO_Y,
                    PLANETA_AMARELO_TAMANHO, PLANETA_AMARELO_TAMANHO, null);
        } else {
            throw new IllegalStateException("Fase inexistente: " + faseAtual);
        }
    }

    /**
     * Pinta o fundo com um degradê vertical: preto, a cor da fase no meio, e preto.
     *
     * @param g         contexto gráfico onde o fundo é desenhado
     * @param largura   largura da tela
     * @param altura    altura da tela
     * @param corCentro cor do meio do degradê
     */
    private void desenharFundo(Graphics2D g, int largura, int altura, Color corCentro) {
        g.setPaint(new LinearGradientPaint(
                0, 0, 0, altura,
                new float[]{0f, 0.5f, 1f},
                new Color[]{Color.BLACK, corCentro, Color.BLACK}
        ));
        g.fillRect(0, 0, largura, altura);
    }

    /**
     * Desenha as estrelas nas posições previamente definidas.
     *
     * @param g       desenha
     * @param largura largura da tela(as estrelas são desenhadas nesse limite)
     * @param altura  altura da tela
     */
    private void desenharEstrelas(Graphics2D g, int largura, int altura) {
        for (int i = 0; i < QUANTIDADE_ESTRELAS; i++) {
            g.fillOval(
                    (int) (posicaoEstrelasX[i] * largura), (int) (posicaoEstrelasY[i] * altura),
                    tamanhoEstrelas[i], tamanhoEstrelas[i]
            );
        }
    }
}
