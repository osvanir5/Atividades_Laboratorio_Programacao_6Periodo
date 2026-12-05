package database;

import factory.ConnectionFactory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Padrão SINGLETON.
 *
 * Gerenciador único da infraestrutura de conexão. Existe apenas UMA instância
 * desta classe em toda a aplicação, obtida por getInstance(). Ela não mantém
 * uma conexão física aberta o tempo todo: delega à ConnectionFactory a criação
 * de uma conexão sempre que um DAO precisar (a conexão é fechada pelo DAO com
 * try-with-resources).
 */
public final class DatabaseConnection {

    // 'volatile' garante visibilidade correta da instância entre threads.
    private static volatile DatabaseConnection instancia;

    private int conexoesAbertas;

    /** Construtor privado: impede "new DatabaseConnection()" fora da classe. */
    private DatabaseConnection() {
        System.out.println("[DatabaseConnection] Gerenciador de conexão criado (instância única).");
    }

    /**
     * Ponto de acesso global à instância única (double-checked locking).
     */
    public static DatabaseConnection getInstance() {
        if (instancia == null) {
            synchronized (DatabaseConnection.class) {
                if (instancia == null) {
                    instancia = new DatabaseConnection();
                }
            }
        }
        return instancia;
    }

    /**
     * Obtém uma conexão pronta para uso, criada pela ConnectionFactory.
     */
    public Connection getConnection() throws SQLException {
        Connection conexao = ConnectionFactory.criarConexao();
        conexoesAbertas++;
        return conexao;
    }

    /**
     * Testa se o banco está acessível (usado na inicialização do sistema).
     */
    public boolean testarConexao() {
        try (Connection conexao = getConnection()) {
            return conexao.isValid(2);
        } catch (SQLException e) {
            System.err.println("[DatabaseConnection] Falha ao conectar: " + e.getMessage());
            return false;
        }
    }

    /** Quantidade de conexões já fornecidas (apenas informativo). */
    public int getConexoesAbertas() {
        return conexoesAbertas;
    }
}
