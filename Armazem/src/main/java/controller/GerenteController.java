package controller;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.*;

/** Tela do Gerente: cadastro do armazém, produtos, alertas e salvamento. Só delega ao modelo. */
public class GerenteController {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Navegador nav;
    private final GerenteArmazem gerente;
    private final BorderPane raiz = new BorderPane();

    private final TableView<Produto> tabela = new TableView<>();
    private final Label lblArmazem = new Label();
    private final Label lblAlertas = new Label();

    private final ComboBox<String> cbTipo = new ComboBox<>();
    private final TextField tfNome = new TextField();
    private final TextField tfDescricao = new TextField();
    private final TextField tfPreco = new TextField();
    private final TextField tfPeso = new TextField();
    private final TextField tfQuantidade = new TextField();
    private final TextField tfMinimo = new TextField();
    private final TextField tfTempo = new TextField();
    private final TextField tfCategoria = new TextField();
    private final CheckBox ckOrganico = new CheckBox("Orgânico");
    private final DatePicker dpValidade = new DatePicker();
    private final TextField tfTemperatura = new TextField();
    private final TextField tfVolume = new TextField();
    private final CheckBox ckAlcoolica = new CheckBox("Alcoólica");
    private final ComboBox<Integer> cbVoltagem = new ComboBox<>();
    private final TextField tfGarantia = new TextField();
    private final Button btnAdicionar = new Button("Adicionar produto");
    private final Button btnSalvarEdicao = new Button("Salvar edição");

    private VBox pnPerecivel;
    private VBox pnAlimento;
    private VBox pnBebida;
    private VBox pnEletronico;

    public GerenteController(Navegador nav, GerenteArmazem gerente) {
        this.nav = nav;
        this.gerente = gerente;
        raiz.getStyleClass().add("fundo");
        raiz.setTop(barraTopo());
        if (gerente.getArmazem() == null) {
            raiz.setCenter(construirCadastroArmazem());
        } else {
            construirTelaPrincipal();
        }
    }

    public Parent getRaiz() { return raiz; }

    // ------------------------------------------------------------ cadastro do armazém
    private Parent construirCadastroArmazem() {
        TextField tfNomeArm = new TextField();
        TextField tfRua = new TextField();
        TextField tfNumero = new TextField();
        TextField tfCidade = new TextField();
        TextField tfCapacidade = new TextField();
        tfCapacidade.setPromptText("kg");

        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.setPadding(new Insets(10, 0, 10, 0));
        g.addRow(0, new Label("Nome do armazém:"), tfNomeArm);
        g.addRow(1, new Label("Rua:"), tfRua);
        g.addRow(2, new Label("Número:"), tfNumero);
        g.addRow(3, new Label("Cidade:"), tfCidade);
        g.addRow(4, new Label("Capacidade máxima (kg):"), tfCapacidade);

        Button btn = new Button("Cadastrar armazém");
        btn.getStyleClass().add("botao-primario");
        btn.setOnAction(e -> {
            try {
                double capacidade = Leitor.decimal(tfCapacidade, "Capacidade máxima");
                Armazem a = new Armazem(tfNomeArm.getText(), tfRua.getText(), tfNumero.getText(),
                        tfCidade.getText(), capacidade);
                nav.getSistema().cadastrarArmazem(a, gerente);
                nav.salvar();
                Alerta.info("Armazém cadastrado com sucesso!");
                nav.mostrarGerente(gerente); // recarrega a tela já com o armazém
            } catch (IllegalArgumentException | IllegalStateException ex) {
                Alerta.erro(ex.getMessage());
            }
        });

        Label titulo = new Label("Cadastre o seu armazém para começar");
        titulo.getStyleClass().add("titulo-secao");
        VBox caixa = new VBox(10, titulo, g, btn);
        caixa.getStyleClass().add("card");
        caixa.setMaxWidth(520);
        VBox fora = new VBox(caixa);
        fora.setAlignment(Pos.TOP_CENTER);
        fora.setPadding(new Insets(30));
        return fora;
    }

