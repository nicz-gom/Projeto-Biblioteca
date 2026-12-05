package modules.livro.controller;

import static util.Conversor.inteiroOuNulo;
import static util.Conversor.longObrigatorio;
import static util.Conversor.obrigatorio;
import static util.Conversor.textoOuNulo;

import database.DAOException;
import java.util.List;
import modules.emprestimo.dao.EmprestimoDAO;
import modules.livro.dao.LivroDAO;
import modules.livro.model.Livro;

/**
 * Controller de livros: valida os dados vindos da view e delega a
 * persistencia para um {@link LivroDAO}. Nao sabe se o DAO e JDBC ou JPA.
 */
public class LivroController {

    /** Criterios de pesquisa oferecidos na tela. */
    public enum Criterio {
        TITULO("Título"),
        AUTOR("Autor"),
        ID("ID"),
        DISPONIVEIS("Somente disponíveis");

        private final String descricao;

        Criterio(String descricao) {
            this.descricao = descricao;
        }

        @Override
        public String toString() {
            return descricao;
        }
    }

    private final LivroDAO livroDAO;
    private final EmprestimoDAO emprestimoDAO;

    public LivroController(LivroDAO livroDAO, EmprestimoDAO emprestimoDAO) {
        this.livroDAO = livroDAO;
        this.emprestimoDAO = emprestimoDAO;
    }

    public Livro cadastrar(String titulo, String autor, String isbn, String editora,
            String ano, String quantidade) {
        Livro livro = new Livro(
                obrigatorio(titulo, "Título"),
                obrigatorio(autor, "Autor"),
                textoOuNulo(isbn),
                textoOuNulo(editora),
                validarAno(ano),
                validarQuantidade(quantidade));
        livroDAO.salvar(livro);
        return livro;
    }

    public Livro atualizar(Long id, String titulo, String autor, String isbn, String editora,
            String ano, String quantidade) {
        if (id == null) {
            throw new IllegalArgumentException("Selecione um livro para atualizar.");
        }
        Livro livro = livroDAO.buscarPorId(id);
        if (livro == null) {
            throw new DAOException("Livro de ID " + id + " não encontrado.");
        }
        int novoTotal = validarQuantidade(quantidade);
        int emprestados = livro.getQuantidadeEmprestada();
        if (novoTotal < emprestados) {
            throw new IllegalArgumentException("Há " + emprestados
                    + " exemplar(es) emprestado(s); a quantidade total não pode ser menor que isso.");
        }
        livro.setTitulo(obrigatorio(titulo, "Título"));
        livro.setAutor(obrigatorio(autor, "Autor"));
        livro.setIsbn(textoOuNulo(isbn));
        livro.setEditora(textoOuNulo(editora));
        livro.setAnoPublicacao(validarAno(ano));
        livro.setQuantidadeTotal(novoTotal);
        livro.setQuantidadeDisponivel(novoTotal - emprestados);
        livroDAO.atualizar(livro);
        return livro;
    }

    public void excluir(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Selecione um livro para excluir.");
        }
        if (emprestimoDAO != null && emprestimoDAO.contarPorLivro(id) > 0) {
            throw new IllegalStateException("Este livro possui empréstimos registrados e não pode ser excluído.");
        }
        livroDAO.excluir(id);
    }

    public Livro buscarPorId(String id) {
        return livroDAO.buscarPorId(longObrigatorio(id, "ID"));
    }

    public List<Livro> listarTodos() {
        return livroDAO.listarTodos();
    }

    public List<Livro> listarDisponiveis() {
        return livroDAO.listarDisponiveis();
    }

    public List<Livro> pesquisar(Criterio criterio, String termo) {
        String texto = termo == null ? "" : termo.trim();
        return switch (criterio) {
            case TITULO -> livroDAO.buscarPorTitulo(texto);
            case AUTOR -> livroDAO.buscarPorAutor(texto);
            case DISPONIVEIS -> livroDAO.listarDisponiveis();
            case ID -> {
                Livro livro = buscarPorId(texto);
                yield livro == null ? List.of() : List.of(livro);
            }
        };
    }

    private Integer validarAno(String ano) {
        Integer valor = inteiroOuNulo(ano, "Ano");
        if (valor != null && (valor < 0 || valor > 9999)) {
            throw new IllegalArgumentException("Ano de publicação inválido.");
        }
        return valor;
    }

    private int validarQuantidade(String quantidade) {
        Integer valor = inteiroOuNulo(obrigatorio(quantidade, "Quantidade"), "Quantidade");
        if (valor < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }
        return valor;
    }
}
