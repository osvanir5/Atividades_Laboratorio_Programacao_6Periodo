package dao;

/**
 * Classe de compatibilidade.
 * Na Entrega 1 esta classe continha a implementação JDBC.
 * Na Entrega 2 a implementação JDBC foi movida para {@link LivroDAOJdbc}
 * e a implementação JPA está em {@link LivroDAOJPA}.
 * Controllers devem depender de {@link ILivroDAO}.
 *
 * @deprecated Use ILivroDAO + LivroDAOJPA ou LivroDAOJdbc
 */
@Deprecated
public class LivroDAO extends LivroDAOJdbc {
    // Mantida apenas para não quebrar referências antigas de compilação.
}
