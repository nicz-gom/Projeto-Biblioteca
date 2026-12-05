package modules.emprestimo.controller;

import static util.Conversor.data;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import modules.emprestimo.dao.EmprestimoDAO;
import modules.emprestimo.model.Emprestimo;
import modules.emprestimo.model.SituacaoEmprestimo;
import modules.livro.dao.LivroDAO;
import modules.livro.model.Livro;
import modules.usuario.dao.UsuarioDAO;
import modules.usuario.model.Usuario;

/** Controller do modulo de emprestimo e devolucao. */
public class EmprestimoController {

    public static final int PRAZO_PADRAO_DIAS = 14;

    /** Filtros oferecidos na tela de emprestimos. */
    public enum Filtro {
        TODOS("Todos"),
        EM_ABERTO("Em aberto"),
        ATRASADOS("Atrasados"),
        DEVOLVIDOS("Devolvidos");

        private final String descricao;

        Filtro(String descricao) {
            this.descricao = descricao;
        }

        @Override
        public String toString() {
            return descricao;
        }
    }

    private final EmprestimoDAO emprestimoDAO;
    private final LivroDAO livroDAO;
    private final UsuarioDAO usuarioDAO;
    private final Clock relogio;

    public EmprestimoController(EmprestimoDAO emprestimoDAO, LivroDAO livroDAO, UsuarioDAO usuarioDAO) {
        this(emprestimoDAO, livroDAO, usuarioDAO, Clock.systemDefaultZone());
    }

    public EmprestimoController(EmprestimoDAO emprestimoDAO, LivroDAO livroDAO, UsuarioDAO usuarioDAO,
            Clock relogio) {
        this.emprestimoDAO = emprestimoDAO;
        this.livroDAO = livroDAO;
        this.usuarioDAO = usuarioDAO;
        this.relogio = relogio;
    }

    public LocalDate hoje() {
        return LocalDate.now(relogio);
    }

    public LocalDate devolucaoPrevistaPadrao() {
        return hoje().plusDays(PRAZO_PADRAO_DIAS);
    }

    public List<Livro> listarLivrosDisponiveis() {
        return livroDAO.listarDisponiveis();
    }

    public List<Usuario> listarUsuarios() {
        return usuarioDAO.listarTodos();
    }

    public Emprestimo registrarEmprestimo(Livro livro, Usuario usuario, String dataEmprestimo,
            String dataPrevista) {
        if (livro == null) {
            throw new IllegalArgumentException("Selecione o livro.");
        }
        if (usuario == null) {
            throw new IllegalArgumentException("Selecione o usuário responsável.");
        }
        LocalDate emprestimo = data(dataEmprestimo, "Data do empréstimo");
        LocalDate prevista = data(dataPrevista, "Devolução prevista");
        if (prevista.isBefore(emprestimo)) {
            throw new IllegalArgumentException("A devolução prevista não pode ser anterior à data do empréstimo.");
        }
        return emprestimoDAO.registrarEmprestimo(livro.getId(), usuario.getId(), emprestimo, prevista);
    }

    public Emprestimo registrarDevolucao(Long emprestimoId, String dataDevolucao) {
        if (emprestimoId == null) {
            throw new IllegalArgumentException("Selecione um empréstimo.");
        }
        return emprestimoDAO.registrarDevolucao(emprestimoId, data(dataDevolucao, "Data de devolução"));
    }

    public List<Emprestimo> listar(Filtro filtro) {
        emprestimoDAO.atualizarAtrasados(hoje());
        return switch (filtro) {
            case TODOS -> emprestimoDAO.listarTodos();
            case EM_ABERTO -> emprestimoDAO.listarEmAberto();
            case ATRASADOS -> emprestimoDAO.listarPorSituacao(SituacaoEmprestimo.ATRASADO);
            case DEVOLVIDOS -> emprestimoDAO.listarPorSituacao(SituacaoEmprestimo.DEVOLVIDO);
        };
    }

    public List<Emprestimo> listarPorUsuario(Usuario usuario) {
        emprestimoDAO.atualizarAtrasados(hoje());
        return emprestimoDAO.listarPorUsuario(usuario.getId());
    }
}
