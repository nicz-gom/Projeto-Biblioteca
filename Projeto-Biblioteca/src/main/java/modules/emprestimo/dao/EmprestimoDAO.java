package modules.emprestimo.dao;

import java.time.LocalDate;
import java.util.List;
import modules.emprestimo.model.Emprestimo;
import modules.emprestimo.model.SituacaoEmprestimo;

/** Contrato de persistencia de emprestimos. */
public interface EmprestimoDAO {

    /**
     * Registra o emprestimo e retira um exemplar do acervo, na mesma transacao.
     *
     * @throws IllegalStateException se nao houver exemplar disponivel
     */
    Emprestimo registrarEmprestimo(Long livroId, Long usuarioId, LocalDate dataEmprestimo,
            LocalDate dataPrevistaDevolucao);

    /** Registra a devolucao e devolve o exemplar ao acervo, na mesma transacao. */
    Emprestimo registrarDevolucao(Long emprestimoId, LocalDate dataDevolucao);

    Emprestimo buscarPorId(Long id);

    List<Emprestimo> listarTodos();

    List<Emprestimo> listarPorSituacao(SituacaoEmprestimo situacao);

    /** Emprestimos ativos ou atrasados. */
    List<Emprestimo> listarEmAberto();

    List<Emprestimo> listarPorUsuario(Long usuarioId);

    /** Marca como ATRASADO os emprestimos ativos vencidos. @return quantidade alterada */
    int atualizarAtrasados(LocalDate hoje);

    long contarPorLivro(Long livroId);

    long contarPorUsuario(Long usuarioId);
}
