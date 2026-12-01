package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;

/** Mensagens de erro, informação e confirmação ao usuário. */
public final class Alerta {
    private Alerta() {}

    public static void erro(String mensagem) { mostrar(Alert.AlertType.ERROR, "Erro", mensagem); }

    public static void info(String mensagem) { mostrar(Alert.AlertType.INFORMATION, "Informação", mensagem); }

    public static boolean confirmar(String mensagem) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        a.setTitle("Confirmação");
        Estilo.aplicar(a.getDialogPane());
        a.setHeaderText(null);
        a.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        Estilo.aplicar(a.getDialogPane());
        a.setHeaderText(null);
        a.setContentText(mensagem);
        a.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        a.showAndWait();
    }
}
