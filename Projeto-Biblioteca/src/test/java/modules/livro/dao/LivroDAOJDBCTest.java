package modules.livro.dao;

import factory.FactoryConnection;
import java.sql.Connection;
import java.sql.Statement;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

class LivroDAOJDBCTest extends LivroDAOContratoTest {

    private final LivroDAO dao = new LivroDAOJDBC();

    @BeforeAll
    static void configurarBanco() {
        System.setProperty("db.url", "jdbc:h2:mem:livrojdbc;MODE=MySQL;DB_CLOSE_DELAY=-1");
        System.setProperty("db.user", "sa");
        System.setProperty("db.password", "");
        FactoryConnection.inicializarSchemaJDBC();
    }

    @AfterAll
    static void restaurar() {
        System.clearProperty("db.url");
        System.clearProperty("db.user");
        System.clearProperty("db.password");
    }

    @BeforeEach
    void limpar() throws Exception {
        try (Connection c = FactoryConnection.getConnection(); Statement st = c.createStatement()) {
            st.execute("DELETE FROM livro");
        }
    }

    @Override
    protected LivroDAO dao() {
        return dao;
    }
}