    // ------------------------------------------------------------ tela principal
    private void construirTelaPrincipal() {
        Node formulario = construirFormulario();
        configurarTabela();

        raiz.setTop(barraTopo());
        lblArmazem.getStyleClass().add("titulo-secao");
        lblAlertas.setMaxWidth(Double.MAX_VALUE);
        lblAlertas.setWrapText(true);
        VBox resumo = new VBox(10, lblArmazem, lblAlertas);
        resumo.getStyleClass().add("card");

        Button btnReabastecer = new Button("Reabastecer");
        btnReabastecer.getStyleClass().add("botao-primario");
        btnReabastecer.setOnAction(e -> reabastecer());
        Button btnRemover = new Button("Remover");
        btnRemover.getStyleClass().add("botao-perigo");
        btnRemover.setOnAction(e -> remover());
        Button btnSalvar = new Button("Salvar alterações");
        btnSalvar.getStyleClass().add("botao-sucesso");
        btnSalvar.setOnAction(e -> {
            if (nav.salvar()) Alerta.info("Alterações salvas com sucesso.");
        });
        HBox botoes = new HBox(10, btnReabastecer, btnRemover, btnSalvar);

        Label tituloTabela = new Label("Produtos do armazém");
        tituloTabela.getStyleClass().add("titulo-secao");
        VBox cartaoTabela = new VBox(10, tituloTabela, tabela, botoes);
        cartaoTabela.getStyleClass().add("card");
        VBox.setVgrow(tabela, Priority.ALWAYS);

        VBox centro = new VBox(14, resumo, cartaoTabela);
        centro.setPadding(new Insets(16));
        VBox.setVgrow(cartaoTabela, Priority.ALWAYS);
        raiz.setCenter(centro);

        ScrollPane rolagem = new ScrollPane(formulario);
        rolagem.setFitToWidth(true);
        rolagem.setPrefWidth(420);
        BorderPane.setMargin(rolagem, new Insets(16, 16, 16, 0));
        raiz.setRight(rolagem);

        atualizar();
    }

    private HBox barraTopo() {
        Label titulo = new Label("Gerente: " + gerente.getNome());
        titulo.getStyleClass().add("titulo-barra");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        Button btnSair = new Button("Sair");
        btnSair.getStyleClass().add("botao-sair");
        btnSair.setOnAction(e -> {
            nav.salvar();
            nav.mostrarLogin();
        });
        HBox barra = new HBox(10, titulo, espaco, btnSair);
        barra.getStyleClass().add("barra-topo");
        barra.setAlignment(Pos.CENTER_LEFT);
        return barra;
    }

