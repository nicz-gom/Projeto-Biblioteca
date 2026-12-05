package factory;

/** Tecnologia usada para persistir os livros. */
public enum TipoPersistencia {
    JDBC("JDBC"),
    JPA("JPA/Hibernate");

    private final String descricao;

    TipoPersistencia(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
