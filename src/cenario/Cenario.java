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
     *
     * @param g         desenha
     * @param largura   largura da tela
     * @param altura    altura da tela
     * @param faseAtual fase do jogo(o cenário muda em cada fase)
     */
    public void desenhar(Graphics2D g, int largura, int altura, int faseAtual) {
        if (faseAtual == 1) {
            g.setPaint(new LinearGradientPaint(
                    0, 0, 0, altura,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{Color.BLACK, new Color(36, 19, 56), Color.BLACK}
            ));
            g.fillRect(0, 0, largura, altura);

            g.setColor(Color.WHITE);
            desenharEstrelas(g, largura, altura);

            g.drawImage(imagemPlanetaRoxo, 80, 20, 300, 300, null);
        } else if (faseAtual == 2) {
            g.setPaint(new LinearGradientPaint(
                    0, 0, 0, altura,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{Color.BLACK, new Color(45, 0, 0), Color.BLACK}
            ));
            g.fillRect(0, 0, largura, altura);

            g.setColor(Color.YELLOW);
            desenharEstrelas(g, largura, altura);

            g.drawImage(imagemPlanetaAmarelo, 1200, -300, 700, 700, null);
        } else {
            throw new IllegalStateException("Fase inexistente: " + faseAtual);
        }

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
