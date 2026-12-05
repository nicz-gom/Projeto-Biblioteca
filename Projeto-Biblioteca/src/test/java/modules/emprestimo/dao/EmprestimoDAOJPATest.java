package modules.emprestimo.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.persistence.EntityManagerFactory;
import java.time.LocalDate;
import java.util.List;
import modules.emprestimo.model.Emprestimo;
import modules.emprestimo.model.SituacaoEmprestimo;
import modules.livro.dao.LivroDAO;
import modules.livro.dao.LivroDAOJPA;
import modules.livro.model.Livro;
import modules.usuario.dao.UsuarioDAO;
import modules.usuario.dao.UsuarioDAOJPA;
import modules.usuario.model.Usuario;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import support.BancoDeTeste;

class EmprestimoDAOJPATest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 4);

    private static EntityManagerFactory emf;
    private LivroDAO livroDAO;
    private UsuarioDAO usuarioDAO;
    private EmprestimoDAO emprestimoDAO;
    private Livro livro;
    private Usuario usuario;

    @BeforeAll
    static void criarBanco() {
        emf = BancoDeTeste.criarEMF("emprestimo");
    }

    @AfterAll
    static void fecharBanco() {
        emf.close();
    }

    @BeforeEach
    void preparar() {
        BancoDeTeste.limpar(emf);
        livroDAO = new LivroDAOJPA(emf);
        usuarioDAO = new UsuarioDAOJPA(emf);
        emprestimoDAO = new EmprestimoDAOJPA(emf);

        livro = new Livro("O Cortico", "Aluisio Azevedo", null, null, 1890, 2);
        livroDAO.salvar(livro);
        usuario = new Usuario("Ana", "ana@exemplo.com", null);
        usuarioDAO.salvar(usuario);
    }

    private Emprestimo emprestar(LocalDate data, LocalDate prevista) {
        return emprestimoDAO.registrarEmprestimo(livro.getId(), usuario.getId(), data, prevista);
    }

    @Test
    void emprestimoRetiraExemplarDoAcervo() {
        Emprestimo e = emprestar(HOJE, HOJE.plusDays(14));

        assertNotNull(e.getId());
        assertEquals(SituacaoEmprestimo.ATIVO, e.getSituacao());
        assertEquals(1, livroDAO.buscarPorId(livro.getId()).getQuantidadeDisponivel());

        Emprestimo lido = emprestimoDAO.buscarPorId(e.getId());
        assertEquals("O Cortico", lido.getLivro().getTitulo());   // relacionamento carregado (JOIN FETCH)
        assertEquals("Ana", lido.getUsuario().getNome());
        assertEquals(HOJE.plusDays(14), lido.getDataPrevistaDevolucao());
    }

    @Test
    void semExemplarDisponivelFazRollback() {
        emprestar(HOJE, HOJE.plusDays(7));
        emprestar(HOJE, HOJE.plusDays(7));

        assertThrows(IllegalStateException.class, () -> emprestar(HOJE, HOJE.plusDays(7)));
        assertEquals(2, emprestimoDAO.listarTodos().size(), "nenhum emprestimo extra gravado");
        assertEquals(0, livroDAO.buscarPorId(livro.getId()).getQuantidadeDisponivel());
    }

    @Test
    void devolucaoDevolveExemplarERegistraData() {
        Emprestimo e = emprestar(HOJE, HOJE.plusDays(7));
        Emprestimo devolvido = emprestimoDAO.registrarDevolucao(e.getId(), HOJE.plusDays(10));

        assertEquals(SituacaoEmprestimo.DEVOLVIDO, devolvido.getSituacao());
        assertEquals(HOJE.plusDays(10), devolvido.getDataDevolucao());
        assertEquals(3, devolvido.diasDeAtraso(HOJE.plusDays(30)));
        assertEquals(2, livroDAO.buscarPorId(livro.getId()).getQuantidadeDisponivel());

        assertThrows(IllegalStateException.class,
                () -> emprestimoDAO.registrarDevolucao(e.getId(), HOJE.plusDays(11)));
    }

    @Test
    void marcaAtrasadosEFiltraConsultas() {
        Emprestimo vencido = emprestar(HOJE.minusDays(20), HOJE.minusDays(6));
        Emprestimo emDia = emprestar(HOJE, HOJE.plusDays(14));

        assertEquals(1, emprestimoDAO.atualizarAtrasados(HOJE));
        assertEquals(SituacaoEmprestimo.ATRASADO, emprestimoDAO.buscarPorId(vencido.getId()).getSituacao());
        assertEquals(SituacaoEmprestimo.ATIVO, emprestimoDAO.buscarPorId(emDia.getId()).getSituacao());

        emprestimoDAO.registrarDevolucao(emDia.getId(), HOJE);
        assertEquals(1, emprestimoDAO.listarEmAberto().size());
        assertEquals(1, emprestimoDAO.listarPorSituacao(SituacaoEmprestimo.DEVOLVIDO).size());
        List<Emprestimo> daAna = emprestimoDAO.listarPorUsuario(usuario.getId());
        assertEquals(2, daAna.size());
        assertEquals(2, emprestimoDAO.contarPorLivro(livro.getId()));
        assertEquals(2, emprestimoDAO.contarPorUsuario(usuario.getId()));
    }
}
