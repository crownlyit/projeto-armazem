package controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Cliente;
import model.GerenteArmazem;
import model.Usuario;

/** Tela de login e cadastro de usuário. */
public class LoginController {
    private final Navegador nav;
    private final TabPane abas = new TabPane();
    private final StackPane raiz = new StackPane();

    public LoginController(Navegador nav) {
        this.nav = nav;
        Tab entrar = new Tab("Entrar", construirLogin());
        Tab cadastrar = new Tab("Cadastrar", construirCadastro());
        entrar.setClosable(false);
        cadastrar.setClosable(false);
        abas.getTabs().addAll(entrar, cadastrar);

        Label titulo = new Label("Sistema de Armazém");
        titulo.getStyleClass().add("titulo-login");
        Label subtitulo = new Label("Gestão de estoque e pedidos");
        subtitulo.getStyleClass().add("texto-suave");

        VBox cartao = new VBox(6, titulo, subtitulo, abas);
        cartao.getStyleClass().add("card");
        cartao.setAlignment(Pos.TOP_CENTER);
        cartao.setMaxSize(400, Region.USE_PREF_SIZE);
        cartao.setPadding(new Insets(26));

        raiz.getStyleClass().add("fundo-login");
        raiz.setPadding(new Insets(24));
        raiz.getChildren().add(cartao);
    }

    public Parent getRaiz() { return raiz; }

    private Parent construirLogin() {
        TextField tfEmail = new TextField();
        tfEmail.setPromptText("E-mail");
        PasswordField pfSenha = new PasswordField();
        pfSenha.setPromptText("Senha");
        Button btnEntrar = new Button("Entrar");
        btnEntrar.getStyleClass().add("botao-primario");
        btnEntrar.setMaxWidth(Double.MAX_VALUE);
        btnEntrar.setOnAction(e -> entrar(tfEmail.getText(), pfSenha.getText()));

        VBox caixa = new VBox(12, new Label("Acesse a sua conta"), tfEmail, pfSenha, btnEntrar);
        caixa.setPadding(new Insets(18, 4, 6, 4));
        return caixa;
    }

    private Parent construirCadastro() {
        TextField tfNome = new TextField();
        tfNome.setPromptText("Nome (mín. 3 caracteres)");
        TextField tfEmail = new TextField();
        tfEmail.setPromptText("E-mail");
        PasswordField pfSenha = new PasswordField();
        pfSenha.setPromptText("Senha (mín. 6 caracteres)");
        ComboBox<String> cbPerfil = new ComboBox<>();
        cbPerfil.getItems().addAll("Cliente", "Gerente do Armazém");
        cbPerfil.setValue("Cliente");
        cbPerfil.setMaxWidth(Double.MAX_VALUE);
        Button btnCadastrar = new Button("Cadastrar");
        btnCadastrar.getStyleClass().add("botao-primario");
        btnCadastrar.setMaxWidth(Double.MAX_VALUE);

        btnCadastrar.setOnAction(e -> {
            try {
                Usuario u = "Cliente".equals(cbPerfil.getValue())
                        ? new Cliente(tfNome.getText(), tfEmail.getText(), pfSenha.getText())
                        : new GerenteArmazem(tfNome.getText(), tfEmail.getText(), pfSenha.getText());
                nav.getSistema().cadastrarUsuario(u);
                nav.salvar();
                Alerta.info("Cadastro realizado! Agora é só entrar.");
                tfNome.clear();
                tfEmail.clear();
                pfSenha.clear();
                abas.getSelectionModel().select(0);
            } catch (IllegalArgumentException ex) {
                Alerta.erro(ex.getMessage());
            }
        });

        VBox caixa = new VBox(12, new Label("Crie a sua conta"), tfNome, tfEmail, pfSenha, cbPerfil, btnCadastrar);
        caixa.setPadding(new Insets(18, 4, 6, 4));
        return caixa;
    }

    private void entrar(String email, String senha) {
        Usuario u = nav.getSistema().autenticar(email, senha);
        if (u == null) {
            Alerta.erro("E-mail ou senha incorretos.");
        } else if (u instanceof GerenteArmazem) {   // downcast: cada perfil abre a sua própria tela
            nav.mostrarGerente((GerenteArmazem) u);
        } else if (u instanceof Cliente) {
            nav.mostrarCliente((Cliente) u);
        }
    }
}
