package modules.livro.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.persistence.EntityManagerFactory;
import java.time.LocalDate;
import modules.emprestimo.dao.EmprestimoDAO;
import modules.emprestimo.dao.EmprestimoDAOJPA;
import modules.livro.dao.LivroDAOJPA;
import modules.livro.model.Livro;
import modules.usuario.dao.UsuarioDAOJPA;
import modules.usuario.model.Usuario;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import support.BancoDeTeste;

class LivroControllerTest {

    private static EntityManagerFactory emf;
    private LivroController controller;
    private EmprestimoDAO emprestimoDAO;
    private UsuarioDAOJPA usuarioDAO;

    @BeforeAll
    static void criarBanco() {
        emf = BancoDeTeste.criarEMF("controller");
    }

    @AfterAll
    static void fecharBanco() {
        emf.close();
    }

    @BeforeEach
    void preparar() {
        BancoDeTeste.limpar(emf);
        emprestimoDAO = new EmprestimoDAOJPA(emf);
        usuarioDAO = new UsuarioDAOJPA(emf);
        controller = new LivroController(new LivroDAOJPA(emf), emprestimoDAO);
    }

    @Test
    void validaCamposObrigatorios() {
        assertThrows(IllegalArgumentException.class, () -> controller.cadastrar("", "Autor", "", "", "", "1"));
        assertThrows(IllegalArgumentException.class, () -> controller.cadastrar("T", "A", "", "", "abc", "1"));
        assertThrows(IllegalArgumentException.class, () -> controller.cadastrar("T", "A", "", "", "", "-1"));
    }

    @Test
    void camposOpcionaisEmBrancoViramNulo() {
        Livro livro = controller.cadastrar(" Titulo ", "Autor", " ", "", "", "2");
        assertEquals("Titulo", livro.getTitulo());
        assertNull(livro.getIsbn());
        assertNull(livro.getAnoPublicacao());
    }

    @Test
    void alterarQuantidadeRespeitaExemplaresEmprestados() {
        Livro livro = controller.cadastrar("Titulo", "Autor", "", "", "", "3");
        Usuario u = new Usuario("Bia", "bia@exemplo.com", null);
        usuarioDAO.salvar(u);
        emprestimoDAO.registrarEmprestimo(livro.getId(), u.getId(), LocalDate.now(), LocalDate.now().plusDays(7));
        emprestimoDAO.registrarEmprestimo(livro.getId(), u.getId(), LocalDate.now(), LocalDate.now().plusDays(7));

        assertThrows(IllegalArgumentException.class,
                () -> controller.atualizar(livro.getId(), "Titulo", "Autor", "", "", "", "1"));

        Livro atualizado = controller.atualizar(livro.getId(), "Titulo", "Autor", "", "", "", "5");
        assertEquals(5, atualizado.getQuantidadeTotal());
        assertEquals(3, atualizado.getQuantidadeDisponivel());

        assertThrows(IllegalStateException.class, () -> controller.excluir(livro.getId()),
                "livro com emprestimos nao pode ser excluido");
    }

    @Test
    void pesquisaPorId() {
        Livro livro = controller.cadastrar("Titulo", "Autor", "", "", "", "1");
        assertEquals(1, controller.pesquisar(LivroController.Criterio.ID, String.valueOf(livro.getId())).size());
        assertEquals(0, controller.pesquisar(LivroController.Criterio.ID, "999999").size());
        assertThrows(IllegalArgumentException.class, () -> controller.pesquisar(LivroController.Criterio.ID, "x"));
    }
}
