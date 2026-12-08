package jogo.entidades.obstaculos;

public class LixoEspacial extends Obstaculo {
    private static final double VELOCIDADE = 8;
    public static final int LARGURA = 110;
    public static final int ALTURA = 110;
    private static final String CAMINHO_IMAGEM = "/imagensObstaculos/LixoEspacial.png";

    public LixoEspacial(double posicaoX, double posicaoY) {
        super(posicaoX, posicaoY, VELOCIDADE, LARGURA, ALTURA, CAMINHO_IMAGEM);
    }
}
