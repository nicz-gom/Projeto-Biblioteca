package projeto.biblioteca;

import factory.DAOFactory;
import factory.JPAUtil;
import factory.TipoPersistencia;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import modules.main.controller.MainController;
import modules.main.view.MainView;

/**
 * Ponto de entrada da aplicacao.
 *
 * <p>Por padrao os livros sao persistidos com JPA/Hibernate. Para usar a
 * implementacao JDBC da primeira entrega, execute com
 * {@code -Dbiblioteca.persistencia=JDBC}.</p>
 */
public class ProjetoBiblioteca {

    public static void main(String[] args) {
        usarLookAndFeelNimbus();
        // Fecha o EntityManagerFactory (e as conexoes) ao encerrar a aplicacao.
        Runtime.getRuntime().addShutdownHook(new Thread(JPAUtil::fechar));

        SwingUtilities.invokeLater(() -> {
            TipoPersistencia tipo = DAOFactory.tipoConfigurado();
            try {
                MainController controller = new MainController(tipo);
                new MainView(controller).setVisible(true);
            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(null,
                        "Não foi possível iniciar a aplicação.\n" + e.getMessage()
                        + "\n\nVerifique se o MySQL está em execução e se usuário/senha"
                        + "\nestão corretos em src/main/resources/META-INF/persistence.xml"
                        + "\n(ou use -Ddb.user=... -Ddb.password=...).",
                        "Erro ao conectar ao banco", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }

    private static void usarLookAndFeelNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            // mantem o look and feel padrao
        }
    }
}
