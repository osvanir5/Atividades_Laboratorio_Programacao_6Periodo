package dao;

import database.DatabaseConnection;
import model.Usuario;
import util.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Padrão DAO: concentra todo o SQL referente à tabela "usuario".
 */
public class UsuarioDAO {

    private static final String SQL_BUSCAR_POR_EMAIL =
            "SELECT id, nome, email, senha FROM usuario WHERE email = ?";

    private final DatabaseConnection database = DatabaseConnection.getInstance();

    /**
     * Autentica um usuário: busca pelo e-mail e confere a senha com o hash salvo.
     *
     * @return o usuário autenticado, ou Optional.empty() se as credenciais forem inválidas
     */
    public Optional<Usuario> autenticar(String email, String senha) {
        Optional<Usuario> usuario = buscarPorEmail(email);
        if (usuario.isPresent() && PasswordHasher.verificar(senha, usuario.get().getSenhaHash())) {
            return usuario;
        }
        return Optional.empty();
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        try (Connection conexao = database.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_POR_EMAIL)) {

            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Usuario(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("email"),
                            rs.getString("senha")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar usuário no banco de dados.", e);
        }
    }
}
