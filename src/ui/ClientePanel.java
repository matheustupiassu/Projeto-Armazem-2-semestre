import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Painel do Cliente (tela). Abas: Armazéns, Novo pedido e Meus pedidos.
 * Os eventos delegam ao {@link ClienteController}; erros de validação do domínio viram Alert.
 */
public class ClientePanel {

    private final ClienteController controller;
    private final Stage owner;
    private final String css;
    private final Consumer<String> statusOk;
    private final Consumer<String> statusErro;

    private final BorderPane view = new BorderPane();
    private final TabPane abas = new TabPane();
    private final Tab abaArmazens = new Tab("Armazéns");
    private final Tab abaNovo = new Tab("Novo pedido");
    private final Tab abaHistorico = new Tab("Meus pedidos");

    // Armazéns
    private final TableView<Armazem> tabelaArmazens = criarTabela("Nenhum armazém cadastrado ainda.");

    // Novo pedido
    private final ComboBox<Armazem> armazemBox = new ComboBox<>();
    private final TableView<Produto> catalogo = criarTabela("Nenhum produto disponível neste armazém.");
    private final Label detalhesLabel = new Label();
    private final TextField qtdF = new TextField("1");
    private final TableView<ItemPedido> itensTabela = criarTabela("Pedido vazio. Escolha um produto e clique em Adicionar.");
    private final Label totalLabel = new Label();
    private final Label tempoLabel = new Label();
    private final Button finalizarBtn = new Button("Finalizar pedido");

    // Histórico
    private final TableView<Pedido> historico = criarTabela("Você ainda não finalizou nenhum pedido.");
    private final Label historicoDetalhe = new Label();

    private Pedido pedido;
    private boolean ignorarTroca = false;

    public ClientePanel(ClienteController controller, Stage owner, String css,
                        Consumer<String> statusOk, Consumer<String> statusErro) {
        this.controller = controller;
        this.owner = owner;
        this.css = css;
        this.statusOk = statusOk;
        this.statusErro = statusErro;

        view.setPadding(new Insets(16, 24, 16, 24));
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        abaArmazens.setContent(construirArmazens());
        abaNovo.setContent(construirNovoPedido());
        abaHistorico.setContent(construirHistorico());
        abas.getTabs().addAll(abaArmazens, abaNovo, abaHistorico);
        view.setCenter(abas);

        catalogo.getSelectionModel().selectedItemProperty()
                .addListener((o, a, p) -> mostrarDetalhesProduto(p));
        historico.getSelectionModel().selectedItemProperty()
                .addListener((o, a, p) -> mostrarDetalhesPedido(p));

        if (!controller.armazens().isEmpty()) {
            armazemBox.getSelectionModel().selectFirst(); // cria o primeiro pedido
        }
        atualizar();
    }

    public Node getView() {
        return view;
    }

    // =====================================================================
    //  Construção da tela
    // =====================================================================

    private Node construirArmazens() {
        tabelaArmazens.getColumns().add(coluna("Armazém", Armazem::getNome, 170, false));
        tabelaArmazens.getColumns().add(coluna("Endereço", a -> String.valueOf(a.getEndereco()), 240, false));
        tabelaArmazens.getColumns().add(coluna("Capacidade", a -> UiUtil.kg(a.getCapacidadeMaximaKg()), 100, true));
        tabelaArmazens.getColumns().add(coluna("Espaço livre", a -> UiUtil.kg(a.calcularEspacoDisponivel()), 100, true));
        tabelaArmazens.getColumns().add(coluna("Produtos", a -> String.valueOf(controller.produtosDisponiveis(a).size()), 80, true));
        tabelaArmazens.setOnMouseClicked(ev -> {
            if (ev.getClickCount() == 2 && tabelaArmazens.getSelectionModel().getSelectedItem() != null) {
                escolherArmazem(tabelaArmazens.getSelectionModel().getSelectedItem());
            }
        });
        VBox.setVgrow(tabelaArmazens, Priority.ALWAYS);

        Label dica = new Label("Escolha um armazém para ver os produtos disponíveis e montar seu pedido.");
        dica.getStyleClass().add("hint");
        Button escolher = botao("Fazer pedido neste armazém", "button-primary");
        escolher.disableProperty().bind(tabelaArmazens.getSelectionModel().selectedItemProperty().isNull());
        escolher.setOnAction(e -> escolherArmazem(tabelaArmazens.getSelectionModel().getSelectedItem()));
        HBox barra = new HBox(12, escolher, dica);
        barra.setAlignment(Pos.CENTER_LEFT);

        VBox aba = new VBox(12, barra, tabelaArmazens);
        aba.setPadding(new Insets(14, 0, 0, 0));
        return aba;
    }

