package controller;

import javafx.scene.Scene;
import javafx.scene.control.DialogPane;

/** Aplica a folha de estilo (resources/estilo.css) nas janelas e nos diálogos. */
final class Estilo {
    private static final String CSS = carregar();

    private Estilo() {}

    private static String carregar() {
        java.net.URL url = Estilo.class.getResource("/estilo.css");
        return url == null ? null : url.toExternalForm();
    }

    static void aplicar(Scene cena) {
        if (CSS != null) cena.getStylesheets().add(CSS);
    }

    static void aplicar(DialogPane painel) {
        if (CSS != null) painel.getStylesheets().add(CSS);
    }
}
