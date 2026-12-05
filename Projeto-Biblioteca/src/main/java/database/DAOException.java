package database;

/**
 * Excecao unica da camada de persistencia. Esconde do controller/view se o
 * erro veio de uma {@code SQLException} (JDBC) ou de uma
 * {@code PersistenceException} (JPA).
 */
public class DAOException extends RuntimeException {

    public DAOException(String mensagem) {
        super(mensagem);
    }

    public DAOException(String mensagem, Throwable causa) {
        super(mensagem + causaRaiz(causa), causa);
    }

    private static String causaRaiz(Throwable causa) {
        if (causa == null) {
            return "";
        }
        Throwable raiz = causa;
        while (raiz.getCause() != null && raiz.getCause() != raiz) {
            raiz = raiz.getCause();
        }
        return raiz.getMessage() != null ? ": " + raiz.getMessage() : "";
    }
}
