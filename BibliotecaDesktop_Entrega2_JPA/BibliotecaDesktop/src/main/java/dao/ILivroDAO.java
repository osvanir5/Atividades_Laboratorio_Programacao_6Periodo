package dao;

import model.Livro;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acesso a dados de Livro.
 * Permite trocar a implementação (JDBC ou JPA) sem alterar controllers ou views.
 */
public interface ILivroDAO {

    void inserir(Livro livro);

    List<Livro> listarTodos();

    Optional<Livro> buscarPorId(int id);

    List<Livro> pesquisarPorTituloOuAutor(String termo);

    boolean atualizar(Livro livro);

    boolean excluir(int id);

    boolean isbnEmUso(String isbn, int idIgnorado);
}
