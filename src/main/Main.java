package main;

import dao.AnimalDAO;
import file.AnimalCSVReader;
import model.Animal;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * ╔══════════════════════════════════════════════════════════╗
 * ║   🦁  CATÁLOGO DE ANIMAIS — Importador CSV + SQLite 🦁  ║
 * ║       Dados da Lista Vermelha IUCN | Java + JDBC         ║
 * ╚══════════════════════════════════════════════════════════╝
 * 
 * Ponto de entrada de aplicação
 * Exibe o menu interativo e delega as operações para AnimalDAO e AnimalCSVReader
 */

public class Main {
    
    private static final String CAMINHO_CSV_PADRAO = "data/animais.csv";

    private static final AnimalDAO dao = new AnimalDAO();
    private static final AnimalCSVReader reader = new AnimalCSVReader();
    private static final Scanner scan = new Scanner(System.in);

    public static void main(String[] args) {

        exibirBanner();

        //Inicializa o banco antes de qualquer operação
        try {
            dao.criarTabela();
        } catch (SQLException e) {
            System.err.println("[ERRO FATAL] Não foi possível inicializar o banco: " + e.getMessage());
            return;
        }

        boolean rodando = true;
        while (rodando) {
            limparTela();
            exibirMenu();
            String opcao = scan.nextLine().trim();

            switch (opcao) {
                case "1" -> importarCSV();
                case "2" -> listar("nome");
                case "3" -> listar("habitat");
                case "4" -> listar("peso");
                case "5" -> listar("status");
                case "6" -> limparBanco();
                case "0" -> {
                    System.out.println("\n🦁 Encerrando o Catálogo de Animais. Até logo!\n");
                    rodando = false;
                }
                default -> System.out.println("[!] Opção inválida. Tente novamente.");
            }
        }

        scan.close();
    }

    //_______________________________________________________
    // Menu
    //_______________________________________________________

    private static void exibirBanner() {
        System.out.println("""
                \n
                ╔══════════════════════════════════════════════════════════╗
                ║   🦁  CATÁLOGO DE ANIMAIS — Importador CSV + SQLite 🦁  ║
                ║       Dados da Lista Vermelha IUCN | Java + JDBC         ║
                ╚══════════════════════════════════════════════════════════╝
                """);
    }

    private static void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private static void exibirMenu() {
        System.out.println(); // linha em branco antes do menu
        System.out.print("""
                ┌─────────────────────────────────────────────────┐
                │                 MENU PRINCIPAL                  │
                ├─────────────────────────────────────────────────┤
                │  1 → Importar animais do CSV                    │
                │  2 → Listar por Nome (A → Z)                    │
                │  3 → Listar por Habitat                         │
                │  4 → Listar por Peso (maior → menor)            │
                │  5 → Listar por Status de Conservação           │
                │  6 → Limpar banco de dados                      │
                │  0 → Sair                                       │
                └─────────────────────────────────────────────────┘
                Escolha uma opção: \
                """);
    }

    //_______________________________________________________
    // Ações
    //_______________________________________________________

