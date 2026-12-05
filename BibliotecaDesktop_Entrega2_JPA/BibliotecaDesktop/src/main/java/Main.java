import controller.LoginController;
import dao.ILivroDAO;
import dao.LivroDAOJPA;
import dao.UsuarioDAO;
import database.DatabaseConnection;
import jpa.JPAUtil;
import view.Estilo;
import view.LoginView;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Ponto de entrada da aplicação BibliotecaDesktop – Entrega 2 (JPA/Hibernate).
 *
 * Por padrão utiliza a implementação JPA (LivroDAOJPA).
 * Para voltar ao JDBC (comparação), troque a linha de criação do DAO.
 */
public class Main {

    public static void main(String[] args) {
        aplicarVisualNimbus();
        Estilo.traduzirDialogos();
        SwingUtilities.invokeLater(Main::iniciar);
    }

    private static void iniciar() {
        // Teste básico de conectividade JDBC (ainda usado pelo login via UsuarioDAO)
        if (!DatabaseConnection.getInstance().testarConexao()) {
            JOptionPane.showMessageDialog(null,
                    "Não foi possível conectar ao banco biblioteca_db.\n"
                            + "Verifique se o MySQL está ativo, se o script database/biblioteca_db.sql foi executado\n"
                            + "e se usuário/senha estão corretos em factory/ConnectionFactory.java\n"
                            + "e em src/main/resources/META-INF/persistence.xml.",
                    "Erro de conexão", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Garante que o EntityManagerFactory seja criado cedo (valida o persistence.xml)
        try {
            JPAUtil.getEntityManagerFactory();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Falha ao inicializar o JPA/Hibernate:\n" + e.getMessage()
                            + "\nVerifique o arquivo persistence.xml e as dependências no pom.xml.",
                    "Erro JPA", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            System.exit(1);
        }

        // ===== Escolha da implementação de persistência de Livro =====
        // Entrega 2 (padrão): JPA/Hibernate
        ILivroDAO livroDAO = new LivroDAOJPA();

        // Para comparar com a Entrega 1 (JDBC puro), descomente a linha abaixo:
        // ILivroDAO livroDAO = new dao.LivroDAOJdbc();

        new LoginController(new LoginView(), new UsuarioDAO(), livroDAO).iniciar();

        // Fecha o EMF ao encerrar a JVM
        Runtime.getRuntime().addShutdownHook(new Thread(JPAUtil::shutdown));
    }

    private static void aplicarVisualNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception e) {
            // Mantém o visual padrão do Java se o Nimbus não estiver disponível.
        }
    }
}
