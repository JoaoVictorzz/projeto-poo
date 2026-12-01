package jogo.entidades.obstaculos;

public class LixoEspacial extends Obstaculo{
    private static final double VELOCIDADE = 7;
    public static final int LARGURA = 60;
    public static final int ALTURA = 60;
    private static final String CAMINHO_IMAGEM = "/imagensObstaculos/Asteroide.png";

    public LixoEspacial(double posicaoX, double posicaoY){
        super(posicaoX, posicaoY, VELOCIDADE, LARGURA, ALTURA, CAMINHO_IMAGEM);
    }
}
