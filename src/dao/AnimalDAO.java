package dao;

import model.Animal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para a entidade Animal
 * 
 * Funcionalidades:
 *  - Criar a tabela 'animais' no SQLite (se não existir)
 *  - Inserir animais individualmente ou em lote (batch + transação)
 *  - Listar aniamis com 4 tipos de ordenação
 *  - Limpar a tabela e contar registros
 * 
 * Todas as operações utilizam try-with-resources para garantir o fechamento correto de Connection, Statement e ResultSet.
 */

public class AnimalDAO {

    private static final String URL_BANCO = "jdbc:sqlite:" + System.getProperty("user.dir") + "\\animais.db";

    // Construtor — registra o driver SQLite ao criar o DAO
    public AnimalDAO() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("[ERRO] Driver SQLite não encontrado: " + e.getMessage());
        }
    }

    // ________________________________________________
    // DDL
    // ________________________________________________

    /**
     * Cria a tabela 'animais' caso ainda não exista no banco
     */
    public void criarTabela() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS animais (
                    id INTEGER PRIMARY KEY,
                    nome VARCHAR(100) NOT NULL,
                    especie VARCHAR(150),
                    habitat VARCHAR(100),
                    peso_kg REAL,
                    status_conservacao VARCHAR(100)
                )
                """;

        try (Connection con = DriverManager.getConnection(URL_BANCO);
             Statement  st  = con.createStatement()) {
            st.execute(sql);
            System.out.println("[DB] Tabela 'animais' verificada/criada com sucesso.");
        }
    }

    // ________________________________________________
    // INSERT
    // ________________________________________________

    /**
     * Insere um único animal. INSERT OR REPLACE evita duplicatas por id
     */

    public void inserir(Animal a) throws SQLException {
        String sql = """
                INSERT OR REPLACE INTO animais 
                    (id, nome, especie, habitat, peso_kg, status_conservacao)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DriverManager.getConnection(URL_BANCO);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt (1, a.getId());
            ps.setString(2, a.getNome());
            ps.setString(3, a.getEspecie());
            ps.setString(4, a.getHabitat());
            ps.setDouble(5, a.getPesoKg());
            ps.setString(6, a.getStatusConservacao());
            ps.executeUpdate();
        }
    }

    /**
     * Insere uma lista de animais em lote dentro de uma transação
     * Mais eficiente que inserções individuais para grandes volumes
     * Em caso de erro, faz rollback de toda a transação
     * 
     * @return número de registros inseridos com sucesso
    */
    public int inserirLote(List<Animal> animais) throws SQLException {
        String sql = """
                INSERT OR REPLACE INTO animais 
                    (id, nome, especie, habitat, peso_kg, status_conservacao)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        int inseridos = 0;

        try (Connection con = DriverManager.getConnection(URL_BANCO)) {
            con.setAutoCommit(false); // inicia transação

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                for (Animal a : animais) {
                    ps.setInt (1, a.getId());
                    ps.setString(2, a.getNome());
                    ps.setString(3, a.getEspecie());
                    ps.setString(4, a.getHabitat());
                    ps.setDouble(5, a.getPesoKg());
                    ps.setString(6, a.getStatusConservacao());
                    ps.addBatch();
                    inseridos++;
                }

                ps.executeBatch();
                con.commit(); // confirma transação

            } catch (SQLException e) {
                con.rollback(); // desfaz tudo em caso de erro
                throw e;
            }
        }

        return inseridos;
    }

    // ________________________________________________
    // SELECT / Listagens
    // ________________________________________________

    /** Ordenação 1 — por NOME (A → Z) */
    public List<Animal> listarPorNome() throws SQLException {
        return listar("ORDER BY nome ASC");
    }

    /** Ordenação 2 — por HABITAT (alfabético) */
    public List<Animal> listarPorHabitat() throws SQLException {
        return listar("ORDER BY habitat ASC, nome ASC");
    }

    /** Ordenação 3 — por PESO (do mais pesado ao mais leve) */
    public List<Animal> listarPorPeso() throws SQLException {
        return listar("ORDER BY peso_kg DESC");
    }

    /** 
     * Ordenação 4 - por STATUS DE CONSERVAÇÃO
     * Ordem de gravidade: Em Perigo Crítico → Em Perigo  → Vulnerável → Quase Ameaçado → Pouco Preocupante → Desconhecido
     */
    public List<Animal> listarPorStatus() throws SQLException {
        return listar("""
                ORDER BY
                    CASE status_conservacao
                        WHEN 'Em Perigo Crítico' THEN 1
                        WHEN 'Em Perigo' THEN 2
                        WHEN 'Vulnerável' THEN 3
                        WHEN 'Quase Ameaçado' THEN 4
                        WHEN 'Pouco Preocupante' THEN 5
                        ELSE 6
                    END,
                    nome ASC
                """);
    }

    /** Método genérico de listagem — recebe a cláusula ORDER BY como parâmetro. */
    private List<Animal> listar(String orderByClause) throws SQLException {
        String sql = "SELECT id, nome, especie, habitat, peso_kg, status_conservacao " + "FROM animais " + orderByClause;

        List<Animal> lista = new ArrayList<>();

        try (Connection con = DriverManager.getConnection(URL_BANCO);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new Animal(
                        rs.getInt ("id"),
                        rs.getString("nome"),
                        rs.getString("especie"),
                        rs.getString("habitat"),
                        rs.getDouble("peso_kg"),
                        rs.getString("status_conservacao")
                ));
            }

        }

        return lista;
    }

    // ________________________________________________
    // Utilitários 
    // ________________________________________________

    /** Remove todos os registros da tabela após confirmação no Main. */
    public void limparTabela() throws SQLException {
        try (Connection con = DriverManager.getConnection(URL_BANCO);
             Statement st = con.createStatement()) {
            int removidos = st.executeUpdate("DELETE FROM animais");
            System.out.printf("[DB] %d registro(s) removido(s).%n", removidos);
        }
    }

    /** Retorna o total de animais cadastrados no banco. */
    public int contarRegistros() throws SQLException {
        try (Connection con = DriverManager.getConnection(URL_BANCO);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM animais")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}