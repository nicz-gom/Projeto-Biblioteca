package modules.usuario.dao;

import database.DAOException;
import factory.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import modules.usuario.model.Usuario;

/** Persistencia de usuarios com JPA/Hibernate. */
public class UsuarioDAOJPA implements UsuarioDAO {

    private final EntityManagerFactory emf;

    public UsuarioDAOJPA() {
        this(JPAUtil.getEntityManagerFactory());
    }

    public UsuarioDAOJPA(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public void salvar(Usuario usuario) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(usuario);
            tx.commit();
        } catch (RuntimeException e) {
            rollback(tx);
            throw new DAOException("Erro ao cadastrar usuario", e);
        } finally {
            em.close();
        }
    }

    @Override
    public void atualizar(Usuario usuario) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (em.find(Usuario.class, usuario.getId()) == null) {
                throw new DAOException("Usuario de ID " + usuario.getId() + " nao encontrado.");
            }
            em.merge(usuario);
            tx.commit();
        } catch (DAOException e) {
            rollback(tx);
            throw e;
        } catch (RuntimeException e) {
            rollback(tx);
            throw new DAOException("Erro ao atualizar usuario", e);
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
            Usuario usuario = em.find(Usuario.class, id);
            if (usuario == null) {
                throw new DAOException("Usuario de ID " + id + " nao encontrado.");
            }
            em.remove(usuario);
            tx.commit();
        } catch (DAOException e) {
            rollback(tx);
            throw e;
        } catch (RuntimeException e) {
            rollback(tx);
            throw new DAOException("Erro ao excluir usuario", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Usuario buscarPorId(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Usuario.class, id);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Usuario> listarTodos() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT u FROM Usuario u ORDER BY u.nome", Usuario.class)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new DAOException("Erro ao listar usuarios", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Usuario> buscarPorNome(String trecho) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT u FROM Usuario u WHERE LOWER(u.nome) LIKE :nome ORDER BY u.nome",
                    Usuario.class)
                    .setParameter("nome", "%" + trecho.toLowerCase() + "%")
                    .getResultList();
        } catch (RuntimeException e) {
            throw new DAOException("Erro ao buscar usuarios", e);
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
