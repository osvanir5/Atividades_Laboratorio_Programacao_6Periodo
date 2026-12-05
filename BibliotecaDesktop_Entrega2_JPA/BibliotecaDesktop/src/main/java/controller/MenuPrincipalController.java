package controller;

import dao.ILivroDAO;
import dao.UsuarioDAO;
import model.Usuario;
import view.LivroView;
import view.LoginView;
import view.MenuPrincipalView;

/**
 * Controller do menu principal: abre o módulo de livros ou faz logout.
 */
public class MenuPrincipalController {

    private final MenuPrincipalView view;
    private final UsuarioDAO usuarioDAO;
    private final ILivroDAO livroDAO;
    private final Usuario usuarioLogado;

    public MenuPrincipalController(MenuPrincipalView view, Usuario usuarioLogado,
                                   UsuarioDAO usuarioDAO, ILivroDAO livroDAO) {
        this.view = view;
        this.usuarioLogado = usuarioLogado;
        this.usuarioDAO = usuarioDAO;
        this.livroDAO = livroDAO;
        this.view.setUsuarioLogado(usuarioLogado.getNome());
        this.view.adicionarAcaoLivros(e -> abrirGerenciamentoDeLivros());
        this.view.adicionarAcaoSair(e -> sair());
    }

    public void iniciar() {
        view.setVisible(true);
    }

    private void abrirGerenciamentoDeLivros() {
        new LivroController(new LivroView(), livroDAO).iniciar();
    }

    private void sair() {
        view.dispose();
        new LoginController(new LoginView(), usuarioDAO, livroDAO).iniciar();
    }
}
