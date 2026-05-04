package file;

import model.Animal;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável por ler o arquiuvo CSV e localizar cada linha para um objeto Animal
 * 
 * Verifica quantas colunas a linha possui e chama o construtor adequado, do mais simples (só id) ao completo (6 campos)
 * 
 * Tratamento de erros:
 * - Ignora o cabeçalho (linha 1)
 * - Ignora linhas em branco
 * - Captura erros de conversão numérica por campo
 * - Reporta linhas inválidas com número e conteúdo, sem parar a importação
 */

public class AnimalCSVReader {

    private static final String SEPARADOR = ",";

    /**
     * Lê o arquivo CSV e retorna a lista de animais mapeados com sucesso.
     *
     * @param caminhoArquivo caminho completo do arquivo .csv (UTF-8)
     * @return lista de Animal parseados
     * @throws IOException se o arquivo não puder ser aberto ou lido
     */

    public List<Animal> lerArquivo(String caminhoArquivo) throws IOException {
        
        List<Animal> animais = new ArrayList<>();

        // try-with-resources garante fechamento automático do BufferedReader
        try (BufferedReader br = new BufferedReader(new FileReader(caminhoArquivo, StandardCharsets.UTF_8))) {

            String linha;
            int numeroLinha = 0;

            while ((linha = br.readLine()) != null) {
                numeroLinha++;

                if (numeroLinha == 1) continue; // pula cabeçalho
                if (linha.isBlank()) continue; // pula linhas vazias

                try {
                    Animal a = mapearLinha(linha, numeroLinha);
                    if (a != null) animais.add(a);
                } catch (Exception e) {
                    System.err.printf("[AVISO] Linha %d ignorada — %s%n  Conteúdo: %s%n",
                            numeroLinha, e.getMessage(), linha);
                }
            }
        }

        return animais;
    }

    /**
     * Mapeia uma linha CSV para o construtor adequado de Animal.
     * Usa o número de colunas preenchidas para decidir qual construtor chamar.
     */

    private Animal mapearLinha(String linha, int numeroLinha) {

        // -1 no split preserva campos vazios no final da linha
        String[] campos = linha.split(SEPARADOR, -1);

        if (campos.length < 1 || campos[0].isBlank()) {
            throw new IllegalArgumentException("Campos 'id' ausente ou vazio");
        }

        int id = parseInt(campos[0].trim(), "id", numeroLinha);

        // Construtor 1 - só id
        if (campos.length == 1 || valorVazio(campos, 1))
            return new Animal(id);

        String nome = campos[1].trim();

        // Construtor 2 - id + nome
        if (campos.length == 2 || valorVazio(campos, 2))
            return new Animal(id, nome);

        String especie = campos[2].trim();

        // Construtor 3 - id + nome + especie
        if (campos.length == 3 || valorVazio(campos, 3))
            return new Animal(id, nome, especie);

        String habitat = campos[3].trim();

        // Construtor 4 - id + nome + especie + habitat
        if (campos.length == 4 || valorVazio(campos, 4))
            return new Animal(id, nome, especie, habitat);

        double peso = parseDouble(campos[4].trim(), "peso_kg", numeroLinha);

        // Construtor 5 - id + nome + espécie + habitat + peso
        if (campos.length == 5 || valorVazio(campos, 5))
            return new Animal(id, nome, especie, habitat, peso);

        String status = campos[5].trim();

        // Construtor 6 - completo
        return new Animal(id, nome, especie, habitat, peso, status);

    }

    // _______________________________________
    // Conversão e Validação
    // _______________________________________

    private boolean valorVazio(String[] campos, int indice) {
    return indice >= campos.length || campos[indice].isBlank();
    }

    private int parseInt(String valor, String campo, int linha) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                String.format("Valor inválido para '%s': '%s'", campo, valor));
        }
    }

    private double parseDouble(String valor, String campo, int linha) {
        try {
            return Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                String.format("Valor inválido para '%s': '%s'", campo, valor));
        }
        
    }

}