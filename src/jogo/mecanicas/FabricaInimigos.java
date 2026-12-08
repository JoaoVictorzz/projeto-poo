package jogo.mecanicas;

import jogo.entidades.inimigos.InimigoComum;
import jogo.entidades.inimigos.InimigoVeloz;
import jogo.entidades.inimigos.InimigoTanque;
import jogo.entidades.inimigos.InimigoKamikaze;
import jogo.entidades.inimigos.InimigoOscilante;
import jogo.entidades.inimigos.Inimigo;
import jogo.entidades.Nave;

import java.util.Random;

public class FabricaInimigos {
    private final Random random = new Random();
    private static final int INIMIGO_COMUM = 0;
    private static final int INIMIGO_VELOZ = 1;
    private static final int INIMIGO_KAMIKAZE = 2;
    private static final int INIMIGO_TANQUE = 3;
    private static final int INIMIGO_OSCILANTE = 4;

    /**
     * cria um inimigo. Na primeira fase, o inimigo oscilante não pode ser gerado.
     *
     * @param larguraTela largura da tela.
     * @param alturaTela  altura da tela.
     * @param nave        nave usada onde o método é usado, alguns inimigos percorrem a nave e precisam de sua posição.
     * @param faseAtual   fase atual.
     * @return o inimigo criado.
     */
    public Inimigo criarInimigo(int larguraTela, int alturaTela, Nave nave, int faseAtual) {
        int tipo = sortearTipoInimigo();
        if (faseAtual == 1 && tipo == INIMIGO_OSCILANTE) {
            tipo = random.nextInt(3);
        }
        switch (tipo) {
            case INIMIGO_COMUM -> {
                double posicaoXInimigo = sortearPosicaoX(larguraTela, InimigoComum.LARGURA);

                return new InimigoComum(posicaoXInimigo, -InimigoComum.ALTURA);

            }
            case INIMIGO_VELOZ -> {
                //Se for true, o inimigo nasce no lado esquerdo.
                boolean ladoNaEsquerda = random.nextBoolean();
                double posicaoYinimigo = random.nextDouble(0, alturaTela - InimigoVeloz.ALTURA);

                if (ladoNaEsquerda) {
                    return new InimigoVeloz(-InimigoVeloz.LARGURA, posicaoYinimigo, 1);
                } else {
                    return new InimigoVeloz(larguraTela, posicaoYinimigo, -1);

                }
            }
            case INIMIGO_KAMIKAZE -> {
                double posicaoXInimigo = sortearPosicaoX(larguraTela, InimigoKamikaze.LARGURA);
                return new InimigoKamikaze(posicaoXInimigo, -InimigoKamikaze.ALTURA, nave);
            }
            case INIMIGO_TANQUE -> {
                double posicaoXInimigo = sortearPosicaoX(larguraTela, InimigoTanque.LARGURA);
                return new InimigoTanque(posicaoXInimigo, -InimigoTanque.ALTURA, nave);
            }
            case INIMIGO_OSCILANTE -> {
                double posicaoXInimigo = sortearPosicaoX(larguraTela, InimigoOscilante.LARGURA);
                return new InimigoOscilante(posicaoXInimigo, alturaTela - InimigoOscilante.ALTURA);
            }
            default -> {
                throw new IllegalStateException("Inimigo inválido");
            }
        }
    }

    //Devolve o tipo do inimigo.
    private int sortearTipoInimigo() {
        int indice = random.nextInt(10);

        if (indice < 4) {
            return INIMIGO_COMUM;
        } else if (indice < 6) {
            return INIMIGO_VELOZ;
        } else if (indice < 7) {
            return INIMIGO_KAMIKAZE;
        } else if (indice <= 8) {
            return INIMIGO_OSCILANTE;
        } else {
            return INIMIGO_TANQUE;
        }
    }

    private double sortearPosicaoX(int larguraTela, int larguraInimigo) {
        return random.nextDouble(0, larguraTela - larguraInimigo);
    }
}
