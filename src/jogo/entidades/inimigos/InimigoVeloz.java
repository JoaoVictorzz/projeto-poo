package jogo.entidades.inimigos;

public class InimigoVeloz extends Inimigo {
    public static final int LARGURA = 70;
    public static final int ALTURA = 60;
    private static final int VELOCIDADE = 20;
    private static final int PONTOS = 7;
    private static final String CAMINHO_IMAGEM = "/imagensInimigos/inimigoVeloz.png";
    //Sentido do movimento horizontal: 1 = direita, -1 = esquerda.
    private final int direcao;

    public InimigoVeloz(double posicaoX, double posicaoY, int direcao) {
        super(posicaoX, posicaoY, VELOCIDADE, LARGURA,
                ALTURA, PONTOS, CAMINHO_IMAGEM);
        this.direcao = direcao;
    }

    //Se move na horizontal.
    @Override
    public void mover() {
        posicaoX += velocidade * direcao;
    }
}
