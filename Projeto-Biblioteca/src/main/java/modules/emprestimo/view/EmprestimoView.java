package modules.emprestimo.view;

import static util.Telas.posicao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import modules.emprestimo.controller.EmprestimoController;
import modules.emprestimo.controller.EmprestimoController.Filtro;
import modules.emprestimo.model.Emprestimo;
import modules.livro.model.Livro;
import modules.usuario.model.Usuario;
import util.Conversor;
import util.Telas;

/** Tela de emprestimo e devolucao de livros. */
public class EmprestimoView extends JFrame {

    private final EmprestimoController controller;

    private final JComboBox<Livro> cbLivro = new JComboBox<>();
    private final JComboBox<Usuario> cbUsuario = new JComboBox<>();
    private final JTextField txtDataEmprestimo = new JTextField(10);
    private final JTextField txtDataPrevista = new JTextField(10);
    private final JComboBox<Filtro> cbFiltro = new JComboBox<>(Filtro.values());

    private final DefaultTableModel modelo = Telas.modeloSomenteLeitura("ID", "Livro", "Usuário",
            "Empréstimo", "Devolução prevista", "Devolvido em", "Situação");
    private final JTable tabela = Telas.tabela(modelo);

    public EmprestimoView(EmprestimoController controller) {
        this.controller = controller;
        setTitle("Biblioteca - Empréstimos");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        montarTela();
        pack();
        setSize(Math.max(getWidth(), 950), 600);
        setLocationRelativeTo(null);
        Telas.executar(this, () -> {
            recarregarCombos();
            listar();
        });
    }

    private void montarTela() {
        txtDataEmprestimo.setText(Conversor.formatar(controller.hoje()));
        txtDataPrevista.setText(Conversor.formatar(controller.devolucaoPrevistaPadrao()));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Novo empréstimo"));
        formulario.add(new JLabel("Livro (disponíveis):"), posicao(0, 0, 0));
        formulario.add(cbLivro, posicao(1, 0, 1));
        formulario.add(new JLabel("Usuário responsável:"), posicao(2, 0, 0));
        formulario.add(cbUsuario, posicao(3, 0, 1));
        formulario.add(new JLabel("Data do empréstimo:"), posicao(0, 1, 0));
        formulario.add(txtDataEmprestimo, posicao(1, 1, 1));
        formulario.add(new JLabel("Devolução prevista:"), posicao(2, 1, 0));
        formulario.add(txtDataPrevista, posicao(3, 1, 1));

        JButton btnRegistrar = new JButton("Registrar empréstimo");
        JButton btnRecarregar = new JButton("Recarregar livros/usuários");
        btnRegistrar.addActionListener(e -> Telas.executar(this, this::registrarEmprestimo));
        btnRecarregar.addActionListener(e -> Telas.executar(this, this::recarregarCombos));
        JPanel botoesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoesForm.add(btnRecarregar);
        botoesForm.add(btnRegistrar);

        JButton btnDevolver = new JButton("Registrar devolução do selecionado");
        JButton btnAtualizar = new JButton("Atualizar lista");
        btnDevolver.addActionListener(e -> Telas.executar(this, this::registrarDevolucao));
        btnAtualizar.addActionListener(e -> Telas.executar(this, this::listar));
        cbFiltro.addActionListener(e -> Telas.executar(this, this::listar));
        JPanel barraLista = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barraLista.setBorder(BorderFactory.createTitledBorder("Empréstimos realizados"));
        barraLista.add(new JLabel("Mostrar:"));
        barraLista.add(cbFiltro);
        barraLista.add(btnAtualizar);
        barraLista.add(btnDevolver);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(botoesForm, BorderLayout.SOUTH);
        JPanel centro = new JPanel(new BorderLayout());
        centro.add(barraLista, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(topo, BorderLayout.NORTH);
        getContentPane().add(centro, BorderLayout.CENTER);
    }

    private void registrarEmprestimo() {
        Emprestimo emprestimo = controller.registrarEmprestimo(
                (Livro) cbLivro.getSelectedItem(),
                (Usuario) cbUsuario.getSelectedItem(),
                txtDataEmprestimo.getText(),
                txtDataPrevista.getText());
        Telas.informar(this, "Empréstimo nº " + emprestimo.getId() + " registrado.\nDevolver até "
                + Conversor.formatar(emprestimo.getDataPrevistaDevolucao()) + ".");
        recarregarCombos();
        listar();
    }

    private void registrarDevolucao() {
        Long id = Telas.idSelecionado(tabela);
        if (id == null) {
            throw new IllegalArgumentException("Selecione um empréstimo na tabela.");
        }
        String data = JOptionPane.showInputDialog(this, "Data da devolução (dd/mm/aaaa):",
                Conversor.formatar(controller.hoje()));
        if (data == null) {
            return; // cancelado
        }
        Emprestimo emprestimo = controller.registrarDevolucao(id, data);
        long atraso = emprestimo.diasDeAtraso(controller.hoje());
        Telas.informar(this, "Devolução registrada." + (atraso > 0 ? "\nDevolvido com " + atraso
                + " dia(s) de atraso." : ""));
        recarregarCombos();
        listar();
    }

    private void recarregarCombos() {
        cbLivro.removeAllItems();
        for (Livro livro : controller.listarLivrosDisponiveis()) {
            cbLivro.addItem(livro);
        }
        cbUsuario.removeAllItems();
        for (Usuario usuario : controller.listarUsuarios()) {
            cbUsuario.addItem(usuario);
        }
    }

    private void listar() {
        modelo.setRowCount(0);
        for (Emprestimo e : controller.listar((Filtro) cbFiltro.getSelectedItem())) {
            modelo.addRow(new Object[]{e.getId(), e.getLivro().getTitulo(), e.getUsuario().getNome(),
                Conversor.formatar(e.getDataEmprestimo()),
                Conversor.formatar(e.getDataPrevistaDevolucao()),
                Conversor.formatar(e.getDataDevolucao()),
                e.getSituacao()});
        }
    }
}
