package modules.livro.view;

import static util.Telas.posicao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import modules.livro.controller.LivroController;
import modules.livro.controller.LivroController.Criterio;
import modules.livro.model.Livro;
import util.Telas;

/**
 * Tela de cadastro de livros. Conversa apenas com o {@link LivroController};
 * nao conhece JDBC, JPA nem EntityManager.
 */
public class LivroView extends JFrame {

    private final LivroController controller;

    private final JTextField txtId = new JTextField(6);
    private final JTextField txtTitulo = new JTextField(28);
    private final JTextField txtAutor = new JTextField(20);
    private final JTextField txtIsbn = new JTextField(14);
    private final JTextField txtEditora = new JTextField(20);
    private final JTextField txtAno = new JTextField(6);
    private final JTextField txtQuantidade = new JTextField(6);
    private final JTextField txtDisponivel = new JTextField(6);

    private final JComboBox<Criterio> cbCriterio = new JComboBox<>(Criterio.values());
    private final JTextField txtPesquisa = new JTextField(20);

    private final DefaultTableModel modelo = Telas.modeloSomenteLeitura(
            "ID", "Título", "Autor", "ISBN", "Editora", "Ano", "Total", "Disponível");
    private final JTable tabela = Telas.tabela(modelo);

    public LivroView(LivroController controller) {
        this.controller = controller;
        setTitle("Biblioteca - Livros");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        montarTela();
        pack();
        setSize(Math.max(getWidth(), 900), 600);
        setLocationRelativeTo(null);
        Telas.executar(this, this::listarTodos);
    }

    private void montarTela() {
        txtId.setEditable(false);
        txtDisponivel.setEditable(false);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Dados do livro"));
        adicionar(formulario, "ID:", txtId, 0, 0);
        adicionar(formulario, "Título*:", txtTitulo, 2, 0);
        adicionar(formulario, "Autor*:", txtAutor, 0, 1);
        adicionar(formulario, "Editora:", txtEditora, 2, 1);
        adicionar(formulario, "ISBN:", txtIsbn, 0, 2);
        adicionar(formulario, "Ano:", txtAno, 2, 2);
        adicionar(formulario, "Quantidade*:", txtQuantidade, 0, 3);
        adicionar(formulario, "Disponível:", txtDisponivel, 2, 3);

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

        JButton btnPesquisar = new JButton("Pesquisar");
        JButton btnTodos = new JButton("Listar todos");
        btnPesquisar.addActionListener(e -> Telas.executar(this, this::pesquisar));
        btnTodos.addActionListener(e -> Telas.executar(this, this::listarTodos));
        txtPesquisa.addActionListener(e -> Telas.executar(this, this::pesquisar));
        JPanel pesquisa = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pesquisa.setBorder(BorderFactory.createTitledBorder("Consulta"));
        pesquisa.add(new JLabel("Pesquisar por:"));
        pesquisa.add(cbCriterio);
        pesquisa.add(txtPesquisa);
        pesquisa.add(btnPesquisar);
        pesquisa.add(btnTodos);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(pesquisa, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Telas.executar(this, this::carregarSelecionado);
            }
        });

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(topo, BorderLayout.NORTH);
        getContentPane().add(centro, BorderLayout.CENTER);
    }

    private static void adicionar(JPanel painel, String rotulo, JTextField campo, int coluna, int linha) {
        painel.add(new JLabel(rotulo), posicao(coluna, linha, 0));
        painel.add(campo, posicao(coluna + 1, linha, 1));
    }

    private void salvar() {
        Long id = idDoFormulario();
        Livro livro;
        if (id == null) {
            livro = controller.cadastrar(txtTitulo.getText(), txtAutor.getText(), txtIsbn.getText(),
                    txtEditora.getText(), txtAno.getText(), txtQuantidade.getText());
            Telas.informar(this, "Livro cadastrado com ID " + livro.getId() + ".");
        } else {
            livro = controller.atualizar(id, txtTitulo.getText(), txtAutor.getText(), txtIsbn.getText(),
                    txtEditora.getText(), txtAno.getText(), txtQuantidade.getText());
            Telas.informar(this, "Livro atualizado.");
        }
        listarTodos();
        preencher(livro);
    }

    private void excluir() {
        Long id = idDoFormulario();
        if (id == null) {
            throw new IllegalArgumentException("Selecione um livro na tabela.");
        }
        if (Telas.confirmar(this, "Excluir o livro \"" + txtTitulo.getText() + "\"?")) {
            controller.excluir(id);
            limpar();
            listarTodos();
        }
    }

    private void pesquisar() {
        Criterio criterio = (Criterio) cbCriterio.getSelectedItem();
        List<Livro> livros = controller.pesquisar(criterio, txtPesquisa.getText());
        mostrar(livros);
        if (livros.isEmpty()) {
            Telas.informar(this, "Nenhum livro encontrado.");
        }
    }

    private void listarTodos() {
        mostrar(controller.listarTodos());
    }

    private void carregarSelecionado() {
        Long id = Telas.idSelecionado(tabela);
        if (id != null) {
            Livro livro = controller.buscarPorId(String.valueOf(id));
            if (livro != null) {
                preencher(livro);
            }
        }
    }

    private void mostrar(List<Livro> livros) {
        modelo.setRowCount(0);
        for (Livro l : livros) {
            modelo.addRow(new Object[]{l.getId(), l.getTitulo(), l.getAutor(), l.getIsbn(), l.getEditora(),
                l.getAnoPublicacao(), l.getQuantidadeTotal(), l.getQuantidadeDisponivel()});
        }
    }

    private void preencher(Livro livro) {
        txtId.setText(String.valueOf(livro.getId()));
        txtTitulo.setText(livro.getTitulo());
        txtAutor.setText(livro.getAutor());
        txtIsbn.setText(livro.getIsbn() == null ? "" : livro.getIsbn());
        txtEditora.setText(livro.getEditora() == null ? "" : livro.getEditora());
        txtAno.setText(livro.getAnoPublicacao() == null ? "" : String.valueOf(livro.getAnoPublicacao()));
        txtQuantidade.setText(String.valueOf(livro.getQuantidadeTotal()));
        txtDisponivel.setText(String.valueOf(livro.getQuantidadeDisponivel()));
    }

    private void limpar() {
        for (JTextField campo : new JTextField[]{txtId, txtTitulo, txtAutor, txtIsbn, txtEditora,
            txtAno, txtQuantidade, txtDisponivel}) {
            campo.setText("");
        }
        tabela.clearSelection();
        txtTitulo.requestFocus();
    }

    private Long idDoFormulario() {
        String id = txtId.getText().trim();
        return id.isEmpty() ? null : Long.valueOf(id);
    }
}
