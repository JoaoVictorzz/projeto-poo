package jogo.mecanicas;

public class GerenciadorFase {

    private static final int FASE_1 = 1;
    private static final int FASE_2 = 2;
    private static final int PONTUACAO_FASE_2 = 1300;
    private static final int PONTUACAO_VITORIA = 1800;

    private int faseAtual = FASE_1;

    public int getFaseAtual() {
        return faseAtual;
    }

    /**
     * @param pontuacao pontuação atual do jogador
     * @return true se o jogador está na fase 2 e atingiu a pontuação de vitória
     */
    public boolean venceu(int pontuacao) {
        return faseAtual == FASE_2 && pontuacao >= PONTUACAO_VITORIA;
    }

    /**
     * @param pontuacao pontuação atual do jogador
     * @return true se o jogador está na fase 1 e atingiu a pontuação para a fase 2
     */
    public boolean terminouFase1(int pontuacao) {
        return faseAtual == FASE_1 && pontuacao >= PONTUACAO_FASE_2;
    }

    public void avancarParaFase2() {
        faseAtual = FASE_2;
    }

    public void reiniciar() {
        faseAtual = FASE_1;
    }
}