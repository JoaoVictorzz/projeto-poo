package jogo.util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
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
        try {
            if (recurso == null) {
                throw new IOException("Imagem não encontrada: " + caminho);
            }
            return ImageIO.read(recurso);
        } catch (IOException e) {
            throw new UncheckedIOException(e.getMessage(), e);
        }
    }
}
