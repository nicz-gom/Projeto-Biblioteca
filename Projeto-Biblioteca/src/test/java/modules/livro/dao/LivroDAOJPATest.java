package modules.livro.dao;

import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import support.BancoDeTeste;

class LivroDAOJPATest extends LivroDAOContratoTest {

    private static EntityManagerFactory emf;
    private LivroDAO dao;

    @BeforeAll
    static void criarBanco() {
        emf = BancoDeTeste.criarEMF("livrojpa");
    }

    @AfterAll
    static void fecharBanco() {
        emf.close();
    }

    @BeforeEach
    void limpar() {
        BancoDeTeste.limpar(emf);
        dao = new LivroDAOJPA(emf);
    }

    @Override
    protected LivroDAO dao() {
        return dao;
    }
}
