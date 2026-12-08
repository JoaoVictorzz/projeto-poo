package jogo.entidades.inimigos;

public class InimigoOscilante extends Inimigo {
    public static final int LARGURA = 90;
    public static final int ALTURA = 80;
    private static final int VELOCIDADE = 10;
    private static final int LIMITE_OSCILACAO = 120;
    private static final int PONTOS = 13;
    private static final String CAMINHO_IMAGEM = "/imagensInimigos/inimigoOscilante.png";

    private int direcaoHorizontal = 1;
    private final double posicaoXInicial;

    public InimigoOscilante(double posicaoX, double posicaoY) {
        super(posicaoX, posicaoY, VELOCIDADE, LARGURA, ALTURA,
                PONTOS, CAMINHO_IMAGEM);
        this.posicaoXInicial = posicaoX;
    }

    //Sobe pela tela indo de um lado para o outro; inverte a direção ao se afastar
    //LIMITE_OSCILACAO pixels da posição em que nasceu.
    @Override
    public void mover() {
        posicaoX += velocidade * direcaoHorizontal;

        if (posicaoX >= posicaoXInicial + LIMITE_OSCILACAO || posicaoX <= posicaoXInicial - LIMITE_OSCILACAO) {
            direcaoHorizontal *= -1;
        }

        posicaoY -= velocidade;
    }
}
