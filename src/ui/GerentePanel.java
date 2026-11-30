import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Etapa 2 - Painel do Gerente de Armazém.
 * Usa somente a API pública do domínio; toda exceção de validação vira mensagem na UI.
 */
public class GerentePanel {

    private final GerenteController controller;
    private final Armazem armazem; // somente leitura (indicadores e tabelas)
    private final Stage owner;
    private final String css;
    private final Consumer<String> statusOk;
    private final Consumer<String> statusErro;

    private final BorderPane view = new BorderPane();

    // Indicadores
    private final Label nomeLabel = new Label();
    private final Label enderecoLabel = new Label();
    private final Label ocupacaoLabel = new Label();
    private final Label percentLabel = new Label();
    private final Label disponivelLabel = new Label();
    private final ProgressBar barra = new ProgressBar(0);

    // Estoque
    private final TableView<Produto> tabelaEstoque = criarTabela("Nenhum produto cadastrado. Use Adicionar para começar.");
    private final Label contagemLabel = new Label();
    private final Label detalhesLabel = new Label();

    // Alertas
    private final TableView<Produto> tabelaAlertas = criarTabela("Nenhum alerta. Estoques e validades estão em dia.");
    private final Tab abaAlertas = new Tab("Alertas");

    public GerentePanel(GerenteController controller, Stage owner, String css,
                        Consumer<String> statusOk, Consumer<String> statusErro) {
        this.controller = controller;
        this.armazem = controller.getArmazem();
        this.owner = owner;
        this.css = css;
        this.statusOk = statusOk;
        this.statusErro = statusErro;

        view.setPadding(new Insets(16, 24, 16, 24));
        view.setTop(construirIndicadores());
        view.setCenter(construirAbas());
        BorderPane.setMargin(view.getCenter(), new Insets(16, 0, 0, 0));

        tabelaEstoque.getSelectionModel().selectedItemProperty()
                .addListener((o, antigo, novo) -> mostrarDetalhes(novo));

        atualizar();
    }

    public Node getView() {
        return view;
    }

    // =====================================================================
    //  Construção da tela
    // =====================================================================

