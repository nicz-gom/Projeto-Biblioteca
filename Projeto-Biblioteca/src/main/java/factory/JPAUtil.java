package factory;

import database.DatabaseMain;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Mantem o {@link EntityManagerFactory} da aplicacao.
 *
 * <p>Ciclo de vida: o EntityManagerFactory e caro (le o persistence.xml,
 * conecta ao banco, valida o mapeamento), por isso existe <b>um</b> por
 * aplicacao e e fechado ao sair. Ja o {@link EntityManager} e leve e
 * descartavel: os DAOs criam um por operacao e o fecham no {@code finally}.</p>
 */
public final class JPAUtil {

    private static EntityManagerFactory emf;

    private JPAUtil() {
    }

    public static synchronized EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            emf = Persistence.createEntityManagerFactory(DatabaseMain.PERSISTENCE_UNIT,
                    DatabaseMain.sobrescritasJPA());
        }
        return emf;
    }

    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public static synchronized void fechar() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
    }
}
