import base.Janela;
import jogo.SpaceSurvivor;

public class Main {
    public static void main(String[] args) {
        Janela janela = new Janela(new SpaceSurvivor(), "Space", 1537, 800);
        janela.exibir();
    }
}
 