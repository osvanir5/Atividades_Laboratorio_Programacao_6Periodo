package dao;

/**
 * Exceção da camada de persistência. Encapsula SQLException para que
 * controllers e telas não dependam de classes do JDBC.
 */
public class DAOException extends RuntimeException {

    public DAOException(String mensagem) {
        super(mensagem);
    }

    public DAOException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
