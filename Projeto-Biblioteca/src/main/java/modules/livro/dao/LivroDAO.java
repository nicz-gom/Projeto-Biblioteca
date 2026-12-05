package modules.livro.dao;

import java.util.List;
import modules.livro.model.Livro;

/**
 * Contrato de persistencia de livros.
 *
 * <p>O controller e a view conhecem apenas esta interface. Existem duas
 * implementacoes: {@link LivroDAOJDBC} (primeira entrega) e
 * {@link LivroDAOJPA} (JPA/Hibernate). A escolha e feita em
 * {@code factory.DAOFactory}.</p>
 */
public interface LivroDAO {

    /** Insere o livro e preenche o id gerado. */
    void salvar(Livro livro);

    void atualizar(Livro livro);

    void excluir(Long id);

    /** @return o livro ou {@code null} se nao existir. */
    Livro buscarPorId(Long id);

    List<Livro> listarTodos();

    List<Livro> buscarPorTitulo(String trecho);

    List<Livro> buscarPorAutor(String trecho);

    /** Livros com pelo menos um exemplar disponivel. */
    List<Livro> listarDisponiveis();

    long contar();
}
