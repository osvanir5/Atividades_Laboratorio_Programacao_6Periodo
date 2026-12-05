package controller;

import dao.DAOException;
import dao.ILivroDAO;
import dao.UsuarioDAO;
import model.Usuario;
import view.LoginView;
import view.MenuPrincipalView;

import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Controller do login: recebe a ação "Entrar", valida os campos,
 * aciona o UsuarioDAO e decide qual tela exibir.
 */
public class LoginController {

    private static final Pattern FORMATO_EMAIL =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final LoginView view;
    private final UsuarioDAO usuarioDAO;
    private final ILivroDAO livroDAO;

    public LoginController(LoginView view, UsuarioDAO usuarioDAO, ILivroDAO livroDAO) {
        this.view = view;
        this.usuarioDAO = usuarioDAO;
        this.livroDAO = livroDAO;
        this.view.adicionarAcaoEntrar(e -> entrar());
    }

    public void iniciar() {
        view.setVisible(true);
    }

    private void entrar() {
        String email = view.getEmail();
        char[] senhaDigitada = view.getSenha();
        String senha = new String(senhaDigitada);
        Arrays.fill(senhaDigitada, '\0'); // não deixa a senha em memória à toa

        try {
            validarCampos(email, senha);
            Optional<Usuario> usuario = usuarioDAO.autenticar(email, senha);
            if (usuario.isPresent()) {
                abrirMenuPrincipal(usuario.get());
            } else {
                view.mostrarErro("E-mail ou senha inválidos.");
                view.limparSenha();
            }
        } catch (ValidacaoException e) {
            view.mostrarErro(e.getMessage());
        } catch (DAOException e) {
            view.mostrarErro(e.getMessage() + "\nVerifique se o MySQL está em execução.");
        }
    }

    private void validarCampos(String email, String senha) throws ValidacaoException {
        if (email.isEmpty() || senha.isEmpty()) {
            throw new ValidacaoException("Informe o e-mail e a senha.");
        }
        if (!FORMATO_EMAIL.matcher(email).matches()) {
            throw new ValidacaoException("Informe um e-mail em formato válido.");
        }
    }

    private void abrirMenuPrincipal(Usuario usuario) {
        view.dispose();
        MenuPrincipalController menu =
                new MenuPrincipalController(new MenuPrincipalView(), usuario, usuarioDAO, livroDAO);
        menu.iniciar();
    }
}
