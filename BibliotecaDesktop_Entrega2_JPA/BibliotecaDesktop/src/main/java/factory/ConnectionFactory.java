package factory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Padrão FACTORY.
 *
 * Centraliza a criação e a configuração das conexões JDBC com o MySQL.
 * Nenhuma outra classe do projeto conhece URL, usuário ou senha do banco:
 * se algo mudar, basta alterar esta classe.
 */
public final class ConnectionFactory {

    // Ajuste estes valores conforme a instalação do MySQL na sua máquina.
    private static final String HOST = "localhost";
    private static final int PORTA = 3306;
    private static final String BANCO = "biblioteca_db";
    private static final String USUARIO = "root";
    private static final String SENHA = "root";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORTA + "/" + BANCO
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo"
            + "&characterEncoding=UTF-8";

    private ConnectionFactory() {
        // Classe utilitária: não deve ser instanciada.
    }

    /**
     * Fabrica uma nova conexão com o banco biblioteca_db.
     */
    public static Connection criarConexao() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
