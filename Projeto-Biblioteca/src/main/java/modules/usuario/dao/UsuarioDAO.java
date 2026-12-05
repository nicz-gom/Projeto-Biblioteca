package modules.usuario.dao;

import java.util.List;
import modules.usuario.model.Usuario;

/** Contrato de persistencia de usuarios. */
public interface UsuarioDAO {

    void salvar(Usuario usuario);

    void atualizar(Usuario usuario);

    void excluir(Long id);

    Usuario buscarPorId(Long id);

    List<Usuario> listarTodos();

    List<Usuario> buscarPorNome(String trecho);
}
