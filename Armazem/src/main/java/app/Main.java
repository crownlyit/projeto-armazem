package app;

import controller.Alerta;
import controller.Navegador;
import javafx.application.Application;
import javafx.stage.Stage;
import model.Sistema;

public class Main extends Application {
    private Navegador nav;

    @Override
    public void start(Stage stage) {
        Sistema sistema;
        try {
            sistema = Sistema.carregar(Sistema.ARQUIVO_PADRAO);
        } catch (Exception e) {
            Alerta.erro("Não foi possível carregar os dados salvos: " + e.getMessage());
            sistema = new Sistema();
        }
        nav = new Navegador(stage, sistema);
        nav.mostrarLogin();
        stage.show();
    }

    @Override
    public void stop() {
        if (nav != null) nav.salvar();
    }

    public static void main(String[] args) { launch(args); }
}
