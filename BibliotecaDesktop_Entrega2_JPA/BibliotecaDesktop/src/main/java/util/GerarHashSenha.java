package util;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

/**
 * Ferramenta auxiliar: gera o hash de uma senha para cadastrar novos
 * usuários diretamente no banco com INSERT (conforme o enunciado).
 *
 * Execute esta classe, digite a senha e copie o valor gerado para o INSERT.
 */
public class GerarHashSenha {

    public static void main(String[] args) {
        String senha;
        if (args.length > 0) {
            senha = args[0];
        } else {
            JPasswordField campo = new JPasswordField();
            int opcao = JOptionPane.showConfirmDialog(null, campo, "Digite a senha",
                    JOptionPane.OK_CANCEL_OPTION);
            if (opcao != JOptionPane.OK_OPTION) {
                return;
            }
            senha = new String(campo.getPassword());
        }
        String hash = PasswordHasher.gerarHash(senha);
        System.out.println(hash);
        System.out.println();
        System.out.println("INSERT INTO usuario (nome, email, senha) VALUES ('Nome', 'email@exemplo.com', '" + hash + "');");
    }
}
