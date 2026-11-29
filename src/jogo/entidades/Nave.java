package jogo.entidades;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.net.URL;

public class Nave implements ObjetoJogo{
    private static final double VELOCIDADE = 12;
    private static final int VIDA_INICIAL = 3;
    private static final int LARGURA = 60;
    private static final int ALTURA = 50;
    private static final String CAMINHO_IMAGEM_NAVE = "/imagensInimigos/NaveJogador1.png";
    private final BufferedImage imagemNave;
    private double posicaoX, posicaoY;
    private int vida;
    private boolean vivo;
    private double rotacao;
    private double velocidadeAtual = VELOCIDADE;
    private static final String CAMINHO_IMAGEM_ESCUDO = "/imagenspowerups/shield.png";
    private static final int TAMANHO_ESCUDO = 100;
    private static final float OPACIDADE_ESCUDO = 0.6f;
    private final BufferedImage imagemEscudo;
    private int quadrosRestantesVelocidade;
    private int quadrosRestantesEscudo;
    private static final int DURACAO_VELOCIDADE_QUADROS = 480;
    private static final int DURACAO_ESCUDO_QUADROS = 600;
    private boolean escudoAtivo = false;

    public Nave(double posicaoX, double posicaoY) {
        this.posicaoX = posicaoX;
        this.posicaoY = posicaoY;
        this.vida = VIDA_INICIAL;
        this.imagemNave = carregarImagem(CAMINHO_IMAGEM_NAVE);
        this.imagemEscudo = carregarImagem(CAMINHO_IMAGEM_ESCUDO);
        this.vivo = true;
    }

    //Lê a imagem escolhida, captura erros que ocorrerem na leitura da imagem.
    //Devolve null se falhar.
    private BufferedImage carregarImagem(String caminho) {
        URL recurso = getClass().getResource(caminho);
        if (recurso == null) {
            System.out.println("Imagem não encontrada: " + caminho);
            return null;
        }
        try {
            return ImageIO.read(recurso);
        } catch (IOException e) {
            System.out.println("Erro na leitura da imagem: " + caminho);
            return null;
        }
    }

    //Desenha a nave girada em relação ao seu centro, depois o escudo (sem girar), se ativo.
    @Override
    public void desenhar(Graphics2D g) {
        Graphics2D gCopia = (Graphics2D) g.create();
        gCopia.rotate(rotacao, getCentroX(), getCentroY());
        gCopia.drawImage(imagemNave, (int) posicaoX, (int) posicaoY, LARGURA, ALTURA, null);
        gCopia.dispose();

        if (escudoAtivo && imagemEscudo != null) {
            desenharEscudo(g);
        }
    }

    //Desenha a imagem do escudo translúcida e centralizada na nave.
    private void desenharEscudo(Graphics2D g) {
        Graphics2D gEscudo = (Graphics2D) g.create();
        gEscudo.setComposite(AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER, OPACIDADE_ESCUDO));

        int x = (int) getCentroX() - TAMANHO_ESCUDO / 2;
        int y = (int) getCentroY() - TAMANHO_ESCUDO / 2;
        gEscudo.drawImage(imagemEscudo, x, y, TAMANHO_ESCUDO, TAMANHO_ESCUDO, null);
        gEscudo.dispose();
    }

    @Override
    public boolean isAtivo() {
        return vivo;
    }

    @Override
    public Rectangle getRetangulo() {
        return new Rectangle((int) posicaoX, (int) posicaoY, LARGURA, ALTURA);
    }

    // Move a nave na direção indicada (-1, 0 ou 1 por eixo) e a mantém dentro da tela.
    // larguraTela e alturaTela são o tamanho atual da área de jogo.
    public void mover(int direcaoX, int direcaoY, int larguraTela, int alturaTela) {
        posicaoX += direcaoX * velocidadeAtual;
        posicaoY += direcaoY * velocidadeAtual;

        posicaoX = Math.max(0, Math.min(posicaoX, larguraTela - LARGURA));
        posicaoY = Math.max(0, Math.min(posicaoY, alturaTela - ALTURA));
    }

    //Gira a ponta da nave para o mouse, facilita a jogabilidade
    public void guiarDirecaoNave(int mouseX, int mouseY) {
        rotacao = Math.atan2(mouseY - getCentroY(), mouseX - getCentroX());
    }
    //Retorna o ângulo atual da nave, usado para posicionar o projétil corretamente.
    public double getAngulo() {
        return rotacao;
    }

    public int getVida() {
        return vida;
    }

    public void receberDano() {
        if(!escudoAtivo) {
            vida -= 1;
        }
    }

    public void ganharVida(){
        if (vida < VIDA_INICIAL) {
            vida += 1;
        }
    }

    public void aumentarVelocidade() {
        this.velocidadeAtual = VELOCIDADE * 1.3;
        quadrosRestantesVelocidade = DURACAO_VELOCIDADE_QUADROS;
    }

    public void ativarEscudo() {
        escudoAtivo = true;
        quadrosRestantesEscudo = DURACAO_ESCUDO_QUADROS;
    }

    public void atualizarPowerUps() {

        if(quadrosRestantesVelocidade > 0) {
            quadrosRestantesVelocidade--;
            if(quadrosRestantesVelocidade == 0) {
                velocidadeAtual = VELOCIDADE;
            }
        }

        if(quadrosRestantesEscudo > 0) {
            quadrosRestantesEscudo--;
            if(quadrosRestantesEscudo == 0) {
                escudoAtivo = false;
            }
        }
    }

    //Retornam respectivamente as posições x e y do centro da nave
    public double getCentroX() {
        return posicaoX + LARGURA / 2.0;
    }

    public double getCentroY() {
        return posicaoY + ALTURA / 2.0;
    }

    //Retornam as posições das pontas da nave, onde nascem os projéteis da nave.
    public double getPontaX() {
        return getCentroX() + Math.cos(rotacao) * (LARGURA / 2.0);
    }

    public double getPontaY() {
        return getCentroY() + Math.sin(rotacao) * (LARGURA / 2.0);
    }

    public boolean isEscudoAtivo() {
        return escudoAtivo;
    }
}