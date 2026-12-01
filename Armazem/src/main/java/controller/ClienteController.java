package controller;

import java.time.format.DateTimeFormatter;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.*;

/** Tela do Cliente: armazéns, produtos, pedido, total e tempo de espera. Só delega ao modelo. */
public class ClienteController {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Navegador nav;
    private final Cliente cliente;
    private final BorderPane raiz = new BorderPane();

    private final ListView<Armazem> lvArmazens = new ListView<>();
    private final TableView<Produto> tabelaProdutos = new TableView<>();
    private final TableView<ItemPedido> tabelaPedido = new TableView<>();
    private final TextField tfQuantidade = new TextField("1");
    private final Label lblArmazem = new Label("Selecione um armazém ao lado.");
    private final Label lblDetalhes = new Label();
    private final Label lblTotal = new Label("Total: R$ 0,00");
    private final Label lblTempo = new Label("Tempo estimado de espera: 0 min");

    private Armazem armazem;
    private Pedido pedido;
    private boolean ignorandoSelecao;

    public ClienteController(Navegador nav, Cliente cliente) {
        this.nav = nav;
        this.cliente = cliente;
        montarTela();
    }

    public Parent getRaiz() { return raiz; }

    private void montarTela() {
        raiz.getStyleClass().add("fundo");

        // ---- topo
        Label titulo = new Label("Cliente: " + cliente.getNome());
        titulo.getStyleClass().add("titulo-barra");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        Button btnSair = new Button("Sair");
        btnSair.getStyleClass().add("botao-sair");
        btnSair.setOnAction(e -> nav.mostrarLogin());
        HBox topo = new HBox(10, titulo, espaco, btnSair);
        topo.getStyleClass().add("barra-topo");
        topo.setAlignment(Pos.CENTER_LEFT);
        raiz.setTop(topo);

        // ---- esquerda: armazéns
        lvArmazens.setItems(FXCollections.observableArrayList(nav.getSistema().listarArmazens()));
        lvArmazens.setPlaceholder(new Label("Nenhum armazém cadastrado."));
        lvArmazens.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (ignorandoSelecao || novo == null) return;
            if (pedido != null && !pedido.getItens().isEmpty()
                    && !Alerta.confirmar("Trocar de armazém descarta o pedido atual. Continuar?")) {
                ignorandoSelecao = true;
                lvArmazens.getSelectionModel().select(antigo);
                ignorandoSelecao = false;
                return;
            }
            selecionarArmazem(novo);
        });
        Label tituloArmazens = new Label("Armazéns");
        tituloArmazens.getStyleClass().add("titulo-secao");
        VBox esquerda = new VBox(10, tituloArmazens, lvArmazens);
        esquerda.getStyleClass().add("card");
        esquerda.setPrefWidth(250);
        esquerda.setMinWidth(250);
        VBox.setVgrow(lvArmazens, Priority.ALWAYS);
        BorderPane.setMargin(esquerda, new Insets(16, 0, 16, 16));
        raiz.setLeft(esquerda);

        // ---- centro: produtos + pedido
        configurarTabelaProdutos();
        configurarTabelaPedido();
        tabelaProdutos.setPrefHeight(240);
        tabelaPedido.setPrefHeight(180);
        lblDetalhes.setWrapText(true);
        lblDetalhes.getStyleClass().add("texto-suave");

        Button btnAdicionar = new Button("Adicionar ao pedido");
        btnAdicionar.getStyleClass().add("botao-primario");
        btnAdicionar.setOnAction(e -> adicionarItem());
        tfQuantidade.setPrefWidth(80);
        HBox linhaAdicionar = new HBox(10, new Label("Quantidade:"), tfQuantidade, btnAdicionar);
        linhaAdicionar.setAlignment(Pos.CENTER_LEFT);

        lblArmazem.getStyleClass().add("titulo-secao");
        VBox cartaoProdutos = new VBox(10, lblArmazem, tabelaProdutos, lblDetalhes, linhaAdicionar);
        cartaoProdutos.getStyleClass().add("card");
        VBox.setVgrow(tabelaProdutos, Priority.ALWAYS);

        Button btnRemoverItem = new Button("Remover item selecionado");
        btnRemoverItem.getStyleClass().add("botao-perigo");
        btnRemoverItem.setOnAction(e -> removerItem());
        Button btnFinalizar = new Button("Finalizar pedido");
        btnFinalizar.getStyleClass().add("botao-sucesso");
        btnFinalizar.setOnAction(e -> finalizar());
        lblTotal.getStyleClass().add("total");
        lblTempo.getStyleClass().add("texto-suave");
        VBox totais = new VBox(2, lblTotal, lblTempo);
        totais.setAlignment(Pos.CENTER_RIGHT);
        Region espacoPedido = new Region();
        HBox.setHgrow(espacoPedido, Priority.ALWAYS);
        HBox linhaPedido = new HBox(14, btnRemoverItem, espacoPedido, totais, btnFinalizar);
        linhaPedido.setAlignment(Pos.CENTER);

        Label tituloPedido = new Label("Seu pedido");
        tituloPedido.getStyleClass().add("titulo-secao");
        VBox cartaoPedido = new VBox(10, tituloPedido, tabelaPedido, linhaPedido);
        cartaoPedido.getStyleClass().add("card");
        VBox.setVgrow(tabelaPedido, Priority.ALWAYS);

        VBox centro = new VBox(14, cartaoProdutos, cartaoPedido);
        centro.setPadding(new Insets(16));
        VBox.setVgrow(cartaoProdutos, Priority.ALWAYS);
        VBox.setVgrow(cartaoPedido, Priority.ALWAYS);
        raiz.setCenter(centro);
    }

    private void configurarTabelaProdutos() {
        tabelaProdutos.getColumns().add(Leitor.<Produto>coluna("Nome", Produto::getNome, 200));
        tabelaProdutos.getColumns().add(Leitor.<Produto>coluna("Tipo", Produto::getTipo, 100));
        tabelaProdutos.getColumns().add(Leitor.<Produto>coluna("Preço", p -> Leitor.moeda(p.getPrecoUnitario()), 100));
        tabelaProdutos.getColumns().add(Leitor.<Produto>coluna("Estoque", p -> String.valueOf(p.getQuantidadeEstoque()), 80));
        tabelaProdutos.getColumns().add(Leitor.<Produto>coluna("Validade", this::textoValidade, 100));
        tabelaProdutos.setPlaceholder(new Label("Nenhum produto disponível."));
        // Detalhes completos via polimorfismo (exibirDetalhes sobrescrito em cada tipo)
        tabelaProdutos.getSelectionModel().selectedItemProperty().addListener((obs, antigo, p) ->
                lblDetalhes.setText(p == null ? "" : p.exibirDetalhes()));
    }

    private void configurarTabelaPedido() {
        tabelaPedido.getColumns().add(Leitor.<ItemPedido>coluna("Produto", i -> i.getProduto().getNome(), 200));
        tabelaPedido.getColumns().add(Leitor.<ItemPedido>coluna("Qtd.", i -> String.valueOf(i.getQuantidade()), 60));
        tabelaPedido.getColumns().add(Leitor.<ItemPedido>coluna("Preço un.", i -> Leitor.moeda(i.getProduto().getPrecoUnitario()), 90));
        tabelaPedido.getColumns().add(Leitor.<ItemPedido>coluna("Manuseio un.", i -> Leitor.moeda(i.getProduto().calcularTaxaManuseio()), 100));
        tabelaPedido.getColumns().add(Leitor.<ItemPedido>coluna("Embalagem un.", i -> Leitor.moeda(i.getTaxaEmbalagemUnitaria()), 110));
        tabelaPedido.getColumns().add(Leitor.<ItemPedido>coluna("Valor do item", i -> Leitor.moeda(i.calcularValor()), 110));
        tabelaPedido.setPlaceholder(new Label("Pedido vazio."));
    }

    private String textoValidade(Produto p) {
        if (p instanceof ProdutoPerecivel) { // recurso exclusivo de perecíveis
            return ((ProdutoPerecivel) p).getDataValidade().format(DATA);
        }
        return "—";
    }

    // ------------------------------------------------------------ ações
    private void selecionarArmazem(Armazem a) {
        armazem = a;
        pedido = new Pedido(cliente, a);
        lblArmazem.setText("Armazém: " + a.getNome() + " — " + a.getEndereco());
        atualizarProdutos();
        atualizarPedido();
    }

    private void adicionarItem() {
        if (pedido == null) {
            Alerta.erro("Selecione um armazém primeiro.");
            return;
        }
        Produto p = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (p == null) {
            Alerta.erro("Selecione um produto na lista.");
            return;
        }
        try {
            pedido.adicionarItem(p, Leitor.inteiro(tfQuantidade, "Quantidade"));
            atualizarPedido();
        } catch (IllegalArgumentException | IllegalStateException e) {
            Alerta.erro(e.getMessage());
        }
    }

    private void removerItem() {
        ItemPedido item = tabelaPedido.getSelectionModel().getSelectedItem();
        if (pedido == null || item == null) {
            Alerta.erro("Selecione um item do pedido.");
            return;
        }
        pedido.removerItem(item.getProduto());
        atualizarPedido();
    }

    private void finalizar() {
        if (pedido == null) {
            Alerta.erro("Selecione um armazém primeiro.");
            return;
        }
        if (pedido.getItens().isEmpty()) {
            Alerta.erro("Adicione pelo menos um item ao pedido.");
            return;
        }
        double total = pedido.calcularTotal();
        int tempo = pedido.calcularTempoEspera();
        if (!Alerta.confirmar(String.format("Finalizar o pedido?\nTotal: %s\nTempo estimado de espera: %d min",
                Leitor.moeda(total), tempo))) {
            return;
        }
        try {
            pedido.finalizar();
            nav.getSistema().registrarPedido(pedido);
            nav.salvar();
            StringBuilder msg = new StringBuilder(String.format(
                    "Pedido finalizado!\nTotal: %s\nTempo estimado de espera: %d minutos", Leitor.moeda(total), tempo));
            for (String instrucao : pedido.getInstrucoesManuseio()) msg.append("\n• ").append(instrucao);
            Alerta.info(msg.toString());
            selecionarArmazem(armazem); // começa um novo pedido com o estoque já atualizado
        } catch (IllegalArgumentException | IllegalStateException e) {
            Alerta.erro(e.getMessage());
        }
    }

    // ------------------------------------------------------------ atualização da tela
    private void atualizarProdutos() {
        tabelaProdutos.setItems(FXCollections.observableArrayList(armazem.listarProdutosDisponiveis()));
        tabelaProdutos.refresh();
    }

    private void atualizarPedido() {
        tabelaPedido.setItems(FXCollections.observableArrayList(pedido.getItens()));
        tabelaPedido.refresh();
        lblTotal.setText("Total: " + Leitor.moeda(pedido.calcularTotal()));
        lblTempo.setText("Tempo estimado de espera: " + pedido.calcularTempoEspera() + " min");
    }
}