    private Node construirNovoPedido() {
        // ---- seletor de armazém ----
        armazemBox.getItems().setAll(controller.armazens());
        armazemBox.setPrefWidth(320);
        armazemBox.setPlaceholder(new Label("Nenhum armazém cadastrado."));
        armazemBox.valueProperty().addListener((o, antigo, novo) -> aoTrocarArmazem(antigo, novo));
        Label dica = new Label("O pedido usa o estoque do armazém escolhido.");
        dica.getStyleClass().add("hint");
        HBox topo = new HBox(10, rotulo("Armazém"), armazemBox, dica);
        topo.setAlignment(Pos.CENTER_LEFT);

        // ---- catálogo ----
        catalogo.getColumns().add(coluna("Código", p -> String.valueOf(p.getCodigo()), 60, true));
        catalogo.getColumns().add(coluna("Nome", Produto::getNome, 170, false));
        catalogo.getColumns().add(coluna("Tipo", ClientePanel::tipoDe, 85, false));
        catalogo.getColumns().add(coluna("Preço", p -> UiUtil.moeda(p.getPrecoUnitario()), 85, true));
        catalogo.getColumns().add(coluna("Estoque", p -> String.valueOf(p.getQuantidadeEstoque()), 65, true));
        catalogo.getColumns().add(coluna("Validade", p -> UiUtil.data(validadeDe(p)), 90, false));
        catalogo.setOnMouseClicked(ev -> {
            if (ev.getClickCount() == 2 && catalogo.getSelectionModel().getSelectedItem() != null) {
                adicionarItem();
            }
        });

        qtdF.setPrefWidth(80);
        qtdF.setOnAction(e -> adicionarItem());
        Button adicionar = botao("Adicionar ao pedido", "button-primary");
        adicionar.disableProperty().bind(catalogo.getSelectionModel().selectedItemProperty().isNull());
        adicionar.setOnAction(e -> adicionarItem());
        HBox linhaAdd = new HBox(8, rotulo("Quantidade"), qtdF, adicionar);
        linhaAdd.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(catalogo, Priority.ALWAYS);
        VBox esquerda = new VBox(10, titulo("Produtos disponíveis"), catalogo, linhaAdd);
        HBox.setHgrow(esquerda, Priority.ALWAYS);

        // ---- detalhes do produto ----
        detalhesLabel.setWrapText(true);
        detalhesLabel.setMaxWidth(Double.MAX_VALUE);
        detalhesLabel.getStyleClass().add("detail-text");
        ScrollPane rolagemDet = new ScrollPane(detalhesLabel);
        rolagemDet.setFitToWidth(true);
        rolagemDet.setPrefHeight(170);
        rolagemDet.setMinHeight(120);
        VBox cardDetalhes = new VBox(8, titulo("Detalhes do produto"), rolagemDet);
        cardDetalhes.getStyleClass().add("card");

        // ---- pedido em montagem ----
        itensTabela.getColumns().add(coluna("Produto", i -> i.getProduto().getNome(), 130, false));
        itensTabela.getColumns().add(coluna("Qtd.", i -> String.valueOf(i.getQuantidade()), 45, true));
        itensTabela.getColumns().add(coluna("Subtotal", i -> UiUtil.moeda(i.calcularValorItem()), 85, true));
        itensTabela.getColumns().add(coluna("Separação", i -> i.calcularTempoSeparacao() + " min", 80, true));
        VBox.setVgrow(itensTabela, Priority.ALWAYS);

        Button remover = botao("Remover item", "button-outline");
        remover.disableProperty().bind(itensTabela.getSelectionModel().selectedItemProperty().isNull());
        remover.setOnAction(e -> removerItem());

        totalLabel.getStyleClass().add("indicator-title");
        tempoLabel.getStyleClass().add("indicator-value");
        HBox linhaTotal = new HBox(rotulo("Total do pedido"), espaco(), totalLabel);
        linhaTotal.setAlignment(Pos.CENTER_LEFT);
        HBox linhaTempo = new HBox(rotulo("Tempo estimado de espera"), espaco(), tempoLabel);
        linhaTempo.setAlignment(Pos.CENTER_LEFT);

        finalizarBtn.getStyleClass().addAll("button", "button-primary");
        finalizarBtn.setMaxWidth(Double.MAX_VALUE);
        finalizarBtn.setOnAction(e -> finalizar());

        VBox cardPedido = new VBox(10, titulo("Seu pedido"), itensTabela, remover,
                linhaDivisoria(), linhaTotal, linhaTempo, finalizarBtn);
        cardPedido.getStyleClass().add("card");
        VBox.setVgrow(cardPedido, Priority.ALWAYS);

        VBox direita = new VBox(12, cardDetalhes, cardPedido);
        direita.setPrefWidth(390);
        direita.setMinWidth(340);
        direita.setMaxWidth(420);

        HBox corpo = new HBox(14, esquerda, direita);
        VBox.setVgrow(corpo, Priority.ALWAYS);

        VBox aba = new VBox(10, topo, corpo);
        aba.setPadding(new Insets(14, 0, 0, 0));
        return aba;
    }

