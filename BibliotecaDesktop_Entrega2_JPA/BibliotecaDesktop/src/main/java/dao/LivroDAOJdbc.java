package dao;

import database.DatabaseConnection;
import model.Livro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC do acesso a dados de Livro.
 * Mantida para comparação com a versão JPA (LivroDAOJPA).
 * Todas as consultas usam PreparedStatement.
 */
public class LivroDAOJdbc implements ILivroDAO {

    private static final String COLUNAS =
            "id, titulo, autor, editora, ano_publicacao, isbn, quantidade";

    private static final String SQL_INSERIR =
            "INSERT INTO livro (titulo, autor, editora, ano_publicacao, isbn, quantidade) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_LISTAR =
            "SELECT " + COLUNAS + " FROM livro ORDER BY titulo";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT " + COLUNAS + " FROM livro WHERE id = ?";
    private static final String SQL_PESQUISAR =
            "SELECT " + COLUNAS + " FROM livro WHERE titulo LIKE ? OR autor LIKE ? ORDER BY titulo";
    private static final String SQL_ATUALIZAR =
            "UPDATE livro SET titulo = ?, autor = ?, editora = ?, ano_publicacao = ?, isbn = ?, quantidade = ? WHERE id = ?";
    private static final String SQL_EXCLUIR =
            "DELETE FROM livro WHERE id = ?";
    private static final String SQL_ISBN_EM_USO =
            "SELECT COUNT(*) FROM livro WHERE isbn = ? AND id <> ?";

    private final DatabaseConnection database = DatabaseConnection.getInstance();

    /** Cadastra um livro e preenche o ID gerado pelo banco. */
    public void inserir(Livro livro) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            preencherCampos(stmt, livro);
            stmt.executeUpdate();
            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next()) {
                    livro.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao cadastrar o livro.", e);
        }
    }

    public List<Livro> listarTodos() {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_LISTAR);
             ResultSet rs = stmt.executeQuery()) {

            return mapearLista(rs);
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar os livros.", e);
        }
    }

    public Optional<Livro> buscarPorId(int id) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_POR_ID)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar o livro pelo ID.", e);
        }
    }

    /** Pesquisa por trecho do título OU do autor. */
    public List<Livro> pesquisarPorTituloOuAutor(String termo) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_PESQUISAR)) {

            String filtro = "%" + termo + "%";
            stmt.setString(1, filtro);
            stmt.setString(2, filtro);
            try (ResultSet rs = stmt.executeQuery()) {
                return mapearLista(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao pesquisar livros.", e);
        }
    }

    /** @return true se algum registro foi alterado */
    public boolean atualizar(Livro livro) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_ATUALIZAR)) {

            preencherCampos(stmt, livro);
            stmt.setInt(7, livro.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar o livro.", e);
        }
    }

    /** @return true se o livro foi excluído */
    public boolean excluir(int id) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_EXCLUIR)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir o livro.", e);
        }
    }

    /** Verifica se o ISBN já pertence a outro livro (o ISBN é único). */
    public boolean isbnEmUso(String isbn, int idIgnorado) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_ISBN_EM_USO)) {

            stmt.setString(1, isbn);
            stmt.setInt(2, idIgnorado);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao verificar o ISBN.", e);
        }
    }

    // ----------------------------------------------------- métodos auxiliares

    private void preencherCampos(PreparedStatement stmt, Livro livro) throws SQLException {
        stmt.setString(1, livro.getTitulo());
        stmt.setString(2, livro.getAutor());
        stmt.setString(3, livro.getEditora());
        stmt.setInt(4, livro.getAnoPublicacao());
        stmt.setString(5, livro.getIsbn());
        stmt.setInt(6, livro.getQuantidade());
    }

    private List<Livro> mapearLista(ResultSet rs) throws SQLException {
        List<Livro> livros = new ArrayList<>();
        while (rs.next()) {
            livros.add(mapear(rs));
        }
        return livros;
    }

    private Livro mapear(ResultSet rs) throws SQLException {
        return new Livro(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getString("autor"),
                rs.getString("editora"),
                rs.getInt("ano_publicacao"),
                rs.getString("isbn"),
                rs.getInt("quantidade"));
    }
}
