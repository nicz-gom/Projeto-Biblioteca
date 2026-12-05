package modules.livro.dao;

import database.DAOException;
import factory.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import modules.livro.model.Livro;

/**
 * Implementacao com JPA/Hibernate.
 *
 * <p>Ciclo de vida usado em cada metodo:</p>
 * <ol>
 *   <li>cria um {@link EntityManager} a partir do EntityManagerFactory;</li>
 *   <li>para escrita: {@code begin()} -> operacao -> {@code commit()},
 *       com {@code rollback()} em caso de erro;</li>
 *   <li>fecha o EntityManager no {@code finally} (as entidades ficam
 *       <i>detached</i> e podem ser usadas pela view).</li>
 * </ol>
 * <p>Nao ha SQL nem conversao de ResultSet: o Hibernate gera o SQL a partir
 * do mapeamento da entidade e as consultas sao feitas em JPQL, sobre a
 * classe {@code Livro} e seus atributos (nao sobre a tabela).</p>
 */
public class LivroDAOJPA implements LivroDAO {

    private final EntityManagerFactory emf;

    public LivroDAOJPA() {
        this(JPAUtil.getEntityManagerFactory());
    }

    /** Permite injetar outro EntityManagerFactory (usado nos testes). */
    public LivroDAOJPA(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public void salvar(Livro livro) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(livro);          // transient -> managed (INSERT)
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new DAOException("Erro ao cadastrar livro", e);
        } finally {
            em.close();
        }
    }

    @Override
    public void atualizar(Livro livro) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (em.find(Livro.class, livro.getId()) == null) {
                throw new DAOException("Livro de ID " + livro.getId() + " nao encontrado.");
            }
            em.merge(livro);            // detached -> managed; UPDATE no commit
            tx.commit();
        } catch (DAOException e) {
            rollback(tx);
            throw e;
        } catch (RuntimeException e) {
            rollback(tx);
            throw new DAOException("Erro ao atualizar livro", e);
        } finally {
            em.close();
        }
    }

    @Override
    public void excluir(Long id) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Livro livro = em.find(Livro.class, id);
            if (livro == null) {
                throw new DAOException("Livro de ID " + id + " nao encontrado.");
            }
            em.remove(livro);           // managed -> removed (DELETE no commit)
            tx.commit();
        } catch (DAOException e) {
            rollback(tx);
            throw e;
        } catch (RuntimeException e) {
            rollback(tx);
            throw new DAOException("Erro ao excluir livro", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Livro buscarPorId(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Livro.class, id);
        } catch (RuntimeException e) {
            throw new DAOException("Erro ao buscar livro", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Livro> listarTodos() {
        return consultar("SELECT l FROM Livro l ORDER BY l.titulo", null);
    }

    @Override
    public List<Livro> buscarPorTitulo(String trecho) {
        return consultar("SELECT l FROM Livro l WHERE LOWER(l.titulo) LIKE :termo ORDER BY l.titulo",
                "%" + trecho.toLowerCase() + "%");
    }

    @Override
    public List<Livro> buscarPorAutor(String trecho) {
        return consultar("SELECT l FROM Livro l WHERE LOWER(l.autor) LIKE :termo ORDER BY l.autor, l.titulo",
                "%" + trecho.toLowerCase() + "%");
    }

    @Override
    public List<Livro> listarDisponiveis() {
        return consultar("SELECT l FROM Livro l WHERE l.quantidadeDisponivel > 0 ORDER BY l.titulo", null);
    }

    @Override
    public long contar() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT COUNT(l) FROM Livro l", Long.class).getSingleResult();
        } catch (RuntimeException e) {
            throw new DAOException("Erro ao contar livros", e);
        } finally {
            em.close();
        }
    }

    /** Executa uma consulta JPQL com (opcionalmente) o parametro nomeado :termo. */
    private List<Livro> consultar(String jpql, String termo) {
        EntityManager em = emf.createEntityManager();
        try {
            var query = em.createQuery(jpql, Livro.class);
            if (termo != null) {
                query.setParameter("termo", termo);
            }
            return query.getResultList();
        } catch (RuntimeException e) {
            throw new DAOException("Erro ao consultar livros", e);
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
