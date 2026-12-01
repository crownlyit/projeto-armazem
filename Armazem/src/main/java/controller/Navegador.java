package controller;

import java.io.IOException;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Cliente;
import model.GerenteArmazem;
import model.Sistema;

/** Troca de telas e acesso ao Sistema (dados) compartilhado entre os controllers. */
public class Navegador {
    private final Stage stage;
    private final Sistema sistema;

    public Navegador(Stage stage, Sistema sistema) {
        this.stage = stage;
        this.sistema = sistema;
    }

    public Sistema getSistema() { return sistema; }

    /** Grava os dados em arquivo (RN10). Mostra um Alert se falhar. */
    public boolean salvar() {
        try {
            sistema.salvar(Sistema.ARQUIVO_PADRAO);
            return true;
        } catch (IOException e) {
            Alerta.erro("Não foi possível salvar os dados: " + e.getMessage());
            return false;
        }
    }

    public void mostrarLogin() { mostrar(new LoginController(this).getRaiz(), "Sistema de Armazém - Entrar", 520, 640); }

    public void mostrarGerente(GerenteArmazem g) {
        mostrar(new GerenteController(this, g).getRaiz(), "Gerente do Armazém - " + g.getNome(), 1280, 760);
    }

    public void mostrarCliente(Cliente c) {
        mostrar(new ClienteController(this, c).getRaiz(), "Cliente - " + c.getNome(), 1150, 740);
    }

    private void mostrar(Parent raiz, String titulo, double largura, double altura) {
        if (stage.getScene() == null) {
            Scene cena = new Scene(raiz, largura, altura);
            Estilo.aplicar(cena);
            stage.setScene(cena);
        } else {
            stage.getScene().setRoot(raiz);
            stage.setWidth(largura);
            stage.setHeight(altura);
        }
        stage.setTitle(titulo);
        stage.centerOnScreen();
    }
}
