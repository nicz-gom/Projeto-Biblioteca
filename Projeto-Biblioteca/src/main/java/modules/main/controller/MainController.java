package modules.main.controller;

import factory.DAOFactory;
import factory.TipoPersistencia;
import modules.emprestimo.controller.EmprestimoController;
import modules.emprestimo.dao.EmprestimoDAO;
import modules.emprestimo.view.EmprestimoView;
import modules.livro.controller.LivroController;
import modules.livro.dao.LivroDAO;
import modules.livro.view.LivroView;
import modules.usuario.controller.UsuarioController;
import modules.usuario.dao.UsuarioDAO;
import modules.usuario.view.UsuarioView;

/**
 * Monta a aplicacao: pede os DAOs para a {@link DAOFactory}, entrega cada um
 * ao seu controller e abre as telas. E o unico lugar que decide a tecnologia
 * de persistencia.
 */
public class MainController {

    private final TipoPersistencia tipoPersistencia;
    private final LivroController livroController;
    private final UsuarioController usuarioController;
    private final EmprestimoController emprestimoController;

    public MainController(TipoPersistencia tipoPersistencia) {
        this.tipoPersistencia = tipoPersistencia;
        LivroDAO livroDAO = DAOFactory.criarLivroDAO(tipoPersistencia);
        UsuarioDAO usuarioDAO = DAOFactory.criarUsuarioDAO();
        EmprestimoDAO emprestimoDAO = DAOFactory.criarEmprestimoDAO();

        this.livroController = new LivroController(livroDAO, emprestimoDAO);
        this.usuarioController = new UsuarioController(usuarioDAO, emprestimoDAO);
        this.emprestimoController = new EmprestimoController(emprestimoDAO, livroDAO, usuarioDAO);
    }

    public String descricaoPersistencia() {
        return tipoPersistencia.toString();
    }

    public void abrirLivros() {
        new LivroView(livroController).setVisible(true);
    }

    public void abrirUsuarios() {
        new UsuarioView(usuarioController).setVisible(true);
    }

    public void abrirEmprestimos() {
        new EmprestimoView(emprestimoController).setVisible(true);
    }
}
