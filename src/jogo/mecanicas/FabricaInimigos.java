package jogo.mecanicas;

import jogo.entidades.inimigos.*;
import jogo.entidades.Nave;
import java.util.Random;

public class FabricaInimigos {
    private Random random = new Random();

    //Usa o metodo sortearTipoInimigo para definir qual inimigo será criado.
    public Inimigo criarInimigo(int larguraTela, int alturaTela, Nave nave, int faseAtual) {
        int tipo = sortearTipoInimigo();
        if(faseAtual == 1 && tipo == 4) {
            tipo = random.nextInt(3);
        }
        switch (tipo) {
            case 0 -> {
                double posicaoXInimigo = random.nextDouble(0,
                        larguraTela - InimigoComum.LARGURA);

                return new InimigoComum(posicaoXInimigo, -InimigoComum.ALTURA);

            }
            case 1 -> {
                //Se for true, o inimigo nasce no lado esquerdo.
                boolean ladoNaEsquerda = random.nextBoolean();
                double posicaoYinimigo = random.nextDouble(0, alturaTela - InimigoVeloz.ALTURA);

                if(ladoNaEsquerda) {
                    return new InimigoVeloz(-InimigoVeloz.LARGURA, posicaoYinimigo, 1);
                }
                else {
                    return new InimigoVeloz(larguraTela, posicaoYinimigo, -1);

                }
            }
            case 2 -> {
                double posicaoXInimigo = random.nextDouble(0, larguraTela-InimigoKamikaze.LARGURA);
                return new InimigoKamikaze(posicaoXInimigo, -InimigoKamikaze.ALTURA, nave);
            }
            case 3 -> {
                double posicaoXInimigo = random.nextDouble(0, larguraTela- InimigoTanque.LARGURA);
                return new InimigoTanque(posicaoXInimigo, -InimigoTanque.ALTURA, nave);
            }
            case 4 -> {
                double posicaoXInimigo = random.nextDouble(0, larguraTela- InimigoOscilante.LARGURA);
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

        if(indice < 4) {
            return 0;
        }
        else if(indice < 6) {
            return 1;
        }
        else if(indice < 7) {
            return 2;
        }
        else if(indice <= 8){
            return 4;
        }
        else {
            return 3;
        }
    }
}
