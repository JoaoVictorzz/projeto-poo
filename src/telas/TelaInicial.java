package telas;

import jogo.mecanicas.Botao;
import jogo.util.CarregadorImagem;

import java.awt.*;
import java.awt.image.BufferedImage;

public class TelaInicial {
    private static final int BOTAO_LARGURA = 200;
    private static final int BOTAO_ALTURA = 50;
    private static final int TITULO_Y = 300;
    private static final int DISTANCIA_ENTRE_ELEMENTOS = 100;
    private static final int MARGEM_PAINEL = 30;
    private static final int PAINEL_LARGURA = 320;
    private static final int PAINEL_ALTURA = 170;
    private static final int MOUSE_LARGURA = 30;
    private static final int MOUSE_ALTURA = 45;
    private static final String CAMINHO_IMAGEM_FUNDO = "/imagemTelas/imagemTelaInicial.png";
    private static final String CAMINHO_IMAGEM_MOUSE = "/imagemTelas/mouseEsquerdo.png";

    private float opacidade = 0.0f;
    private boolean mostrarControles = false;
    private final BufferedImage imagemMouse;
    private final Botao botaoJogar;
    private final Botao botaoSair;
    private final Botao botaoControles;
    private final BufferedImage imagemFundo;
    private final int larguraTela;
    private final int alturaTela;

    public TelaInicial(int larguraTela, int alturaTela) {
        this.larguraTela = larguraTela;
        this.alturaTela = alturaTela;
        imagemFundo = CarregadorImagem.carregar(CAMINHO_IMAGEM_FUNDO);
        imagemMouse = CarregadorImagem.carregar(CAMINHO_IMAGEM_MOUSE);
        int xBotao = (larguraTela - BOTAO_LARGURA) / 2;
        int yBotao = (alturaTela - BOTAO_ALTURA) / 2;
        botaoJogar = new Botao(xBotao, yBotao, BOTAO_LARGURA, BOTAO_ALTURA, "JOGAR");
        botaoSair = new Botao(xBotao, yBotao + DISTANCIA_ENTRE_ELEMENTOS, BOTAO_LARGURA, BOTAO_ALTURA, "SAIR");
        botaoControles = new Botao(xBotao, yBotao + DISTANCIA_ENTRE_ELEMENTOS * 2, BOTAO_LARGURA, BOTAO_ALTURA, "CONTROLES");
    }

    public void desenhar(Graphics2D g, int largura, int altura) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, largura, altura);
        g.drawImage(imagemFundo, 0, 0, largura, altura, null);

        g.setFont(new Font("Arial", Font.BOLD, 70));
        g.setColor(Color.WHITE);
        UtilidadesTelas.desenharTextoCentralizado(g, "SPACE SURVIVOR", largura / 2, TITULO_Y);

        g.setFont(new Font("Arial", Font.PLAIN, 30));
        botaoJogar.desenhar(g);
        botaoSair.desenhar(g);
        botaoControles.desenhar(g);

        if (mostrarControles) {
            desenharPainelControles(g);
        }
    }

    private void desenharPainelControles(Graphics2D g) {
        int x = larguraTela - PAINEL_LARGURA - MARGEM_PAINEL;
        int y = alturaTela - PAINEL_ALTURA - MARGEM_PAINEL;

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(x, y, PAINEL_LARGURA, PAINEL_ALTURA);
        g.setColor(Color.WHITE);
        g.drawRect(x, y, PAINEL_LARGURA, PAINEL_ALTURA);

        g.setFont(new Font("Arial", Font.BOLD, 26));
        g.drawString("CONTROLES", x + 20, y + 40);

        g.setFont(new Font("Arial", Font.PLAIN, 22));
        g.drawString("W / A / S / D - Mover", x + 20, y + 90);
        g.drawImage(imagemMouse, x + 20, y + 102, MOUSE_LARGURA, MOUSE_ALTURA, null);
        g.drawString("- Atirar", x + 20 + MOUSE_LARGURA + 15, y + 130);
    }

    /** Escurece a tela inicial conforme a opacidade da transição. */
    public void desenharEscurecimento(Graphics2D g, int largura, int altura) {
        Composite compositeOriginal = g.getComposite();
        g.setColor(Color.BLACK);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacidade));
        g.fillRect(0, 0, largura, altura);
        g.setComposite(compositeOriginal);
    }

    public boolean clicouControles(int mouseX, int mouseY) {
        return botaoControles.detectarClique(mouseX, mouseY);
    }

    public void alternarControles() {
        mostrarControles = !mostrarControles;
    }

    public boolean clicouJogar(int mouseX, int mouseY) {
        return botaoJogar.detectarClique(mouseX, mouseY);
    }

    public boolean clicouSair(int mouseX, int mouseY) {
        return botaoSair.detectarClique(mouseX, mouseY);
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
