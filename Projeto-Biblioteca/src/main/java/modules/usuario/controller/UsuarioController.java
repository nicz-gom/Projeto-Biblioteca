package modules.usuario.controller;

import static util.Conversor.obrigatorio;
import static util.Conversor.textoOuNulo;

import database.DAOException;
import java.util.List;
import modules.emprestimo.dao.EmprestimoDAO;
import modules.usuario.dao.UsuarioDAO;
import modules.usuario.model.Usuario;

/** Controller de usuarios (responsaveis pelos emprestimos). */
public class UsuarioController {

    private final UsuarioDAO usuarioDAO;
    private final EmprestimoDAO emprestimoDAO;

    public UsuarioController(UsuarioDAO usuarioDAO, EmprestimoDAO emprestimoDAO) {
        this.usuarioDAO = usuarioDAO;
        this.emprestimoDAO = emprestimoDAO;
    }

    public Usuario cadastrar(String nome, String email, String telefone) {
        Usuario usuario = new Usuario(obrigatorio(nome, "Nome"), validarEmail(email), textoOuNulo(telefone));
        usuarioDAO.salvar(usuario);
        return usuario;
    }

    public Usuario atualizar(Long id, String nome, String email, String telefone) {
        if (id == null) {
            throw new IllegalArgumentException("Selecione um usuário para atualizar.");
        }
        Usuario usuario = usuarioDAO.buscarPorId(id);
        if (usuario == null) {
            throw new DAOException("Usuário de ID " + id + " não encontrado.");
        }
        usuario.setNome(obrigatorio(nome, "Nome"));
        usuario.setEmail(validarEmail(email));
        usuario.setTelefone(textoOuNulo(telefone));
        usuarioDAO.atualizar(usuario);
        return usuario;
    }

    public void excluir(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Selecione um usuário para excluir.");
        }
        if (emprestimoDAO.contarPorUsuario(id) > 0) {
            throw new IllegalStateException("Este usuário possui empréstimos registrados e não pode ser excluído.");
        }
        usuarioDAO.excluir(id);
    }

    public List<Usuario> listarTodos() {
        return usuarioDAO.listarTodos();
    }

    public List<Usuario> pesquisarPorNome(String nome) {
        return usuarioDAO.buscarPorNome(nome == null ? "" : nome.trim());
    }

    private String validarEmail(String email) {
        String valor = obrigatorio(email, "E-mail").toLowerCase();
        if (!valor.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("E-mail inválido.");
        }
        return valor;
    }
}