    private Node construirIndicadores() {
        nomeLabel.getStyleClass().add("indicator-title");
        enderecoLabel.getStyleClass().add("hint");
        enderecoLabel.setWrapText(true);
        VBox colArmazem = new VBox(4, rotulo("Armazém"), nomeLabel, enderecoLabel);
        colArmazem.setMinWidth(220);
        colArmazem.setPrefWidth(260);

        ocupacaoLabel.getStyleClass().add("indicator-value");
        percentLabel.getStyleClass().add("hint");
        barra.setMaxWidth(Double.MAX_VALUE);
        VBox colPeso = new VBox(6, rotulo("Peso ocupado / capacidade máxima"), ocupacaoLabel, barra, percentLabel);
        HBox.setHgrow(colPeso, Priority.ALWAYS);

        disponivelLabel.getStyleClass().add("indicator-value");
        Label dica = new Label("livres para novos itens");
        dica.getStyleClass().add("hint");
        VBox colEspaco = new VBox(4, rotulo("Espaço disponível"), disponivelLabel, dica);
        colEspaco.setMinWidth(160);

        HBox card = new HBox(20, colArmazem, divisorVertical(), colPeso, divisorVertical(), colEspaco);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER_LEFT);
        return card;
    }

    private Node construirAbas() {
        TabPane abas = new TabPane();
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab estoque = new Tab("Estoque", construirAbaEstoque());
        abaAlertas.setContent(construirAbaAlertas());
        abas.getTabs().addAll(estoque, abaAlertas);
        return abas;
    }

    private Node construirAbaEstoque() {
        Button adicionar = botao("Adicionar", "button-primary");
        Button editar = botao("Editar", "button-outline");
        Button reabastecer = botao("Reabastecer", "button-outline");
        Button remover = botao("Remover", "button-outline");

        adicionar.setOnAction(e -> adicionar());
        editar.setOnAction(e -> editar(tabelaEstoque.getSelectionModel().getSelectedItem()));
        reabastecer.setOnAction(e -> reabastecer(tabelaEstoque.getSelectionModel().getSelectedItem()));
        remover.setOnAction(e -> remover(tabelaEstoque.getSelectionModel().getSelectedItem()));

        for (Button b : new Button[]{editar, reabastecer, remover}) {
            b.disableProperty().bind(tabelaEstoque.getSelectionModel().selectedItemProperty().isNull());
        }
        tabelaEstoque.setOnMouseClicked(ev -> {
            if (ev.getClickCount() == 2 && tabelaEstoque.getSelectionModel().getSelectedItem() != null) {
                editar(tabelaEstoque.getSelectionModel().getSelectedItem());
            }
        });

        contagemLabel.getStyleClass().add("hint");
        Region folga = new Region();
        HBox.setHgrow(folga, Priority.ALWAYS);
        HBox barraAcoes = new HBox(8, adicionar, editar, reabastecer, remover, folga, contagemLabel);
        barraAcoes.setAlignment(Pos.CENTER_LEFT);

        configurarColunasEstoque();

        detalhesLabel.setWrapText(true);
        detalhesLabel.setMaxWidth(Double.MAX_VALUE);
        detalhesLabel.getStyleClass().add("detail-text");
        ScrollPane rolagem = new ScrollPane(detalhesLabel);
        rolagem.setFitToWidth(true);
        VBox.setVgrow(rolagem, Priority.ALWAYS);
        Label tituloDet = new Label("Detalhes do produto");
        tituloDet.getStyleClass().add("section-title");
        VBox painelDetalhes = new VBox(8, tituloDet, rolagem);
        painelDetalhes.getStyleClass().add("card");
        painelDetalhes.setPrefWidth(300);
        painelDetalhes.setMinWidth(260);
        painelDetalhes.setMaxWidth(340);

        HBox.setHgrow(tabelaEstoque, Priority.ALWAYS);
        HBox corpo = new HBox(12, tabelaEstoque, painelDetalhes);
        VBox.setVgrow(corpo, Priority.ALWAYS);

        VBox aba = new VBox(12, barraAcoes, corpo);
        aba.setPadding(new Insets(14, 0, 0, 0));
        return aba;
    }

    private Node construirAbaAlertas() {
        Label explicacao = new Label("Produtos vencidos ou com estoque igual ou abaixo do mínimo.");
        explicacao.getStyleClass().add("hint");

        Button reabastecer = botao("Reabastecer selecionado", "button-outline");
        reabastecer.disableProperty().bind(tabelaAlertas.getSelectionModel().selectedItemProperty().isNull());
        reabastecer.setOnAction(e -> reabastecer(tabelaAlertas.getSelectionModel().getSelectedItem()));

        Region folga = new Region();
        HBox.setHgrow(folga, Priority.ALWAYS);
        HBox topo = new HBox(8, explicacao, folga, reabastecer);
        topo.setAlignment(Pos.CENTER_LEFT);

        tabelaAlertas.getColumns().add(coluna("Código", p -> String.valueOf(p.getCodigo()), 70, true));
        tabelaAlertas.getColumns().add(coluna("Nome", Produto::getNome, 220, false));
        tabelaAlertas.getColumns().add(coluna("Tipo", GerentePanel::tipoDe, 100, false));
        tabelaAlertas.getColumns().add(coluna("Qtd.", p -> String.valueOf(p.getQuantidadeEstoque()), 60, true));
        tabelaAlertas.getColumns().add(coluna("Mín.", p -> String.valueOf(p.getEstoqueMinimo()), 60, true));
        tabelaAlertas.getColumns().add(coluna("Validade", p -> UiUtil.data(validadeDe(p)), 100, false));
        tabelaAlertas.getColumns().add(coluna("Motivo", GerentePanel::situacaoDe, 170, false));

        VBox.setVgrow(tabelaAlertas, Priority.ALWAYS);
        VBox aba = new VBox(12, topo, tabelaAlertas);
        aba.setPadding(new Insets(14, 0, 0, 0));
        return aba;
    }

    private void configurarColunasEstoque() {
        tabelaEstoque.getColumns().add(coluna("Código", p -> String.valueOf(p.getCodigo()), 70, true));
        tabelaEstoque.getColumns().add(coluna("Nome", Produto::getNome, 190, false));
        tabelaEstoque.getColumns().add(coluna("Tipo", GerentePanel::tipoDe, 90, false));
        tabelaEstoque.getColumns().add(coluna("Preço", p -> UiUtil.moeda(p.getPrecoUnitario()), 90, true));
        tabelaEstoque.getColumns().add(coluna("Peso un.", p -> UiUtil.kg(p.getPesoKg()), 80, true));
        tabelaEstoque.getColumns().add(coluna("Qtd.", p -> String.valueOf(p.getQuantidadeEstoque()), 55, true));
        tabelaEstoque.getColumns().add(coluna("Mín.", p -> String.valueOf(p.getEstoqueMinimo()), 55, true));
        tabelaEstoque.getColumns().add(coluna("Validade", p -> UiUtil.data(validadeDe(p)), 95, false));
        tabelaEstoque.getColumns().add(coluna("Situação", GerentePanel::situacaoDe, 120, false));
    }

    // =====================================================================
    //  Ações (todas capturam exceções de domínio)
    // =====================================================================

    private void adicionar() {
        ProdutoDialog dlg = new ProdutoDialog(owner, css, null, controller::adicionarProduto);
        Optional<Produto> salvo = dlg.mostrar();
        salvo.ifPresent(p -> {
            atualizar();
            selecionar(p.getCodigo());
            statusOk.accept("Produto adicionado: " + p.getNome() + " (código " + p.getCodigo() + ").");
        });
    }

    private void editar(Produto atual) {
        if (atual == null) {
            return;
        }
        final int codigo = atual.getCodigo();
        ProdutoDialog dlg = new ProdutoDialog(owner, css, atual, novo -> {
            controller.atualizarProduto(codigo, novo);
        });
        dlg.mostrar().ifPresent(p -> {
            atualizar();
            selecionar(codigo);
            statusOk.accept("Produto atualizado: " + p.getNome() + ".");
        });
    }

    private void remover(Produto p) {
        if (p == null) {
            return;
        }
        Alert conf = new Alert(Alert.AlertType.CONFIRMATION,
                "Remover \"" + p.getNome() + "\" (código " + p.getCodigo() + ") do armazém? "
                        + "Esta ação não pode ser desfeita.", ButtonType.OK, ButtonType.CANCEL);
        conf.setTitle("Remover produto");
        conf.setHeaderText("Remover produto");
        conf.initOwner(owner);
        if (css != null) {
            conf.getDialogPane().getStylesheets().add(css);
        }
        Optional<ButtonType> r = conf.showAndWait();
        if (r.isEmpty() || r.get() != ButtonType.OK) {
            return;
        }
        try {
            controller.removerProduto(p.getCodigo());
            statusOk.accept("Produto removido: " + p.getNome() + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            erro("Remover produto", ex.getMessage());
        }
        atualizar();
    }

    private void reabastecer(Produto p) {
        if (p == null) {
            return;
        }
        final int codigo = p.getCodigo();
        final boolean perecivel = p instanceof ProdutoPerecivel;

        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Reabastecer produto");
        d.setHeaderText("Reabastecer: " + p.getNome());
        ButtonType confirmar = new ButtonType("Reabastecer", ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(confirmar, ButtonType.CANCEL);

        Label info = new Label("Estoque atual: " + p.getQuantidadeEstoque()
                + " un. Espaço disponível no armazém: " + UiUtil.kg(armazem.calcularEspacoDisponivel()) + ".");
        info.getStyleClass().add("hint");
        info.setWrapText(true);

        TextField qtd = new TextField();
        qtd.setPromptText("Unidades a adicionar");
        DatePicker validade = new DatePicker();
        UiUtil.configurarData(validade);
        validade.setMaxWidth(Double.MAX_VALUE);

        VBox conteudo = new VBox(8, info, rotulo("Quantidade"), qtd);
        if (perecivel) {
            LocalDate atual = ((ProdutoPerecivel) p).getDataValidade();
            Label dicaVal = new Label("Opcional. Validade atual: " + UiUtil.data(atual)
                    + ". Se informada, substitui a validade do produto.");
            dicaVal.getStyleClass().add("hint");
            dicaVal.setWrapText(true);
            conteudo.getChildren().addAll(rotulo("Nova data de validade"), validade, dicaVal);
        }
        conteudo.setPrefWidth(400);
        d.getDialogPane().setContent(conteudo);
        UiUtil.prepararDialogo(d, owner, css, confirmar);

        final int[] qtdAplicada = {0};
        d.getDialogPane().lookupButton(confirmar).addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                int q = UiUtil.inteiro(qtd, "Quantidade");
                LocalDate nova = perecivel ? UiUtil.data(validade, false, "Nova data de validade") : null;
                controller.reabastecer(codigo, q, nova);
                qtdAplicada[0] = q;
            } catch (IllegalArgumentException | IllegalStateException ex) {
                UiUtil.alertaErro(d.getDialogPane().getScene().getWindow(), css,
                        "Não foi possível reabastecer", ex.getMessage());
                ev.consume();
            }
        });

        d.showAndWait();
        if (qtdAplicada[0] > 0) {
            atualizar();
            selecionar(codigo);
            statusOk.accept("Reabastecido: +" + qtdAplicada[0] + " un. de " + p.getNome() + ".");
        }
    }

    private void erro(String titulo, String msg) {
        statusErro.accept(msg);
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle(titulo);
        a.setHeaderText(titulo);
        a.initOwner(owner);
        if (css != null) {
            a.getDialogPane().getStylesheets().add(css);
        }
        a.showAndWait();
    }

    // =====================================================================
    //  Atualização de dados
    // =====================================================================

    /** Recarrega indicadores, tabela de estoque, alertas e contadores a partir do domínio. */
    public void atualizar() {
        Produto sel = tabelaEstoque.getSelectionModel().getSelectedItem();
        int codigoSel = sel == null ? -1 : sel.getCodigo();

        tabelaEstoque.getItems().setAll(armazem.getProdutos());
        tabelaAlertas.getItems().setAll(armazem.listarAlertasGerente());
        if (codigoSel > 0) {
            selecionar(codigoSel);
        }

        nomeLabel.setText(armazem.getNome());
        enderecoLabel.setText(String.valueOf(armazem.getEndereco()));

        double ocupado = armazem.calcularPesoOcupado();
        double capacidade = armazem.getCapacidadeMaximaKg();
        double pct = capacidade > 0 ? ocupado / capacidade : 0;
        ocupacaoLabel.setText(UiUtil.kg(ocupado) + " de " + UiUtil.kg(capacidade));
        percentLabel.setText(String.format(UiUtil.BR, "%.1f%% da capacidade", pct * 100));
        barra.setProgress(Math.max(0, Math.min(1, pct)));
        if (pct >= 0.9) {
            if (!barra.getStyleClass().contains("warn")) {
                barra.getStyleClass().add("warn");
            }
        } else {
            barra.getStyleClass().remove("warn");
        }
        disponivelLabel.setText(UiUtil.kg(armazem.calcularEspacoDisponivel()));

        int total = armazem.getProdutos().size();
        contagemLabel.setText(total + (total == 1 ? " produto" : " produtos"));
        int alertas = tabelaAlertas.getItems().size();
        abaAlertas.setText("Alertas (" + alertas + ")");

        mostrarDetalhes(tabelaEstoque.getSelectionModel().getSelectedItem());
    }

    private void selecionar(int codigo) {
        for (Produto p : tabelaEstoque.getItems()) {
            if (p.getCodigo() == codigo) {
                tabelaEstoque.getSelectionModel().select(p);
                tabelaEstoque.scrollTo(p);
                return;
            }
        }
    }

    private void mostrarDetalhes(Produto p) {
        if (p == null) {
            detalhesLabel.setText("Selecione um produto na tabela para ver os detalhes.");
            return;
        }
        StringBuilder sb = new StringBuilder(p.exibirDetalhes());
        sb.append("\n\nTaxa de manuseio: ").append(UiUtil.moeda(p.calcularTaxaManuseio()));
        if (p instanceof Fragil) {
            sb.append("\nEmbalagem especial: ").append(UiUtil.moeda(((Fragil) p).getTaxaEmbalagemEspecial()));
        }
        sb.append("\nPeso total em estoque: ").append(UiUtil.kg(p.getPesoTotal()));
        detalhesLabel.setText(sb.toString());
    }

    // =====================================================================
    //  Helpers de tabela e dados
    // =====================================================================

    private static TableView<Produto> criarTabela(String vazio) {
        TableView<Produto> t = new TableView<>(FXCollections.observableArrayList());
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label(vazio));
        t.setRowFactory(tv -> new TableRow<Produto>() {
            @Override
            protected void updateItem(Produto p, boolean empty) {
                super.updateItem(p, empty);
                getStyleClass().removeAll("row-baixo", "row-vencido");
                if (!empty && p != null) {
                    if (vencido(p)) {
                        getStyleClass().add("row-vencido");
                    } else if (p.isEstoqueBaixo()) {
                        getStyleClass().add("row-baixo");
                    }
                }
            }
        });
        return t;
    }

    private static TableColumn<Produto, String> coluna(String titulo, Function<Produto, String> f,
                                                       double largura, boolean direita) {
        TableColumn<Produto, String> c = new TableColumn<>(titulo);
        c.setCellValueFactory(cd -> new ReadOnlyStringWrapper(f.apply(cd.getValue())));
        c.setPrefWidth(largura);
        c.setSortable(false);
        if (direita) {
            c.setStyle("-fx-alignment: CENTER-RIGHT;");
        }
        return c;
    }

    private static boolean vencido(Produto p) {
        return p instanceof ProdutoPerecivel && ((ProdutoPerecivel) p).isVencido();
    }

    private static LocalDate validadeDe(Produto p) {
        return p instanceof ProdutoPerecivel ? ((ProdutoPerecivel) p).getDataValidade() : null;
    }

    private static String tipoDe(Produto p) {
        if (p instanceof Alimento) {
            return "Alimento";
        }
        if (p instanceof Bebida) {
            return "Bebida";
        }
        if (p instanceof Eletronico) {
            return "Eletrônico";
        }
        return "Produto";
    }

    private static String situacaoDe(Produto p) {
        boolean v = vencido(p);
        boolean b = p.isEstoqueBaixo();
        if (v && b) {
            return "Vencido e estoque baixo";
        }
        if (v) {
            return "Vencido";
        }
        if (b) {
            return "Estoque baixo";
        }
        return "Em dia";
    }

    private static Button botao(String texto, String estilo) {
        Button b = new Button(texto);
        b.getStyleClass().addAll("button", estilo);
        return b;
    }

    private static Label rotulo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("field-label");
        return l;
    }

    private static Region divisorVertical() {
        Region r = new Region();
        r.getStyleClass().add("divider-v");
        return r;
    }
}