    /** Lê o CSV, exibe prévia, insere no banco e mostra relatório */
    private static void importarCSV() {
        System.out.print("\nCaminho do arquivo CSV [Enter = padrão '" + CAMINHO_CSV_PADRAO + "']: ");
        String caminho = scan.nextLine().trim();
        if (caminho.isEmpty()) caminho = CAMINHO_CSV_PADRAO;

        System.out.println("\n⏳ Lendo arquivo: " + caminho);

        try {
            List<Animal> animais = reader.lerArquivo(caminho);

            if (animais.isEmpty()) {
                System.out.println("[AVISO] Nenhum registro encontrado no arquivo.");
                return;
            }

            // Prévia tabular
            System.out.println("\n Prévia dos registros lidos: ");
            imprimirCabecalho();
            for (Animal a : animais) imprimirLinha(a);
            imprimirSeparador();

            // Inserção em lote
            int inseridos = dao.inserirLote(animais);

            // Estatística por status 
            long critico = animais.stream().filter(a -> "Em Perigo Crítico".equals(a.getStatusConservacao())).count();
            long emPerigo = animais.stream().filter(a -> "Em Perigo".equals(a.getStatusConservacao())).count();
            long vulneravel = animais.stream().filter(a -> "Vulnerável".equals(a.getStatusConservacao())).count();
            long quaseAmea = animais.stream().filter(a -> "Quase Ameaçado".equals(a.getStatusConservacao())).count();
            long poucoPreoc = animais.stream().filter(a -> "Pouco Preocupante".equals(a.getStatusConservacao())).count();

            // Relatório de importação
            System.out.println("\n✅ IMPORTAÇÃO CONCLUÍDA");
            System.out.println("-".repeat(46));
            System.out.printf("  Total de registros importados   : %d%n%n", inseridos);
            System.out.println("  Status de conservação:");
            System.out.printf("    🔴 Em Perigo Crítico   : %d%n", critico);
            System.out.printf("    🟠 Em Perigo           : %d%n", emPerigo);
            System.out.printf("    🟡 Vulnerável          : %d%n", vulneravel);
            System.out.printf("    🟢 Quase Ameaçado      : %d%n", quaseAmea);
            System.out.printf("    🔵 Pouco Preocupante   : %d%n%n", poucoPreoc);

            System.out.println("  Distribuição por nº de atributos preenchidos:");
            int[] dist = new int[7];
            for (Animal a : animais) dist[a.contarAtributosPreenchidos()]++;
            for (int i =1; i <= 6; i++) {
                if (dist[i] > 0) 
                    System.out.printf("    %d atributo(s): %d animal(is)%n", i, dist[i]);
            }
            System.out.println("─".repeat(46));

        } catch (Exception e) {
            System.err.println("[ERRO] Falha na importação: " + e.getMessage());
        }
    }

    /** Lista animais com o critério de ordenação indicado. */
    private static void listar(String criterio) {
        System.out.println();
        try {
            List<Animal> lista = switch (criterio) {
                case "nome" -> dao.listarPorNome();
                case "habitat" -> dao.listarPorHabitat();
                case "peso" -> dao.listarPorPeso();
                case "status" -> dao.listarPorStatus();
                default -> dao.listarPorNome();
            };

            String titulo = switch (criterio) {
                case "nome" -> "📛 ANIMAIS ORDENADOS POR NOME (A → Z)";
                case "habitat" -> "🌍 ANIMAIS POR HABITAT";
                case "peso" -> "⚖️  ANIMAIS POR PESO (maior → menor)";
                case "status" -> "🔴 ANIMAIS POR STATUS DE CONSERVAÇÃO (mais crítico primeiro)";
                default -> "ANIMAIS";
            };

            System.out.println(titulo);
            imprimirCabecalho();

            if (lista.isEmpty()) {
                System.out.println("  (nenhum registro) - importeo CSV primeiro");
            } else {
                for (Animal a : lista) imprimirLinha(a);
                System.out.printf("%n  Total: %d animal(is)%n", lista.size());
            }

            imprimirSeparador();

        } catch (SQLException e) {
            System.err.println("[ERRO] Falha ao listar: " + e.getMessage());
        }
    }

    /** Remove todos os dados após confirmação do usuário. */
    private static void limparBanco() {
        System.out.print("\n⚠️  Isso removerá TODOS os animais do banco. Confirmar? (s/n): ");
        String resp = scan.nextLine().trim().toLowerCase();
        if (resp.equals("s")) {
            try {
                dao.limparTabela();
                System.out.println("✅ Banco limpo com sucesso.");
            } catch (SQLException e) {
                System.err.println("[ERRO] Falha ao limpar banco: " + e.getMessage());
            }
        } else {
            System.out.println("[!] Operação cancelada.");
        }
    }

    //_______________________________________________________
    // Utilitiários de formatação de tabela
    //_______________________________________________________

    private static final int LARGURA = 82;

    private static void imprimirSeparador() {
        System.out.println("─".repeat(LARGURA));
    }

    private static void imprimirCabecalho() {
        imprimirSeparador();
        System.out.printf("%-4s %-26s %-14s %-12s %9s  %s%n","ID", "Nome", "Habitat", "Peso (kg)", "Peso (kg)", "Status");
        System.out.printf("%-4s %-26s %-14s %-12s %9s  %s%n","", "", "", "", "", "Conservação");
        imprimirSeparador();
    }

    private static void imprimirLinha(Animal a) {
        System.out.printf("%-4d %-26s %-14s %-12s %9.2f  %s%n", a.getId(), a.getNome(), a.getHabitat(), a.getEspecie().length() > 12 ? a.getEspecie().substring(0, 11) + "…" : a.getEspecie(), a.getPesoKg(), a.getStatusConservacao());
    }
}