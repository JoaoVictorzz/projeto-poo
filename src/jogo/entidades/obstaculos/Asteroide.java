package jogo.entidades.obstaculos;

public class Asteroide extends Obstaculo {
    private static final double VELOCIDADE = 5;
    public static final int LARGURA = 140;
    public static final int ALTURA = 140;
    private static final String CAMINHO_IMAGEM = "/imagensObstaculos/Asteroide.png";

    public Asteroide(double posicaoX, double posicaoY) {
        super(posicaoX, posicaoY, VELOCIDADE, LARGURA, ALTURA, CAMINHO_IMAGEM);
    }
}
