package projeto.biblioteca;

import factory.JPAUtil;
import java.time.LocalDate;
import modules.emprestimo.dao.EmprestimoDAO;
import modules.emprestimo.dao.EmprestimoDAOJPA;
import modules.emprestimo.model.Emprestimo;
import modules.livro.dao.LivroDAO;
import modules.livro.dao.LivroDAOJPA;
import modules.livro.model.Livro;
import modules.usuario.dao.UsuarioDAO;
import modules.usuario.dao.UsuarioDAOJPA;
import modules.usuario.model.Usuario;
import util.Conversor;

/**
 * Demonstracao em console de todas as operacoes com JPA/Hibernate, usando o
 * banco configurado no persistence.xml. Como {@code hibernate.show_sql} esta
 * ligado, cada passo mostra o SQL gerado pelo Hibernate (evidencia para o
 * relatorio). Os registros criados sao removidos ao final.
 */
public class DemonstracaoJPA {

    public static void main(String[] args) {
        LivroDAO livroDAO = new LivroDAOJPA();
        UsuarioDAO usuarioDAO = new UsuarioDAOJPA();
        EmprestimoDAO emprestimoDAO = new EmprestimoDAOJPA();
        try {
            passo("1. Cadastrar livro (em.persist)");
            Livro livro = new Livro("Demonstracao JPA", "Autor Exemplo", null, "Editora", 2024, 2);
            livroDAO.salvar(livro);
            System.out.println("   -> cadastrado com ID " + livro.getId());

            passo("2. Consultar pelo ID (em.find)");
            System.out.println("   -> " + livroDAO.buscarPorId(livro.getId()));

            passo("3. Atualizar (em.merge)");
            livro.setTitulo("Demonstracao JPA - edicao revisada");
            livroDAO.atualizar(livro);
            System.out.println("   -> " + livroDAO.buscarPorId(livro.getId()).getTitulo());

            passo("4. Listar todos (JPQL: SELECT l FROM Livro l ORDER BY l.titulo)");
            livroDAO.listarTodos().forEach(l -> System.out.println("   -> [" + l.getId() + "] " + l));

            passo("5. Consultas JPQL com parametros");
            System.out.println("   -> por titulo 'demonstracao': " + livroDAO.buscarPorTitulo("demonstracao").size());
            System.out.println("   -> por autor 'exemplo': " + livroDAO.buscarPorAutor("exemplo").size());
            System.out.println("   -> disponiveis: " + livroDAO.listarDisponiveis().size());
            System.out.println("   -> total (COUNT): " + livroDAO.contar());

            passo("6. Emprestimo (INSERT emprestimo + UPDATE livro na mesma transacao)");
            Usuario usuario = new Usuario("Usuario Demonstracao", "demo." + System.currentTimeMillis()
                    + "@exemplo.com", null);
            usuarioDAO.salvar(usuario);
            LocalDate hoje = LocalDate.now();
            Emprestimo emprestimo = emprestimoDAO.registrarEmprestimo(livro.getId(), usuario.getId(),
                    hoje, hoje.plusDays(14));
            System.out.println("   -> emprestimo " + emprestimo.getId() + ", devolver ate "
                    + Conversor.formatar(emprestimo.getDataPrevistaDevolucao())
                    + "; disponiveis agora: " + livroDAO.buscarPorId(livro.getId()).getQuantidadeDisponivel());

            passo("7. Devolucao");
            emprestimoDAO.registrarDevolucao(emprestimo.getId(), hoje);
            System.out.println("   -> situacao: " + emprestimoDAO.buscarPorId(emprestimo.getId()).getSituacao()
                    + "; disponiveis agora: " + livroDAO.buscarPorId(livro.getId()).getQuantidadeDisponivel());

            passo("8. Consultar emprestimos (JPQL com JOIN FETCH)");
            emprestimoDAO.listarPorUsuario(usuario.getId()).forEach(e -> System.out.println("   -> "
                    + e.getLivro().getTitulo() + " / " + e.getUsuario().getNome() + " / " + e.getSituacao()));

            passo("9. Limpeza: excluir registros da demonstracao (em.remove)");
            excluirEmprestimo(emprestimo.getId());
            usuarioDAO.excluir(usuario.getId());
            livroDAO.excluir(livro.getId());
            System.out.println("   -> livro existe? " + (livroDAO.buscarPorId(livro.getId()) != null));
        } finally {
            JPAUtil.fechar();
        }
    }

    private static void excluirEmprestimo(Long id) {
        var em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.remove(em.find(Emprestimo.class, id));
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    private static void passo(String titulo) {
        System.out.println();
        System.out.println("=== " + titulo + " ===");
    }
}
