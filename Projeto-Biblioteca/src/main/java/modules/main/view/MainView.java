package modules.main.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import modules.main.controller.MainController;
import util.Telas;

/** Menu principal da aplicacao. */
public class MainView extends JFrame {

    public MainView(MainController controller) {
        setTitle("Biblioteca");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JLabel titulo = new JLabel("Sistema de Biblioteca", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));

        JButton btnLivros = new JButton("Livros");
        JButton btnUsuarios = new JButton("Usuários");
        JButton btnEmprestimos = new JButton("Empréstimos e devoluções");
        btnLivros.addActionListener(e -> Telas.executar(this, controller::abrirLivros));
        btnUsuarios.addActionListener(e -> Telas.executar(this, controller::abrirUsuarios));
        btnEmprestimos.addActionListener(e -> Telas.executar(this, controller::abrirEmprestimos));

        JPanel botoes = new JPanel(new GridLayout(3, 1, 8, 8));
        botoes.add(btnLivros);
        botoes.add(btnUsuarios);
        botoes.add(btnEmprestimos);

        JLabel rodape = new JLabel("Persistência de livros: " + controller.descricaoPersistencia(),
                SwingConstants.CENTER);

        JPanel conteudo = new JPanel(new BorderLayout(10, 15));
        conteudo.setBorder(BorderFactory.createEmptyBorder(20, 30, 15, 30));
        conteudo.add(titulo, BorderLayout.NORTH);
        conteudo.add(botoes, BorderLayout.CENTER);
        conteudo.add(rodape, BorderLayout.SOUTH);
        setContentPane(conteudo);

        setSize(380, 300);
        setLocationRelativeTo(null);
    }
}
