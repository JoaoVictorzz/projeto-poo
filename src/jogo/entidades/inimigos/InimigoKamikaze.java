package jogo.entidades.inimigos;

import jogo.entidades.Nave;

import java.awt.*;

public class InimigoKamikaze extends Inimigo {
    public static final int LARGURA = 60;
    public static final int ALTURA = 60;
    private static final int VELOCIDADE = 10;
    private static final int PONTOS = 9;
    private static final String CAMINHO_IMAGEM = "/imagensInimigos/inimigoKamikaze.png";

    private final Nave alvo;
    private double rotacao;

    public InimigoKamikaze(double posicaoX, double posicaoY, Nave alvo) {
        super(posicaoX, posicaoY, VELOCIDADE, LARGURA, ALTURA, PONTOS, CAMINHO_IMAGEM);
        this.alvo = alvo;
    }

    // Persegue a nave virando em direção a ela.
    @Override
    public void mover() {
        rotacao = calcularAnguloAte(alvo);
        seguirNave(alvo);
    }

    //Desenha o kamikaze girado em direção a nave
    @Override
    public void desenhar(Graphics2D g) {
        Graphics2D gCopia = (Graphics2D) g.create();
        gCopia.rotate(rotacao, getCentroX(), getCentroY());
        gCopia.drawImage(getImagemInimigo(), (int) posicaoX, (int) posicaoY, LARGURA, ALTURA, null);
        gCopia.dispose();
    }

    //Ao encostar na nave, tira uma vida dela e se destrói.
    @Override
    public void atacar(Nave nave) {
        super.atacar(nave);
        receberDano();
    }
}
