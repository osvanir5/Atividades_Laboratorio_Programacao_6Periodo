package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;

/**
 * View: tela de autenticação (e-mail e senha).
 * Apenas exibe componentes; as ações são tratadas pelo LoginController.
 */
public class LoginView extends JFrame {

    private final JTextField txtEmail = new JTextField(22);
    private final JPasswordField txtSenha = new JPasswordField(22);
    private final JButton btnEntrar = Estilo.criarBotao("Entrar");

    public LoginView() {
        super("Biblioteca Conhecimento para Todos - Login");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        montarLayout();
        pack();
        setLocationRelativeTo(null);
    }

    private void montarLayout() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(Estilo.criarCabecalho("Conhecimento para Todos",
                "Acesso restrito a funcionários e voluntários"), BorderLayout.NORTH);
        raiz.add(criarFormulario(), BorderLayout.CENTER);
        setContentPane(raiz);
        getRootPane().setDefaultButton(btnEntrar); // ENTER aciona "Entrar"
    }

    private JPanel criarFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Estilo.COR_FUNDO);
        form.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 6, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        form.add(Estilo.criarRotulo("E-mail:"), c);
        c.gridx = 1;
        form.add(txtEmail, c);

        c.gridx = 0; c.gridy = 1;
        form.add(Estilo.criarRotulo("Senha:"), c);
        c.gridx = 1;
        form.add(txtSenha, c);

        c.gridx = 1; c.gridy = 2;
        c.insets = new Insets(14, 4, 4, 4);
        form.add(btnEntrar, c);

        JLabel dica = new JLabel("Senhas armazenadas com hash PBKDF2 (SHA-256).");
        dica.setFont(Estilo.FONTE_SUBTITULO.deriveFont(11f));
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        c.insets = new Insets(10, 4, 0, 4);
        form.add(dica, c);
        return form;
    }

    // ------------------------------------------------ acesso para o controller

    public String getEmail() {
        return txtEmail.getText().trim();
    }

    public char[] getSenha() {
        return txtSenha.getPassword();
    }

    public void setEmail(String email) {
        txtEmail.setText(email);
    }

    public void setSenha(String senha) {
        txtSenha.setText(senha);
    }

    public void limparSenha() {
        txtSenha.setText("");
        txtSenha.requestFocusInWindow();
    }

    public void adicionarAcaoEntrar(ActionListener acao) {
        btnEntrar.addActionListener(acao);
    }

    public void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Acesso negado", JOptionPane.ERROR_MESSAGE);
    }
}
