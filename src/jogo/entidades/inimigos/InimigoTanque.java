package jogo.entidades.inimigos;

import jogo.entidades.Nave;

import java.awt.*;

public class InimigoTanque extends Inimigo {
    public static final int LARGURA = 90;
    public static final int ALTURA = 90;
    private static final int VELOCIDADE = 8;
    private static final int PONTOS = 15;
    private static final int VIDAS_INICIAIS = 3;
    private static final String CAMINHO_IMAGEM = "/imagensInimigos/inimigoTanque.png";

    private final Nave alvo;
    private double rotacao;
    private int vidas = VIDAS_INICIAIS;

    public InimigoTanque(double posicaoX, double posicaoY, Nave alvo) {
        super(posicaoX, posicaoY, VELOCIDADE, LARGURA, ALTURA, PONTOS, CAMINHO_IMAGEM);
        this.alvo = alvo;
    }

    //Persegue a nave lentamente, sempre virado pra ela.
    @Override
    public void mover() {
        rotacao = calcularAnguloAte(alvo);
        seguirNave(alvo);
    }

    //Perde uma vida por golpe e só morre quando as vidas acabam.
    @Override
    public void receberDano() {
        vidas--;
        if (vidas <= 0) {
            super.receberDano();
        }
    }

    @Override
    public void desenhar(Graphics2D g) {
        Graphics2D gCopia = (Graphics2D) g.create();
        //A imagem foi desenhada com a frente para baixo, por isso o ajuste de -90°.
        gCopia.rotate(rotacao - Math.PI / 2, getCentroX(), getCentroY());
        gCopia.drawImage(getImagemInimigo(), (int) posicaoX, (int) posicaoY, LARGURA, ALTURA, null);
        gCopia.dispose();
    }

    //Ao encostar na nave, tira uma vida dela e também perde uma vida.
    @Override
    public void atacar(Nave nave) {
        super.atacar(nave);
        receberDano();
    }
}
