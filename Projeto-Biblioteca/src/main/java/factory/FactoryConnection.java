package factory;

import database.DAOException;
import database.DatabaseMain;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Fabrica de conexoes JDBC (abordagem da primeira entrega).
 *
 * <p>No JDBC a aplicacao e responsavel por abrir/fechar conexoes e por criar
 * as tabelas. No JPA esse trabalho fica com o EntityManager/Hibernate
 * (ver {@link JPAUtil}).</p>
 */
public final class FactoryConnection {

    private FactoryConnection() {
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(DatabaseMain.getUrl(),
                    DatabaseMain.getUsuario(), DatabaseMain.getSenha());
        } catch (SQLException e) {
            throw new DAOException("Nao foi possivel conectar ao banco de dados", e);
        }
    }

    /**
     * Cria a tabela livro caso ainda nao exista. No JDBC o DDL e escrito a mao;
     * no JPA ele e gerado a partir das anotacoes da entidade.
     */
    public static void inicializarSchemaJDBC() {
        String sql = "CREATE TABLE IF NOT EXISTS livro ("
                + " id BIGINT NOT NULL AUTO_INCREMENT,"
                + " titulo VARCHAR(150) NOT NULL,"
                + " autor VARCHAR(100) NOT NULL,"
                + " isbn VARCHAR(20) NULL UNIQUE,"
                + " editora VARCHAR(100) NULL,"
                + " ano_publicacao INT NULL,"
                + " quantidade_total INT NOT NULL,"
                + " quantidade_disponivel INT NOT NULL,"
                + " PRIMARY KEY (id))";
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new DAOException("Erro ao criar a tabela livro", e);
        }
    }
}
