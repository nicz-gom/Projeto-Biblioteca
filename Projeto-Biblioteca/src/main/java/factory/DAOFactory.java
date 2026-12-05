package factory;

import modules.emprestimo.dao.EmprestimoDAO;
import modules.emprestimo.dao.EmprestimoDAOJPA;
import modules.livro.dao.LivroDAO;
import modules.livro.dao.LivroDAOJDBC;
import modules.livro.dao.LivroDAOJPA;
import modules.usuario.dao.UsuarioDAO;
import modules.usuario.dao.UsuarioDAOJPA;

/**
 * Unico ponto da aplicacao que conhece as classes concretas de DAO.
 *
 * <p>Controllers e views recebem apenas as interfaces ({@link LivroDAO},
 * {@link UsuarioDAO}, {@link EmprestimoDAO}). Trocar JDBC por JPA e uma
 * mudanca de configuracao, sem alterar a interface grafica:</p>
 * <pre>  -Dbiblioteca.persistencia=JDBC   (padrao: JPA)</pre>
 */
public final class DAOFactory {

    public static final String PROPRIEDADE_PERSISTENCIA = "biblioteca.persistencia";

    private DAOFactory() {
    }

    public static TipoPersistencia tipoConfigurado() {
        String valor = System.getProperty(PROPRIEDADE_PERSISTENCIA, TipoPersistencia.JPA.name());
        try {
            return TipoPersistencia.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return TipoPersistencia.JPA;
        }
    }

    public static LivroDAO criarLivroDAO(TipoPersistencia tipo) {
        return switch (tipo) {
            case JDBC -> {
                FactoryConnection.inicializarSchemaJDBC();
                yield new LivroDAOJDBC();
            }
            case JPA -> new LivroDAOJPA();
        };
    }

    public static UsuarioDAO criarUsuarioDAO() {
        return new UsuarioDAOJPA();
    }

    public static EmprestimoDAO criarEmprestimoDAO() {
        return new EmprestimoDAOJPA();
    }
}