    private Node construirHistorico() {
        historico.getColumns().add(coluna("Pedido", p -> "#" + controller.numeroDo(p), 70, true));
        historico.getColumns().add(coluna("Armazém", p -> p.getArmazem().getNome(), 180, false));
        historico.getColumns().add(coluna("Itens", p -> String.valueOf(p.getItens().size()), 60, true));
        historico.getColumns().add(coluna("Total", p -> UiUtil.moeda(p.calcularTotal()), 100, true));
        historico.getColumns().add(coluna("Tempo estimado", p -> tempo(p.calcularTempoEspera()), 130, true));
        historico.getColumns().add(coluna("Status", Pedido::getStatus, 100, false));
        HBox.setHgrow(historico, Priority.ALWAYS);

        historicoDetalhe.setWrapText(true);
        historicoDetalhe.setMaxWidth(Double.MAX_VALUE);
        historicoDetalhe.getStyleClass().add("detail-text");
        ScrollPane rolagem = new ScrollPane(historicoDetalhe);
        rolagem.setFitToWidth(true);
        VBox.setVgrow(rolagem, Priority.ALWAYS);
        VBox card = new VBox(8, titulo("Itens do pedido"), rolagem);
        card.getStyleClass().add("card");
        card.setPrefWidth(340);
        card.setMinWidth(280);
        card.setMaxWidth(380);

        HBox corpo = new HBox(14, historico, card);
        VBox.setVgrow(corpo, Priority.ALWAYS);
        VBox aba = new VBox(10, corpo);
        aba.setPadding(new Insets(14, 0, 0, 0));
        return aba;
    }

    // =====================================================================
    //  Eventos (delegam ao controlador; exceções de domínio viram Alert)
    // =====================================================================

    private void escolherArmazem(Armazem a) {
        if (a == null) {
            return;
        }
        armazemBox.setValue(a); // pede confirmação se houver itens de outro armazém
        if (armazemBox.getValue() == a) {
            abas.getSelectionModel().select(abaNovo);
        }
    }

