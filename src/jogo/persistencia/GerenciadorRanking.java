package jogo.persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GerenciadorRanking {
    private static final String CAMINHO_ARQUIVO = "dados/ranking.txt";
    private static final int TAMANHO_MAXIMO = 5;

    /**
     * Lê as pontuações salvas no arquivo.
     * Se o arquivo não existir ou ocorrer uma falha de leitura,
     * retorna uma lista vazia ou com os valores válidos já lidos.
     */
    public List<Integer> carregar() {
        List<Integer> lista = new ArrayList<>();
        Path caminho = Path.of(CAMINHO_ARQUIVO);

        if (!Files.exists(caminho)) {
            return lista;
        }

        try {
            List<String> linhas = Files.readAllLines(caminho);
            for (String linha : linhas) {
                try {
                    lista.add(Integer.parseInt(linha.trim()));
                } catch (NumberFormatException e) {
                    //Linha inválida é ignorada para não perder as demais.
                }
            }
        } catch (IOException e) {
            System.out.println("Não foi possível ler o ranking: " + CAMINHO_ARQUIVO);
        }

        return lista;
    }

    /**
     * Grava uma pontuação por linha. Devolve false se falhar, para o jogo avisar o jogador.
     *
     * @param pontuacoes pontuacoes salvas na lista.
     * @return true se a gravação for bem-sucedida; false caso contrário
     */
    public boolean salvar(List<Integer> pontuacoes) {
        Path caminho = Path.of(CAMINHO_ARQUIVO);
        List<String> linhas = new ArrayList<>();
        for (int pontuacao : pontuacoes) {
            linhas.add(String.valueOf(pontuacao));
        }
        try {
            Files.createDirectories(caminho.getParent());
            Files.write(caminho, linhas);
            return true;
        } catch (IOException e) {
            System.out.println("Não foi possível salvar o ranking: " + CAMINHO_ARQUIVO);
            return false;
        }
    }

    /**
     * Insere a pontuação, ordena da maior para a menor, mantém só as melhores e salva.
     * Devolve false se não conseguiu salvar.
     * @param pontuacao pontuacao que será registrada.
     * @return true se a gravação for bem-sucedida; false caso contrário.
     */
    public boolean registrar(int pontuacao) {
        List<Integer> lista = carregar();
        lista.add(pontuacao);
        lista.sort(Collections.reverseOrder());

        if (lista.size() > TAMANHO_MAXIMO) {
            lista = new ArrayList<>(lista.subList(0, TAMANHO_MAXIMO));
        }

        return salvar(lista);
    }
}