package modules.emprestimo.dao;

import database.DAOException;
import factory.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import modules.emprestimo.model.Emprestimo;
import modules.emprestimo.model.SituacaoEmprestimo;
import modules.livro.model.Livro;
import modules.usuario.model.Usuario;

/**
 * Persistencia de emprestimos com JPA/Hibernate.
 *
 * <p>Exemplos de recursos do JPA usados aqui:</p>
 * <ul>
 *   <li><b>Dirty checking</b>: ao emprestar/devolver, so alteramos
 *       {@code livro.quantidadeDisponivel} no objeto gerenciado; o Hibernate
 *       gera o UPDATE sozinho no commit.</li>
 *   <li><b>Transacao</b>: o INSERT do emprestimo e o UPDATE do livro sao
 *       confirmados juntos ou desfeitos juntos.</li>
 *   <li><b>JOIN FETCH</b> em JPQL para carregar livro e usuario na mesma
 *       consulta (evita LazyInitializationException e o problema N+1).</li>
 *   <li><b>UPDATE em lote</b> com JPQL para marcar atrasos.</li>
 * </ul>
 */
public class EmprestimoDAOJPA implements EmprestimoDAO {

    private static final String SELECT_COM_RELACIONAMENTOS =
            "SELECT e FROM Emprestimo e JOIN FETCH e.livro JOIN FETCH e.usuario ";

    private final EntityManagerFactory emf;

    public EmprestimoDAOJPA() {
        this(JPAUtil.getEntityManagerFactory());
    }

    public EmprestimoDAOJPA(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public Emprestimo registrarEmprestimo(Long livroId, Long usuarioId, LocalDate dataEmprestimo,
            LocalDate dataPrevistaDevolucao) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Bloqueia a linha do livro para que dois emprestimos simultaneos
            // nao usem o mesmo exemplar.
            Livro livro = em.find(Livro.class, livroId, LockModeType.PESSIMISTIC_WRITE);
            if (livro == null) {
                throw new IllegalArgumentException("Livro de ID " + livroId + " nao encontrado.");
            }
            Usuario usuario = em.find(Usuario.class, usuarioId);
            if (usuario == null) {
                throw new IllegalArgumentException("Usuario de ID " + usuarioId + " nao encontrado.");
            }

            livro.emprestarExemplar(); // so altera o objeto; o UPDATE sai no commit
            Emprestimo emprestimo = new Emprestimo(livro, usuario, dataEmprestimo, dataPrevistaDevolucao);
            em.persist(emprestimo);

            tx.commit();
            return emprestimo;
        } catch (IllegalArgumentException | IllegalStateException e) {
            rollback(tx);
            throw e; // regra de negocio: repassa a mensagem original
        } catch (RuntimeException e) {
            rollback(tx);
            throw new DAOException("Erro ao registrar emprestimo", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Emprestimo registrarDevolucao(Long emprestimoId, LocalDate dataDevolucao) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Emprestimo emprestimo = em.find(Emprestimo.class, emprestimoId);
            if (emprestimo == null) {
                throw new IllegalArgumentException("Emprestimo de ID " + emprestimoId + " nao encontrado.");
            }
            em.lock(emprestimo.getLivro(), LockModeType.PESSIMISTIC_WRITE);

            emprestimo.registrarDevolucao(dataDevolucao); // altera emprestimo e livro

            tx.commit();
            return emprestimo;
        } catch (IllegalArgumentException | IllegalStateException e) {
            rollback(tx);
            throw e;
        } catch (RuntimeException e) {
            rollback(tx);
            throw new DAOException("Erro ao registrar devolucao", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Emprestimo buscarPorId(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            List<Emprestimo> resultado = em.createQuery(SELECT_COM_RELACIONAMENTOS + "WHERE e.id = :id",
                    Emprestimo.class)
                    .setParameter("id", id)
                    .getResultList();
            return resultado.isEmpty() ? null : resultado.get(0);
        } catch (RuntimeException e) {
            throw new DAOException("Erro ao buscar emprestimo", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Emprestimo> listarTodos() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(SELECT_COM_RELACIONAMENTOS
                    + "ORDER BY e.dataEmprestimo DESC, e.id DESC", Emprestimo.class)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new DAOException("Erro ao listar emprestimos", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Emprestimo> listarPorSituacao(SituacaoEmprestimo situacao) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(SELECT_COM_RELACIONAMENTOS
                    + "WHERE e.situacao = :situacao ORDER BY e.dataPrevistaDevolucao", Emprestimo.class)
                    .setParameter("situacao", situacao)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new DAOException("Erro ao listar emprestimos", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Emprestimo> listarEmAberto() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(SELECT_COM_RELACIONAMENTOS
                    + "WHERE e.situacao <> :devolvido ORDER BY e.dataPrevistaDevolucao", Emprestimo.class)
                    .setParameter("devolvido", SituacaoEmprestimo.DEVOLVIDO)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new DAOException("Erro ao listar emprestimos", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Emprestimo> listarPorUsuario(Long usuarioId) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(SELECT_COM_RELACIONAMENTOS
                    + "WHERE e.usuario.id = :usuarioId ORDER BY e.dataEmprestimo DESC", Emprestimo.class)
                    .setParameter("usuarioId", usuarioId)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new DAOException("Erro ao listar emprestimos", e);
        } finally {
            em.close();
        }
    }

    @Override
    public int atualizarAtrasados(LocalDate hoje) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            int alterados = em.createQuery("UPDATE Emprestimo e SET e.situacao = :atrasado"
                    + " WHERE e.situacao = :ativo AND e.dataPrevistaDevolucao < :hoje")
                    .setParameter("atrasado", SituacaoEmprestimo.ATRASADO)
                    .setParameter("ativo", SituacaoEmprestimo.ATIVO)
                    .setParameter("hoje", hoje)
                    .executeUpdate();
            tx.commit();
            return alterados;
        } catch (RuntimeException e) {
            rollback(tx);
            throw new DAOException("Erro ao atualizar emprestimos atrasados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public long contarPorLivro(Long livroId) {
        return contar("SELECT COUNT(e) FROM Emprestimo e WHERE e.livro.id = :id", livroId);
    }

    @Override
    public long contarPorUsuario(Long usuarioId) {
        return contar("SELECT COUNT(e) FROM Emprestimo e WHERE e.usuario.id = :id", usuarioId);
    }

    private long contar(String jpql, Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(jpql, Long.class).setParameter("id", id).getSingleResult();
        } catch (RuntimeException e) {
            throw new DAOException("Erro ao contar emprestimos", e);
        } finally {
            em.close();
        }
    }

    private static void rollback(EntityTransaction tx) {
        if (tx.isActive()) {
            tx.rollback();
        }
    }
}
