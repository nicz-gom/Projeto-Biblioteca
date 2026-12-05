package modules.livro.dao;

import database.DAOException;
import factory.FactoryConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modules.livro.model.Livro;

/**
 * Implementacao com JDBC puro (mantida para comparacao com o JPA).
 *
 * <p>Repare que aqui tudo e manual: o SQL, a abertura/fechamento da conexao,
 * o preenchimento dos parametros um a um e a conversao de cada linha do
 * {@link ResultSet} em objeto {@link Livro}.</p>
 */
public class LivroDAOJDBC implements LivroDAO {

    private static final String COLUNAS = "id, titulo, autor, isbn, editora, ano_publicacao,"
            + " quantidade_total, quantidade_disponivel";

    @Override
    public void salvar(Livro livro) {
        String sql = "INSERT INTO livro (titulo, autor, isbn, editora, ano_publicacao,"
                + " quantidade_total, quantidade_disponivel) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = FactoryConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherParametros(ps, livro);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    livro.setId(chaves.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao cadastrar livro", e);
        }
    }

    @Override
    public void atualizar(Livro livro) {
        String sql = "UPDATE livro SET titulo = ?, autor = ?, isbn = ?, editora = ?, ano_publicacao = ?,"
                + " quantidade_total = ?, quantidade_disponivel = ? WHERE id = ?";
        try (Connection conn = FactoryConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            preencherParametros(ps, livro);
            ps.setLong(8, livro.getId());
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Livro de ID " + livro.getId() + " nao encontrado.");
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar livro", e);
        }
    }

    @Override
    public void excluir(Long id) {
        try (Connection conn = FactoryConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("DELETE FROM livro WHERE id = ?")) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Livro de ID " + id + " nao encontrado.");
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir livro", e);
        }
    }

    @Override
    public Livro buscarPorId(Long id) {
        List<Livro> lista = consultar("SELECT " + COLUNAS + " FROM livro WHERE id = ?", id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public List<Livro> listarTodos() {
        return consultar("SELECT " + COLUNAS + " FROM livro ORDER BY titulo");
    }

    @Override
    public List<Livro> buscarPorTitulo(String trecho) {
        return consultar("SELECT " + COLUNAS + " FROM livro WHERE LOWER(titulo) LIKE ? ORDER BY titulo",
                "%" + trecho.toLowerCase() + "%");
    }

    @Override
    public List<Livro> buscarPorAutor(String trecho) {
        return consultar("SELECT " + COLUNAS + " FROM livro WHERE LOWER(autor) LIKE ? ORDER BY autor, titulo",
                "%" + trecho.toLowerCase() + "%");
    }

    @Override
    public List<Livro> listarDisponiveis() {
        return consultar("SELECT " + COLUNAS + " FROM livro WHERE quantidade_disponivel > 0 ORDER BY titulo");
    }

    @Override
    public long contar() {
        try (Connection conn = FactoryConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM livro");
                ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new DAOException("Erro ao contar livros", e);
        }
    }

    private List<Livro> consultar(String sql, Object... parametros) {
        try (Connection conn = FactoryConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            List<Livro> livros = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    livros.add(mapear(rs));
                }
            }
            return livros;
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar livros", e);
        }
    }

    /** Mapeamento objeto-relacional feito "a mao": coluna por coluna. */
    private Livro mapear(ResultSet rs) throws SQLException {
        Livro livro = new Livro();
        livro.setId(rs.getLong("id"));
        livro.setTitulo(rs.getString("titulo"));
        livro.setAutor(rs.getString("autor"));
        livro.setIsbn(rs.getString("isbn"));
        livro.setEditora(rs.getString("editora"));
        int ano = rs.getInt("ano_publicacao");
        livro.setAnoPublicacao(rs.wasNull() ? null : ano);
        livro.setQuantidadeTotal(rs.getInt("quantidade_total"));
        livro.setQuantidadeDisponivel(rs.getInt("quantidade_disponivel"));
        return livro;
    }

    private void preencherParametros(PreparedStatement ps, Livro livro) throws SQLException {
        ps.setString(1, livro.getTitulo());
        ps.setString(2, livro.getAutor());
        ps.setString(3, livro.getIsbn());
        ps.setString(4, livro.getEditora());
        if (livro.getAnoPublicacao() == null) {
            ps.setNull(5, Types.INTEGER);
        } else {
            ps.setInt(5, livro.getAnoPublicacao());
        }
        ps.setInt(6, livro.getQuantidadeTotal());
        ps.setInt(7, livro.getQuantidadeDisponivel());
    }
}
