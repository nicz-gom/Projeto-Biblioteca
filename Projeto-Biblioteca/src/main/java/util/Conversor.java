package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Conversoes de texto digitado na tela para tipos Java (usado pelos controllers). */
public final class Conversor {

    public static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Conversor() {
    }

    /** Texto aparado ou {@code null} se vazio. */
    public static String textoOuNulo(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    public static String obrigatorio(String valor, String campo) {
        String texto = textoOuNulo(valor);
        if (texto == null) {
            throw new IllegalArgumentException("O campo \"" + campo + "\" é obrigatório.");
        }
        return texto;
    }

    public static Integer inteiroOuNulo(String valor, String campo) {
        String texto = textoOuNulo(valor);
        if (texto == null) {
            return null;
        }
        try {
            return Integer.valueOf(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O campo \"" + campo + "\" deve ser um número inteiro.");
        }
    }

    public static Long longObrigatorio(String valor, String campo) {
        try {
            return Long.valueOf(obrigatorio(valor, campo));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O campo \"" + campo + "\" deve ser um número inteiro.");
        }
    }

    public static LocalDate data(String valor, String campo) {
        try {
            return LocalDate.parse(obrigatorio(valor, campo), FORMATO_DATA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("O campo \"" + campo + "\" deve estar no formato dd/mm/aaaa.");
        }
    }

    public static String formatar(LocalDate data) {
        return data == null ? "" : FORMATO_DATA.format(data);
    }
}
