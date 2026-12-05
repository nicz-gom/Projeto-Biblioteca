package database;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuracao central de acesso ao banco de dados.
 *
 * <p>Os valores padrao sao os mesmos do {@code META-INF/persistence.xml}.
 * Podem ser sobrescritos sem alterar o codigo, por propriedades de sistema
 * ({@code -Ddb.url=...}, {@code -Ddb.user=...}, {@code -Ddb.password=...})
 * ou variaveis de ambiente ({@code DB_URL}, {@code DB_USER}, {@code DB_PASSWORD}).
 * Assim o DAO JDBC e o JPA sempre apontam para o mesmo banco.</p>
 */
public final class DatabaseMain {

    public static final String PERSISTENCE_UNIT = "bibliotecaPU";

    private static final String URL_PADRAO = "jdbc:mysql://localhost:3306/biblioteca"
            + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true"
            + "&serverTimezone=America/Sao_Paulo";
    private static final String USUARIO_PADRAO = "root";
    private static final String SENHA_PADRAO = "root";

    private DatabaseMain() {
    }

    public static String getUrl() {
        return ler("db.url", "DB_URL", URL_PADRAO);
    }

    public static String getUsuario() {
        return ler("db.user", "DB_USER", USUARIO_PADRAO);
    }

    public static String getSenha() {
        return ler("db.password", "DB_PASSWORD", SENHA_PADRAO);
    }

    /**
     * Propriedades que devem sobrescrever o persistence.xml. So inclui o que
     * foi configurado explicitamente; o resto vem do proprio persistence.xml.
     */
    public static Map<String, Object> sobrescritasJPA() {
        Map<String, Object> props = new HashMap<>();
        copiarSeDefinido(props, "db.url", "DB_URL", "jakarta.persistence.jdbc.url");
        copiarSeDefinido(props, "db.user", "DB_USER", "jakarta.persistence.jdbc.user");
        copiarSeDefinido(props, "db.password", "DB_PASSWORD", "jakarta.persistence.jdbc.password");
        return props;
    }

    private static void copiarSeDefinido(Map<String, Object> destino, String propriedade,
            String variavel, String chaveJPA) {
        String valor = ler(propriedade, variavel, null);
        if (valor != null) {
            destino.put(chaveJPA, valor);
        }
    }

    private static String ler(String propriedade, String variavel, String padrao) {
        String valor = System.getProperty(propriedade);
        if (valor == null) {
            valor = System.getenv(variavel);
        }
        return valor != null ? valor : padrao;
    }
}
