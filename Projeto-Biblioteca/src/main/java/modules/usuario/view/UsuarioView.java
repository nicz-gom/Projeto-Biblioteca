package modules.usuario.view;

import static util.Telas.posicao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import modules.usuario.controller.UsuarioController;
import modules.usuario.model.Usuario;
import util.Telas;

/** Tela de cadastro de usuarios. */
public class UsuarioView extends JFrame {

    private final UsuarioController controller;

    private final JTextField txtId = new JTextField(6);
    private final JTextField txtNome = new JTextField(25);
    private final JTextField txtEmail = new JTextField(25);
    private final JTextField txtTelefone = new JTextField(14);
    private final JTextField txtPesquisa = new JTextField(20);

    private final DefaultTableModel modelo = Telas.modeloSomenteLeitura("ID", "Nome", "E-mail", "Telefone");
    private final JTable tabela = Telas.tabela(modelo);

    public UsuarioView(UsuarioController controller) {
        this.controller = controller;
        setTitle("Biblioteca - Usuários");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        montarTela();
        pack();
        setSize(Math.max(getWidth(), 750), 500);
        setLocationRelativeTo(null);
        Telas.executar(this, this::listarTodos);
    }

    private void montarTela() {
        txtId.setEditable(false);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Dados do usuário"));
        formulario.add(new JLabel("ID:"), posicao(0, 0, 0));
        formulario.add(txtId, posicao(1, 0, 1));
        formulario.add(new JLabel("Nome*:"), posicao(2, 0, 0));
        formulario.add(txtNome, posicao(3, 0, 1));
        formulario.add(new JLabel("E-mail*:"), posicao(0, 1, 0));
        formulario.add(txtEmail, posicao(1, 1, 1));
        formulario.add(new JLabel("Telefone:"), posicao(2, 1, 0));
        formulario.add(txtTelefone, posicao(3, 1, 1));

        JButton btnNovo = new JButton("Novo");
        JButton btnSalvar = new JButton("Salvar");
        JButton btnExcluir = new JButton("Excluir");
        btnNovo.addActionListener(e -> limpar());
        btnSalvar.addActionListener(e -> Telas.executar(this, this::salvar));
        btnExcluir.addActionListener(e -> Telas.executar(this, this::excluir));
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);

        JButton btnPesquisar = new JButton("Pesquisar por nome");
        JButton btnTodos = new JButton("Listar todos");
        btnPesquisar.addActionListener(e -> Telas.executar(this, this::pesquisar));
        txtPesquisa.addActionListener(e -> Telas.executar(this, this::pesquisar));
        btnTodos.addActionListener(e -> Telas.executar(this, this::listarTodos));
        JPanel pesquisa = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pesquisa.add(txtPesquisa);
        pesquisa.add(btnPesquisar);
        pesquisa.add(btnTodos);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarSelecionado();
            }
        });

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);
        JPanel centro = new JPanel(new BorderLayout());
        centro.add(pesquisa, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(topo, BorderLayout.NORTH);
        getContentPane().add(centro, BorderLayout.CENTER);
    }

    private void salvar() {
        String id = txtId.getText().trim();
        Usuario usuario;
        if (id.isEmpty()) {
            usuario = controller.cadastrar(txtNome.getText(), txtEmail.getText(), txtTelefone.getText());
            Telas.informar(this, "Usuário cadastrado com ID " + usuario.getId() + ".");
        } else {
            usuario = controller.atualizar(Long.valueOf(id), txtNome.getText(), txtEmail.getText(),
                    txtTelefone.getText());
            Telas.informar(this, "Usuário atualizado.");
        }
        listarTodos();
        preencher(usuario);
    }

    private void excluir() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            throw new IllegalArgumentException("Selecione um usuário na tabela.");
        }
        if (Telas.confirmar(this, "Excluir o usuário \"" + txtNome.getText() + "\"?")) {
            controller.excluir(Long.valueOf(id));
            limpar();
            listarTodos();
        }
    }

    private void pesquisar() {
        mostrar(controller.pesquisarPorNome(txtPesquisa.getText()));
    }

    private void listarTodos() {
        mostrar(controller.listarTodos());
    }

    private void carregarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        int m = tabela.convertRowIndexToModel(linha);
        txtId.setText(String.valueOf(modelo.getValueAt(m, 0)));
        txtNome.setText(String.valueOf(modelo.getValueAt(m, 1)));
        txtEmail.setText(String.valueOf(modelo.getValueAt(m, 2)));
        Object telefone = modelo.getValueAt(m, 3);
        txtTelefone.setText(telefone == null ? "" : telefone.toString());
    }

    private void mostrar(List<Usuario> usuarios) {
        modelo.setRowCount(0);
        for (Usuario u : usuarios) {
            modelo.addRow(new Object[]{u.getId(), u.getNome(), u.getEmail(), u.getTelefone()});
        }
    }

    private void preencher(Usuario usuario) {
        txtId.setText(String.valueOf(usuario.getId()));
        txtNome.setText(usuario.getNome());
        txtEmail.setText(usuario.getEmail());
        txtTelefone.setText(usuario.getTelefone() == null ? "" : usuario.getTelefone());
    }

    private void limpar() {
        txtId.setText("");
        txtNome.setText("");
        txtEmail.setText("");
        txtTelefone.setText("");
        tabela.clearSelection();
        txtNome.requestFocus();
    }
}
