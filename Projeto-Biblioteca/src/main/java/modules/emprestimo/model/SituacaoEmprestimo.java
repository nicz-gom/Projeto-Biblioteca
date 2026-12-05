package modules.emprestimo.model;

/** Situacao de um emprestimo. Gravada como texto (EnumType.STRING). */
public enum SituacaoEmprestimo {
    ATIVO("Ativo"),
    ATRASADO("Atrasado"),
    DEVOLVIDO("Devolvido");

    private final String descricao;

    SituacaoEmprestimo(String descricao) {
        this.descricao = descricao;
    }

    public boolean emAberto() {
        return this != DEVOLVIDO;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
