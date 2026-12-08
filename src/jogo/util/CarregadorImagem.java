package jogo.util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

//Centraliza a leitura de imagens do jogo, usada por todas as classes que desenham algo.
public class CarregadorImagem {

    //Classe só de métodos estáticos, não precisa ser instanciada.
    private CarregadorImagem() {
    }

    //Lê a imagem no caminho informado.
    //Devolve null se o arquivo não existir ou se falhar na leitura.
    public static BufferedImage carregar(String caminho) {
        URL recurso = CarregadorImagem.class.getResource(caminho);
        if (recurso == null) {
            System.out.println("Imagem não encontrada: " + caminho);
            return null;
        }
        try {
            return ImageIO.read(recurso);
        } catch (IOException e) {
            System.out.println("Erro na leitura da imagem: " + caminho);
            return null;
        }
    }
}
