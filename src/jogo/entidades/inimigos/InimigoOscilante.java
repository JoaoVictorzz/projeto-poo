package jogo.entidades.inimigos;

public class InimigoOscilante extends Inimigo{
    public static final int LARGURA = 90;
    public static final int ALTURA = 80;
    private static final int VELOCIDADE = 10;
    private static final int LIMITE_OSCILACAO = 120;
    private static final int PONTOS = 13;
    private int direcaoHorizontal = 1;
    private final double posicaoXInicial = posicaoX;

    public InimigoOscilante(double posicaoX, double posicaoY) {
        super(posicaoX, posicaoY, VELOCIDADE, LARGURA, ALTURA,
                PONTOS, "/imagensInimigos/inimigoOscilante.png");
    }

    //Quando o inimigo passa do limite de 50 pixels horizontalmente, ele muda a direção.
    @Override
    public void mover() {
        posicaoX += VELOCIDADE * direcaoHorizontal;

        if(posicaoX >= posicaoXInicial + LIMITE_OSCILACAO || posicaoX <= posicaoXInicial - LIMITE_OSCILACAO) {
            direcaoHorizontal *= -1;
        }

        posicaoY -= velocidade;
    }
}
