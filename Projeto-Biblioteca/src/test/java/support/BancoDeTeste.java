package support;

import database.DatabaseMain;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.Map;

/**
 * Cria um EntityManagerFactory da mesma persistence-unit da aplicacao
 * (bibliotecaPU), trocando apenas a conexao para um H2 em memoria.
 * O mapeamento (entidades e anotacoes) e exatamente o usado com o MySQL.
 */
public final class BancoDeTeste {

    private BancoDeTeste() {
    }

    public static EntityManagerFactory criarEMF(String nomeBanco) {
        return Persistence.createEntityManagerFactory(DatabaseMain.PERSISTENCE_UNIT, Map.of(
                "jakarta.persistence.jdbc.driver", "org.h2.Driver",
                "jakarta.persistence.jdbc.url", "jdbc:h2:mem:" + nomeBanco + ";MODE=MySQL;DB_CLOSE_DELAY=-1",
                "jakarta.persistence.jdbc.user", "sa",
                "jakarta.persistence.jdbc.password", "",
                "hibernate.hbm2ddl.auto", "create-drop",
                "hibernate.show_sql", "false"));
    }

    public static void limpar(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.createQuery("DELETE FROM Emprestimo").executeUpdate();
            em.createQuery("DELETE FROM Usuario").executeUpdate();
            em.createQuery("DELETE FROM Livro").executeUpdate();
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