    private void configurarTabela() {
        tabela.getColumns().add(Leitor.<Produto>coluna("Cód.", p -> String.valueOf(p.getCodigo()), 50));
        tabela.getColumns().add(Leitor.<Produto>coluna("Nome", Produto::getNome, 160));
        tabela.getColumns().add(Leitor.<Produto>coluna("Tipo", Produto::getTipo, 85));
        tabela.getColumns().add(Leitor.<Produto>coluna("Preço", p -> Leitor.moeda(p.getPrecoUnitario()), 85));
        tabela.getColumns().add(Leitor.<Produto>coluna("Peso (kg)", p -> String.format("%.2f", p.getPeso()), 75));
        tabela.getColumns().add(Leitor.<Produto>coluna("Estoque", p -> String.valueOf(p.getQuantidadeEstoque()), 65));
        tabela.getColumns().add(Leitor.<Produto>coluna("Mín.", p -> String.valueOf(p.getEstoqueMinimo()), 50));
        tabela.getColumns().add(Leitor.<Produto>coluna("Validade", this::textoValidade, 90));
        tabela.getColumns().add(Leitor.<Produto>coluna("Situação", this::textoSituacao, 120));

        // Destaque visual dos alertas (RN04): vermelho = vencido, amarelo = estoque baixo
        tabela.setRowFactory(tv -> new TableRow<Produto>() {
            @Override
            protected void updateItem(Produto p, boolean vazio) {
                super.updateItem(p, vazio);
                if (vazio || p == null) setStyle("");
                else if (p.isVencido()) setStyle("-fx-control-inner-background: #FECACA; -fx-control-inner-background-alt: #FECACA;");
                else if (p.isEstoqueBaixo()) setStyle("-fx-control-inner-background: #FEF3C7; -fx-control-inner-background-alt: #FEF3C7;");
                else setStyle("");
            }
        });

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, p) -> {
            boolean editando = p != null;
            cbTipo.setDisable(editando);
            btnAdicionar.setDisable(editando);
            btnSalvarEdicao.setDisable(!editando);
            if (editando) preencherFormulario(p);
        });
    }

    private String textoValidade(Produto p) {
        if (p instanceof ProdutoPerecivel) { // recurso exclusivo de perecíveis
            return ((ProdutoPerecivel) p).getDataValidade().format(DATA);
        }
        return "—";
    }

    private String textoSituacao(Produto p) {
        if (p.isVencido()) return "VENCIDO";
        if (p.isEstoqueBaixo()) return "ESTOQUE BAIXO";
        return "OK";
    }

    // ------------------------------------------------------------ formulário
    private Node construirFormulario() {
        cbTipo.getItems().addAll("Alimento", "Bebida", "Eletrônico");
        cbTipo.setValue("Alimento");
        cbTipo.valueProperty().addListener((obs, antigo, novo) -> atualizarPaineis());
        cbVoltagem.getItems().addAll(110, 220);
        cbVoltagem.setValue(110);

        GridPane comum = new GridPane();
        comum.setHgap(10);
        comum.setVgap(8);
        comum.addRow(0, new Label("Tipo:"), cbTipo);
        comum.addRow(1, new Label("Nome:"), tfNome);
        comum.addRow(2, new Label("Descrição:"), tfDescricao);
        comum.addRow(3, new Label("Preço unitário (R$):"), tfPreco);
        comum.addRow(4, new Label("Peso (kg):"), tfPeso);
        comum.addRow(5, new Label("Quantidade:"), tfQuantidade);
        comum.addRow(6, new Label("Estoque mínimo:"), tfMinimo);
        comum.addRow(7, new Label("Separação (min/un):"), tfTempo);

        pnPerecivel = painel(linha("Validade:", dpValidade), linha("Temperatura (°C):", tfTemperatura));
        pnAlimento = painel(linha("Categoria:", tfCategoria), ckOrganico);
        pnBebida = painel(linha("Volume (ml):", tfVolume), ckAlcoolica);
        pnEletronico = painel(linha("Voltagem:", cbVoltagem), linha("Garantia (meses):", tfGarantia));

        btnAdicionar.setOnAction(e -> adicionar());
        btnSalvarEdicao.setOnAction(e -> salvarEdicao());
        btnSalvarEdicao.setDisable(true);
        Button btnLimpar = new Button("Novo / Limpar");
        btnLimpar.setOnAction(e -> limparFormulario());

        btnAdicionar.getStyleClass().add("botao-primario");
        btnSalvarEdicao.getStyleClass().add("botao-sucesso");
        Label titulo = new Label("Dados do produto");
        titulo.getStyleClass().add("titulo-secao");
        VBox form = new VBox(12, titulo, comum, pnPerecivel, pnAlimento, pnBebida, pnEletronico,
                new HBox(8, btnAdicionar, btnSalvarEdicao, btnLimpar));
        form.getStyleClass().add("card");
        atualizarPaineis();
        return form;
    }

    private HBox linha(String rotulo, Node campo) {
        Label l = new Label(rotulo);
        l.setMinWidth(120);
        HBox h = new HBox(10, l, campo);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    private VBox painel(Node... filhos) { return new VBox(8, filhos); }

    private void mostrar(Node n, boolean visivel) {
        n.setVisible(visivel);
        n.setManaged(visivel);
    }

    /** O formulário se adapta ao tipo de produto escolhido. */
    private void atualizarPaineis() {
        String tipo = cbTipo.getValue();
        boolean alimento = "Alimento".equals(tipo);
        boolean bebida = "Bebida".equals(tipo);
        mostrar(pnPerecivel, alimento || bebida);
        mostrar(pnAlimento, alimento);
        mostrar(pnBebida, bebida);
        mostrar(pnEletronico, "Eletrônico".equals(tipo));
    }

    private Produto montarProduto() {
        String tipo = cbTipo.getValue();
        String nome = tfNome.getText();
        String desc = tfDescricao.getText();
        double preco = Leitor.decimal(tfPreco, "Preço unitário");
        double peso = Leitor.decimal(tfPeso, "Peso");
        int qtd = Leitor.inteiro(tfQuantidade, "Quantidade em estoque");
        int min = Leitor.inteiro(tfMinimo, "Estoque mínimo");
        int tempo = Leitor.inteiro(tfTempo, "Tempo de separação");

        if ("Eletrônico".equals(tipo)) {
            return new Eletronico(nome, desc, preco, peso, qtd, min, tempo,
                    cbVoltagem.getValue(), Leitor.inteiro(tfGarantia, "Garantia"));
        }
        double temp = Leitor.decimal(tfTemperatura, "Temperatura");
        if ("Bebida".equals(tipo)) {
            return new Bebida(nome, desc, preco, peso, qtd, min, tempo, dpValidade.getValue(), temp,
                    Leitor.inteiro(tfVolume, "Volume"), ckAlcoolica.isSelected());
        }
        return new Alimento(nome, desc, preco, peso, qtd, min, tempo, dpValidade.getValue(), temp,
                tfCategoria.getText(), ckOrganico.isSelected());
    }

    private void preencherFormulario(Produto p) {
        tfNome.setText(p.getNome());
        tfDescricao.setText(p.getDescricao());
        tfPreco.setText(String.valueOf(p.getPrecoUnitario()));
        tfPeso.setText(String.valueOf(p.getPeso()));
        tfQuantidade.setText(String.valueOf(p.getQuantidadeEstoque()));
        tfMinimo.setText(String.valueOf(p.getEstoqueMinimo()));
        tfTempo.setText(String.valueOf(p.getTempoSeparacao()));

        // downcasts apenas para os campos exclusivos de cada tipo
        if (p instanceof ProdutoPerecivel) {
            ProdutoPerecivel pp = (ProdutoPerecivel) p;
            dpValidade.setValue(pp.getDataValidade());
            tfTemperatura.setText(String.valueOf(pp.getTemperaturaConservacao()));
        }
        if (p instanceof Alimento) {
            Alimento a = (Alimento) p;
            cbTipo.setValue("Alimento");
            tfCategoria.setText(a.getCategoria());
            ckOrganico.setSelected(a.isOrganico());
        } else if (p instanceof Bebida) {
            Bebida b = (Bebida) p;
            cbTipo.setValue("Bebida");
            tfVolume.setText(String.valueOf(b.getVolumeMl()));
            ckAlcoolica.setSelected(b.isAlcoolica());
        } else if (p instanceof Eletronico) {
            Eletronico el = (Eletronico) p;
            cbTipo.setValue("Eletrônico");
            cbVoltagem.setValue(el.getVoltagem());
            tfGarantia.setText(String.valueOf(el.getGarantiaMeses()));
        }
    }

    private void limparFormulario() {
        tabela.getSelectionModel().clearSelection();
        for (TextField t : new TextField[]{tfNome, tfDescricao, tfPreco, tfPeso, tfQuantidade, tfMinimo,
                tfTempo, tfCategoria, tfTemperatura, tfVolume, tfGarantia}) {
            t.clear();
        }
        dpValidade.setValue(null);
        ckOrganico.setSelected(false);
        ckAlcoolica.setSelected(false);
        cbVoltagem.setValue(110);
    }

    // ------------------------------------------------------------ ações
    private void adicionar() {
        try {
            Produto p = montarProduto();
            gerente.getArmazem().adicionarProduto(p);
            nav.salvar();
            limparFormulario();
            atualizar();
            Alerta.info("Produto cadastrado com o código " + p.getCodigo() + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            Alerta.erro(e.getMessage());
        }
    }

    private void salvarEdicao() {
        Produto selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            Alerta.erro("Selecione um produto na tabela.");
            return;
        }
        try {
            Produto novo = montarProduto();
            novo.setCodigo(selecionado.getCodigo());
            gerente.getArmazem().atualizarProduto(novo);
            nav.salvar();
            limparFormulario();
            atualizar();
            Alerta.info("Produto atualizado.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            Alerta.erro(e.getMessage());
        }
    }

    private void remover() {
        Produto p = tabela.getSelectionModel().getSelectedItem();
        if (p == null) {
            Alerta.erro("Selecione um produto na tabela.");
            return;
        }
        if (Alerta.confirmar("Remover o produto \"" + p.getNome() + "\"?")) {
            gerente.getArmazem().removerProduto(p.getCodigo());
            nav.salvar();
            limparFormulario();
            atualizar();
        }
    }

    private void reabastecer() {
        Produto p = tabela.getSelectionModel().getSelectedItem();
        if (p == null) {
            Alerta.erro("Selecione um produto na tabela.");
            return;
        }
        boolean perecivel = p instanceof ProdutoPerecivel;
        TextField tfQtd = new TextField();
        DatePicker dpNova = new DatePicker();
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.setPadding(new Insets(15));
        g.addRow(0, new Label("Quantidade:"), tfQtd);
        if (perecivel) g.addRow(1, new Label("Validade do novo lote:"), dpNova);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Reabastecer");
        dialogo.setHeaderText("Reabastecer: " + p.getNome());
        dialogo.getDialogPane().setContent(g);
        Estilo.aplicar(dialogo.getDialogPane());
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        if (dialogo.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            int qtd = Leitor.inteiro(tfQtd, "Quantidade");
            if (perecivel && dpNova.getValue() != null) {
                gerente.getArmazem().reabastecer(p.getCodigo(), qtd, dpNova.getValue());
            } else if (p.isVencido()) {
                throw new IllegalArgumentException("Produto vencido: informe a validade do novo lote.");
            } else {
                gerente.getArmazem().reabastecer(p.getCodigo(), qtd);
            }
            nav.salvar();
            atualizar();
            Alerta.info("Estoque atualizado.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            Alerta.erro(e.getMessage());
        }
    }

    // ------------------------------------------------------------ atualização da tela
    private void atualizar() {
        Armazem a = gerente.getArmazem();
        tabela.setItems(FXCollections.observableArrayList(a.listarProdutos()));
        tabela.refresh();

        lblArmazem.setText(String.format("%s — %s | Ocupado: %.2f de %.2f kg (disponível: %.2f kg)",
                a.getNome(), a.getEndereco(), a.getPesoOcupado(), a.getCapacidadeMaxima(), a.getEspacoDisponivel()));

        List<Produto> baixos = a.listarEstoqueBaixo();
        List<Produto> vencidos = a.listarVencidos();
        if (baixos.isEmpty() && vencidos.isEmpty()) {
            lblAlertas.setText("Nenhum alerta de estoque ou validade.");
            trocarFaixa("faixa-ok");
        } else {
            lblAlertas.setText("⚠ Estoque baixo: " + nomes(baixos) + "\n⚠ Vencidos: " + nomes(vencidos));
            trocarFaixa("faixa-perigo");
        }
    }

    private void trocarFaixa(String classe) {
        lblAlertas.getStyleClass().removeAll("faixa-ok", "faixa-perigo");
        lblAlertas.getStyleClass().add(classe);
    }

    private String nomes(List<Produto> lista) {
        if (lista.isEmpty()) return "nenhum";
        return lista.stream().map(Produto::getNome).collect(Collectors.joining(", "));
    }
}