    private void aoTrocarArmazem(Armazem antigo, Armazem novo) {
        if (ignorarTroca || novo == null) {
            return;
        }
        if (pedido != null && !pedido.getItens().isEmpty() && pedido.getArmazem() != novo) {
            if (!confirmar("Trocar de armazém",
                    "Seu pedido atual tem itens do armazém \"" + pedido.getArmazem().getNome()
                            + "\". Trocar de armazém descarta esses itens. Continuar?")) {
                ignorarTroca = true;
                armazemBox.setValue(antigo);
                ignorarTroca = false;
                return;
            }
        }
        try {
            pedido = controller.novoPedido(novo);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            falha(ex.getMessage());
            return;
        }
        atualizar();
    }

    private void adicionarItem() {
        Produto p = catalogo.getSelectionModel().getSelectedItem();
        if (pedido == null || p == null) {
            falha("Selecione um produto na lista para adicionar ao pedido.");
            return;
        }
        try {
            int q = UiUtil.inteiro(qtdF, "Quantidade");
            controller.adicionarItem(pedido, p, q);
            qtdF.setText("1");
            statusOk.accept("Adicionado ao pedido: " + q + " × " + p.getNome() + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            falha(ex.getMessage());
        }
        atualizar();
    }

    private void removerItem() {
        ItemPedido item = itensTabela.getSelectionModel().getSelectedItem();
        if (pedido == null || item == null) {
            return;
        }
        try {
            String nome = item.getProduto().getNome();
            controller.removerItem(pedido, item.getProduto().getCodigo());
            statusOk.accept("Item removido do pedido: " + nome + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            falha(ex.getMessage());
        }
        atualizar();
    }

    private void finalizar() {
        if (pedido == null) {
            return;
        }
        try {
            if (pedido.getItens().isEmpty()) {
                throw new IllegalStateException("Pedido vazio não pode ser finalizado. Adicione ao menos um item.");
            }
            String resumo = pedido.getItens().size() + " item(ns), total de "
                    + UiUtil.moeda(pedido.calcularTotal()) + ", espera estimada de "
                    + tempo(pedido.calcularTempoEspera()) + ".";
            if (!confirmar("Finalizar pedido", resumo + "\nO estoque será baixado. Finalizar agora?")) {
                return;
            }
            Pedido finalizado = pedido;
            controller.finalizar(finalizado);
            statusOk.accept("Pedido #" + controller.numeroDo(finalizado) + " finalizado: "
                    + UiUtil.moeda(finalizado.calcularTotal()) + ".");

            pedido = controller.novoPedido(finalizado.getArmazem());
            atualizar();
            historico.getSelectionModel().selectFirst();
            abas.getSelectionModel().select(abaHistorico);
            UiUtil.alertaInfo(owner, css, "Pedido finalizado",
                    "Pedido #" + controller.numeroDo(finalizado) + " finalizado com sucesso.\nTotal: "
                            + UiUtil.moeda(finalizado.calcularTotal()) + "\nTempo estimado: "
                            + tempo(finalizado.calcularTempoEspera()) + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            falha(ex.getMessage());
            atualizar(); // o estoque pode ter mudado
        }
    }

    private void falha(String msg) {
        statusErro.accept(msg);
        UiUtil.alertaErro(owner, css, "Não foi possível concluir", msg);
    }

    private boolean confirmar(String titulo, String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.OK, ButtonType.CANCEL);
        a.setTitle(titulo);
        a.setHeaderText(titulo);
        a.initOwner(owner);
        if (css != null) {
            a.getDialogPane().getStylesheets().add(css);
        }
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.OK;
    }

    // =====================================================================
    //  Atualização
    // =====================================================================

    private void atualizar() {
        // Armazéns
        Armazem armSel = tabelaArmazens.getSelectionModel().getSelectedItem();
        tabelaArmazens.getItems().setAll(controller.armazens());
        if (armSel != null) {
            tabelaArmazens.getSelectionModel().select(armSel);
        }

        // Catálogo e pedido em montagem
        Produto sel = catalogo.getSelectionModel().getSelectedItem();
        int codigoSel = sel == null ? -1 : sel.getCodigo();
        if (pedido != null) {
            catalogo.getItems().setAll(controller.produtosDisponiveis(pedido.getArmazem()));
            itensTabela.getItems().setAll(pedido.getItens());
            totalLabel.setText(UiUtil.moeda(pedido.calcularTotal()));
            tempoLabel.setText(tempo(pedido.calcularTempoEspera()));
            finalizarBtn.setDisable(pedido.getItens().isEmpty());
        } else {
            catalogo.getItems().clear();
            itensTabela.getItems().clear();
            totalLabel.setText(UiUtil.moeda(0));
            tempoLabel.setText(tempo(0));
            finalizarBtn.setDisable(true);
        }
        if (codigoSel > 0) {
            for (Produto p : catalogo.getItems()) {
                if (p.getCodigo() == codigoSel) {
                    catalogo.getSelectionModel().select(p);
                    break;
                }
            }
        }
        mostrarDetalhesProduto(catalogo.getSelectionModel().getSelectedItem());

        // Histórico (mais recentes primeiro)
        List<Pedido> lista = controller.historico();
        Collections.reverse(lista);
        historico.getItems().setAll(lista);
        abaHistorico.setText("Meus pedidos (" + lista.size() + ")");
        mostrarDetalhesPedido(historico.getSelectionModel().getSelectedItem());
    }

    private void mostrarDetalhesProduto(Produto p) {
        if (p == null) {
            detalhesLabel.setText("Selecione um produto para ver detalhes, taxas e instruções de manuseio.");
            return;
        }
        double manuseio = p.calcularTaxaManuseio();
        double embalagem = p instanceof Fragil ? ((Fragil) p).getTaxaEmbalagemEspecial() : 0.0;
        StringBuilder sb = new StringBuilder(p.exibirDetalhes()); // já traz as instruções de manuseio dos frágeis
        sb.append("\n\nTaxa de manuseio: ").append(UiUtil.moeda(manuseio));
        if (p instanceof Fragil) {
            sb.append("\nEmbalagem especial: ").append(UiUtil.moeda(embalagem));
        }
        sb.append("\nPreço final por unidade: ")
                .append(UiUtil.moeda(p.getPrecoUnitario() + manuseio + embalagem));
        detalhesLabel.setText(sb.toString());
    }

    private void mostrarDetalhesPedido(Pedido p) {
        if (p == null) {
            historicoDetalhe.setText("Selecione um pedido para ver os itens.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Pedido #").append(controller.numeroDo(p))
                .append("\nArmazém: ").append(p.getArmazem().getNome())
                .append("\nStatus: ").append(p.getStatus())
                .append("\n\nItens:");
        for (ItemPedido i : p.getItens()) {
            sb.append("\n- ").append(i.getQuantidade()).append(" × ").append(i.getProduto().getNome())
                    .append(" (").append(UiUtil.moeda(i.calcularValorItem())).append(")");
        }
        sb.append("\n\nTotal: ").append(UiUtil.moeda(p.calcularTotal()))
                .append("\nTempo estimado: ").append(tempo(p.calcularTempoEspera()));
        historicoDetalhe.setText(sb.toString());
    }

    // =====================================================================
    //  Helpers
    // =====================================================================

    private static String tempo(int minutos) {
        if (minutos < 60) {
            return minutos + " min";
        }
        int h = minutos / 60;
        int m = minutos % 60;
        return minutos + " min (" + h + " h" + (m > 0 ? " " + m + " min" : "") + ")";
    }

    private static <T> TableView<T> criarTabela(String vazio) {
        TableView<T> t = new TableView<>(FXCollections.observableArrayList());
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label(vazio));
        return t;
    }

    private static <T> TableColumn<T, String> coluna(String titulo, Function<T, String> f,
                                                     double largura, boolean direita) {
        TableColumn<T, String> c = new TableColumn<>(titulo);
        c.setCellValueFactory(cd -> new ReadOnlyStringWrapper(f.apply(cd.getValue())));
        c.setPrefWidth(largura);
        c.setSortable(false);
        if (direita) {
            c.setStyle("-fx-alignment: CENTER-RIGHT;");
        }
        return c;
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

    private static Label titulo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("section-title");
        return l;
    }

    private static Region espaco() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    private static Region linhaDivisoria() {
        Region r = new Region();
        r.getStyleClass().add("divider");
        return r;
    }
}
