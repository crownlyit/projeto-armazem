package controller;

import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;

/** Utilitários de leitura de campos e de montagem de colunas (sem regra de negócio). */
final class Leitor {
    private Leitor() {}

    static double decimal(TextField campo, String nome) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nome + " inválido: informe um número.");
        }
    }

    static int inteiro(TextField campo, String nome) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nome + " inválido: informe um número inteiro.");
        }
    }

    static String moeda(double valor) { return String.format("R$ %.2f", valor); }

    static <T> TableColumn<T, String> coluna(String titulo, Function<T, String> extrator, double largura) {
        TableColumn<T, String> coluna = new TableColumn<>(titulo);
        coluna.setCellValueFactory(c -> new SimpleStringProperty(extrator.apply(c.getValue())));
        coluna.setPrefWidth(largura);
        return coluna;
    }
}
