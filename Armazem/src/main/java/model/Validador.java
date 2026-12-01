package model;

import java.time.LocalDate;

/** Validações da RN01 centralizadas. Valor inválido lança exceção e, por isso, nunca altera o atributo. */
public final class Validador {
    private Validador() {}

    public static String texto(String v, int minimo, String campo) {
        if (v == null || v.trim().length() < minimo)
            throw new IllegalArgumentException(campo + " deve ter no mínimo " + minimo + " caracteres.");
        return v.trim();
    }

    public static String nome(String v, String campo) { return texto(v, 3, campo); }

    public static double maiorQueZero(double v, String campo) {
        if (!(v > 0)) throw new IllegalArgumentException(campo + " deve ser maior que zero.");
        return v;
    }

    public static int maiorQueZero(int v, String campo) {
        if (v <= 0) throw new IllegalArgumentException(campo + " deve ser maior que zero.");
        return v;
    }

    public static int naoNegativo(int v, String campo) {
        if (v < 0) throw new IllegalArgumentException(campo + " não pode ser negativo.");
        return v;
    }

    public static String email(String v) {
        if (v == null || !v.contains("@")) throw new IllegalArgumentException("E-mail inválido: deve conter '@'.");
        return v.trim();
    }

    public static String senha(String v) {
        if (v == null || v.length() < 6) throw new IllegalArgumentException("A senha deve ter no mínimo 6 caracteres.");
        return v;
    }

    public static int voltagem(int v) {
        if (v != 110 && v != 220) throw new IllegalArgumentException("Voltagem deve ser 110 ou 220.");
        return v;
    }

    public static int garantia(int meses) {
        if (meses < 0 || meses > 60) throw new IllegalArgumentException("Garantia deve estar entre 0 e 60 meses.");
        return meses;
    }

    public static LocalDate validadeNaoPassada(LocalDate v) {
        if (v == null) throw new IllegalArgumentException("Informe a data de validade.");
        if (v.isBefore(LocalDate.now())) throw new IllegalArgumentException("A data de validade não pode estar no passado.");
        return v;
    }
}
