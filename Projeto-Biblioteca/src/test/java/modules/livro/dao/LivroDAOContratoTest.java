package modules.livro.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import database.DAOException;
import java.util.List;
import modules.livro.model.Livro;
import org.junit.jupiter.api.Test;

/**
 * Mesmos testes executados contra as duas implementacoes (JDBC e JPA):
 * mostra que o resto da aplicacao pode trocar uma pela outra.
 */
abstract class LivroDAOContratoTest {

    protected abstract LivroDAO dao();

    private Livro novo(String titulo, String autor, String isbn, int quantidade) {
        Livro livro = new Livro(titulo, autor, isbn, "Editora X", 2020, quantidade);
        dao().salvar(livro);
        return livro;
    }

    @Test
    void cadastraEConsultaPorId() {
        Livro livro = novo("Dom Casmurro", "Machado de Assis", "111", 3);
        assertNotNull(livro.getId(), "id deve ser gerado pelo banco");

        Livro lido = dao().buscarPorId(livro.getId());
        assertEquals("Dom Casmurro", lido.getTitulo());
        assertEquals("Machado de Assis", lido.getAutor());
        assertEquals(2020, lido.getAnoPublicacao());
        assertEquals(3, lido.getQuantidadeTotal());
        assertEquals(3, lido.getQuantidadeDisponivel());
    }

    @Test
    void buscarIdInexistenteRetornaNulo() {
        assertNull(dao().buscarPorId(999_999L));
    }

    @Test
    void listaOrdenadoPorTitulo() {
        novo("Memorias Postumas", "Machado de Assis", null, 1);
        novo("A Hora da Estrela", "Clarice Lispector", null, 1);
        List<Livro> livros = dao().listarTodos();
        assertEquals(2, livros.size());
        assertEquals("A Hora da Estrela", livros.get(0).getTitulo());
        assertEquals(2, dao().contar());
    }

    @Test
    void atualizaLivro() {
        Livro livro = novo("Titulo antigo", "Autor", null, 2);
        livro.setTitulo("Titulo novo");
        livro.setAnoPublicacao(null);
        livro.setQuantidadeTotal(5);
        livro.setQuantidadeDisponivel(5);
        dao().atualizar(livro);

        Livro lido = dao().buscarPorId(livro.getId());
        assertEquals("Titulo novo", lido.getTitulo());
        assertNull(lido.getAnoPublicacao());
        assertEquals(5, lido.getQuantidadeTotal());
    }

    @Test
    void excluiLivro() {
        Livro livro = novo("Para excluir", "Autor", null, 1);
        dao().excluir(livro.getId());
        assertNull(dao().buscarPorId(livro.getId()));
        assertThrows(DAOException.class, () -> dao().excluir(livro.getId()));
    }

    @Test
    void consultasPorTituloAutorEDisponibilidade() {
        novo("Dom Casmurro", "Machado de Assis", null, 1);
        novo("Quincas Borba", "Machado de Assis", null, 0);
        novo("Vidas Secas", "Graciliano Ramos", null, 2);

        assertEquals(1, dao().buscarPorTitulo("casmurro").size());
        assertEquals(2, dao().buscarPorAutor("MACHADO").size());
        List<Livro> disponiveis = dao().listarDisponiveis();
        assertEquals(2, disponiveis.size());
    }

    @Test
    void isbnDuplicadoGeraDAOException() {
        novo("Livro A", "Autor", "978-0", 1);
        assertThrows(DAOException.class, () -> novo("Livro B", "Autor", "978-0", 1));
    }
}
