package util;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;

/**
 * Conferencias dos campos dos formularios. O controller chama estes metodos
 * e monta a lista de erros para mostrar ao usuario.
 */
public class Validacao {

    // tira espacos das pontas; null vira texto vazio
    public static String limpar(String texto) {
        return texto == null ? "" : texto.trim();
    }

    // campo opcional vazio vai para o banco como null
    public static String nuloSeVazio(String texto) {
        String t = limpar(texto);
        return t.isEmpty() ? null : t;
    }

    public static String soDigitos(String texto) {
        return limpar(texto).replaceAll("\\D", "");
    }

    // numero vindo de um campo; texto invalido vira 0
    public static int inteiro(String texto) {
        try {
            return Integer.parseInt(limpar(texto));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // confere os dois digitos verificadores do CPF
    public static boolean cpfValido(String cpf) {
        if (cpf.length() != 11 || cpf.chars().distinct().count() == 1) {
            return false;
        }
        return digito(cpf, 9) == cpf.charAt(9) - '0' && digito(cpf, 10) == cpf.charAt(10) - '0';
    }

    private static int digito(String cpf, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            soma += (cpf.charAt(i) - '0') * (quantidade + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    // aceita 2026-11-15 (formato do campo de data). Devolve null se for invalida
    public static LocalDate data(String texto) {
        try {
            return LocalDate.parse(limpar(texto));
        } catch (DateTimeException e) {
            return null;
        }
    }

    // aceita 150, 150,50 ou 1.234,50. Devolve null se for invalido ou nao couber no banco (ate 9999,99)
    public static BigDecimal dinheiro(String texto) {
        String t = limpar(texto).replace("R$", "").replace(" ", "");
        if (t.isEmpty()) {
            return null;
        }
        if (t.contains(",")) {
            t = t.replace(".", "").replace(",", ".");
        }
        try {
            BigDecimal valor = new BigDecimal(t);
            if (valor.scale() > 2 || valor.signum() < 0 || valor.compareTo(new BigDecimal("9999.99")) > 0) {
                return null;
            }
            return valor.setScale(2);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // codigo CID-10 sem o ponto, como cabe no banco (4 caracteres): M54 ou M545
    public static boolean cidValido(String codigo) {
        return codigo.matches("[A-Z][0-9]{2}[0-9A-Z]?");
    }
}
