package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

/**
 * View: menu principal exibido após o login.
 */
public class MenuPrincipalView extends JFrame {

    private final JLabel lblBoasVindas = new JLabel(" ", SwingConstants.CENTER);
    private final JButton btnLivros = Estilo.criarBotao("Gerenciar Livros");
    private final JButton btnSair = Estilo.criarBotao("Sair (Logout)", Estilo.COR_PERIGO);

    public MenuPrincipalView() {
        super("Biblioteca Conhecimento para Todos - Menu Principal");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        montarLayout();
        setSize(480, 340);
        setLocationRelativeTo(null);
    }

    private void montarLayout() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(Estilo.criarCabecalho("Menu Principal",
                "Sistema de Gerenciamento do Acervo"), BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridLayout(3, 1, 0, 14));
        centro.setBackground(Estilo.COR_FUNDO);
        centro.setBorder(BorderFactory.createEmptyBorder(24, 60, 30, 60));
        lblBoasVindas.setFont(Estilo.FONTE_NEGRITO.deriveFont(15f));
        centro.add(lblBoasVindas);
        centro.add(btnLivros);
        centro.add(btnSair);

        raiz.add(centro, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    public void setUsuarioLogado(String nome) {
        lblBoasVindas.setText("Bem-vindo(a), " + nome + "!");
    }

    public void adicionarAcaoLivros(ActionListener acao) {
        btnLivros.addActionListener(acao);
    }

    public void adicionarAcaoSair(ActionListener acao) {
        btnSair.addActionListener(acao);
    }
}
