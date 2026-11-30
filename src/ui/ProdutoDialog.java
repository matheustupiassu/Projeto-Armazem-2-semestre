import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Formulário para Adicionar (existente == null) ou Editar um produto.
 *
 * A operação de domínio (adicionarProduto / atualizarProduto) é executada DENTRO do diálogo,
 * recebida em {@code acao}. Se o domínio rejeitar, a mensagem aparece no próprio formulário e
 * os dados digitados são preservados.
 */
public class ProdutoDialog {

    private static final String T_ALIMENTO = "Alimento";
    private static final String T_BEBIDA = "Bebida";
    private static final String T_ELETRONICO = "Eletrônico";

    private final Produto existente;
    private final Consumer<Produto> acao;
    private final Dialog<ButtonType> dialog = new Dialog<>();
    private Produto resultado;

    private final ComboBox<String> tipo = new ComboBox<>();
    private final TextField nomeF = new TextField();
    private final TextField descricaoF = new TextField();
    private final TextField precoF = new TextField();
    private final TextField pesoF = new TextField();
    private final TextField qtdF = new TextField();
    private final TextField minF = new TextField();
    private final TextField tempoF = new TextField();

    private final DatePicker validadeP = new DatePicker();
    private final TextField temperaturaF = new TextField();

    private final TextField categoriaF = new TextField();
    private final CheckBox organicoC = new CheckBox("Produto orgânico");

    private final TextField volumeF = new TextField();
    private final CheckBox alcoolicaC = new CheckBox("Bebida alcoólica");

    private final ComboBox<Integer> voltagemC = new ComboBox<>();
    private final TextField garantiaF = new TextField();

    private final GridPane secPerecivel = novaGrade();
    private final GridPane secAlimento = novaGrade();
    private final GridPane secBebida = novaGrade();
    private final GridPane secEletronico = novaGrade();

    public ProdutoDialog(Stage owner, String css, Produto existente, Consumer<Produto> acao) {
        this.existente = existente;
        this.acao = acao;

        boolean edicao = existente != null;
        dialog.setTitle(edicao ? "Editar produto" : "Adicionar produto");
        dialog.setHeaderText(edicao ? "Editar: " + existente.getNome() : "Novo produto");

        ButtonType confirmar = new ButtonType(edicao ? "Salvar alterações" : "Adicionar",
                ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmar, ButtonType.CANCEL);

        configurarCampos();
        dialog.getDialogPane().setContent(construirConteudo());
        UiUtil.prepararDialogo(dialog, owner, css, confirmar);

        if (edicao) {
            preencher(existente);
        } else {
            tipo.getSelectionModel().select(T_ALIMENTO);
        }
        atualizarSecoes();

        Node botaoOk = dialog.getDialogPane().lookupButton(confirmar);
        botaoOk.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                Produto p = construir();
                this.acao.accept(p);
                resultado = p;
            } catch (IllegalArgumentException | IllegalStateException ex) {
                UiUtil.alertaErro(dialog.getDialogPane().getScene().getWindow(), css,
                        "Dados inválidos", ex.getMessage());
                ev.consume(); // mantém o diálogo aberto
            }
        });
    }

    /** Exibe o diálogo; retorna o produto salvo, ou vazio se o usuário cancelou. */
    public Optional<Produto> mostrar() {
        dialog.showAndWait();
        return Optional.ofNullable(resultado);
    }

    // ------------------------------------------------------------------ layout

    private void configurarCampos() {
        tipo.getItems().addAll(T_ALIMENTO, T_BEBIDA, T_ELETRONICO);
        tipo.setMaxWidth(Double.MAX_VALUE);
        tipo.setOnAction(e -> atualizarSecoes());
        tipo.setDisable(existente != null); // o tipo de um produto não muda na edição

        voltagemC.getItems().addAll(110, 220);
        voltagemC.setPromptText("110 ou 220");
        voltagemC.setMaxWidth(Double.MAX_VALUE);

        UiUtil.configurarData(validadeP);
        validadeP.setMaxWidth(Double.MAX_VALUE);

        nomeF.setPromptText("Mínimo 3 caracteres");
        descricaoF.setPromptText("Mínimo 3 caracteres");
        precoF.setPromptText("Ex.: 25,00");
        pesoF.setPromptText("Peso de 1 unidade, ex.: 5");
        qtdF.setPromptText("Ex.: 20");
        minF.setPromptText("Ex.: 5");
        tempoF.setPromptText("Minutos por unidade");
        temperaturaF.setPromptText("Ex.: 20");
        categoriaF.setPromptText("Mínimo 3 caracteres");
        volumeF.setPromptText("Ex.: 1000");
        garantiaF.setPromptText("0 a 60");
    }

    private Node construirConteudo() {
        GridPane comum = novaGrade();
        int r = 0;
        linha(comum, r++, "Tipo", tipo);
        linha(comum, r++, "Nome", nomeF);
        linha(comum, r++, "Descrição", descricaoF);
        linha(comum, r++, "Preço unitário (R$)", precoF);
        linha(comum, r++, "Peso unitário (kg)", pesoF);
        linha(comum, r++, "Quantidade em estoque", qtdF);
        linha(comum, r++, "Estoque mínimo", minF);
        linha(comum, r++, "Separação (min/un)", tempoF);

        linha(secPerecivel, 0, "Data de validade", validadeP);
        linha(secPerecivel, 1, "Temperatura (°C)", temperaturaF);

        linha(secAlimento, 0, "Categoria", categoriaF);
        linha(secAlimento, 1, "", organicoC);

        linha(secBebida, 0, "Volume (ml)", volumeF);
        linha(secBebida, 1, "", alcoolicaC);

        linha(secEletronico, 0, "Voltagem (V)", voltagemC);
        linha(secEletronico, 1, "Garantia (meses)", garantiaF);

        VBox corpo = new VBox(10, comum, secPerecivel, secAlimento, secBebida, secEletronico);
        corpo.setPadding(new Insets(4, 8, 4, 0));

        ScrollPane rolagem = new ScrollPane(corpo);
        rolagem.setFitToWidth(true);
        rolagem.setPrefViewportWidth(520);
        rolagem.setPrefViewportHeight(430);

        VBox raiz = new VBox(10, rolagem);
        raiz.setPrefWidth(560);
        return raiz;
    }

    private static GridPane novaGrade() {
        GridPane g = new GridPane();
        g.setHgap(12);
        g.setVgap(8);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(150);
        c1.setPrefWidth(160);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        c2.setFillWidth(true);
        g.getColumnConstraints().addAll(c1, c2);
        return g;
    }

    private static void linha(GridPane g, int row, String rotulo, Node campo) {
        Label l = new Label(rotulo);
        l.getStyleClass().add("field-label");
        g.add(l, 0, row);
        g.add(campo, 1, row);
        if (campo instanceof javafx.scene.layout.Region) {
            ((javafx.scene.layout.Region) campo).setMaxWidth(Double.MAX_VALUE);
        }
    }

    private void atualizarSecoes() {
        String t = tipo.getValue();
        boolean alimento = T_ALIMENTO.equals(t);
        boolean bebida = T_BEBIDA.equals(t);
        boolean eletronico = T_ELETRONICO.equals(t);
        mostrar(secPerecivel, alimento || bebida);
        mostrar(secAlimento, alimento);
        mostrar(secBebida, bebida);
        mostrar(secEletronico, eletronico);
        if (dialog.getDialogPane().getScene() != null && dialog.getDialogPane().getScene().getWindow() != null) {
            dialog.getDialogPane().getScene().getWindow().sizeToScene();
        }
    }

    private static void mostrar(Node n, boolean visivel) {
        n.setVisible(visivel);
        n.setManaged(visivel);
    }

    // ------------------------------------------------------------------ dados <-> campos

    private void preencher(Produto p) {
        nomeF.setText(p.getNome());
        descricaoF.setText(p.getDescricao());
        precoF.setText(UiUtil.num(p.getPrecoUnitario()));
        pesoF.setText(UiUtil.num(p.getPesoKg()));
        qtdF.setText(String.valueOf(p.getQuantidadeEstoque()));
        minF.setText(String.valueOf(p.getEstoqueMinimo()));
        tempoF.setText(String.valueOf(p.getTempoSeparacaoMinutos()));

        if (p instanceof ProdutoPerecivel) {
            ProdutoPerecivel pp = (ProdutoPerecivel) p;
            validadeP.setValue(pp.getDataValidade());
            temperaturaF.setText(UiUtil.num(pp.getTemperaturaConservacao()));
        }
        if (p instanceof Alimento) {
            Alimento a = (Alimento) p;
            tipo.setValue(T_ALIMENTO);
            categoriaF.setText(a.getCategoria());
            organicoC.setSelected(a.isOrganico());
        } else if (p instanceof Bebida) {
            Bebida b = (Bebida) p;
            tipo.setValue(T_BEBIDA);
            volumeF.setText(UiUtil.num(b.getVolumeMl()));
            alcoolicaC.setSelected(b.isAlcoolica());
        } else if (p instanceof Eletronico) {
            Eletronico e = (Eletronico) p;
            tipo.setValue(T_ELETRONICO);
            voltagemC.setValue(e.getVoltagem());
            garantiaF.setText(String.valueOf(e.getGarantiaMeses()));
        }
    }

    /** Lê o formulário e cria uma instância nova pelo construtor do domínio (que valida tudo). */
    private Produto construir() {
        String t = tipo.getValue();
        if (t == null) {
            throw new IllegalArgumentException("Selecione o tipo do produto.");
        }
        String nome = nomeF.getText();
        String descricao = descricaoF.getText();
        double preco = UiUtil.decimal(precoF, "Preço unitário");
        double peso = UiUtil.decimal(pesoF, "Peso unitário");
        int qtd = UiUtil.inteiro(qtdF, "Quantidade em estoque");
        int min = UiUtil.inteiro(minF, "Estoque mínimo");
        int tempo = UiUtil.inteiro(tempoF, "Tempo de separação");

        switch (t) {
            case T_ALIMENTO: {
                LocalDate validade = UiUtil.data(validadeP, true, "Data de validade");
                double temp = UiUtil.decimal(temperaturaF, "Temperatura de conservação");
                return new Alimento(nome, descricao, preco, peso, qtd, min, tempo, validade, temp,
                        categoriaF.getText(), organicoC.isSelected());
            }
            case T_BEBIDA: {
                LocalDate validade = UiUtil.data(validadeP, true, "Data de validade");
                double temp = UiUtil.decimal(temperaturaF, "Temperatura de conservação");
                double volume = UiUtil.decimal(volumeF, "Volume (ml)");
                return new Bebida(nome, descricao, preco, peso, qtd, min, tempo, validade, temp,
                        volume, alcoolicaC.isSelected());
            }
            case T_ELETRONICO: {
                Integer volts = voltagemC.getValue();
                if (volts == null) {
                    throw new IllegalArgumentException("Selecione a voltagem (110 ou 220).");
                }
                int garantia = UiUtil.inteiro(garantiaF, "Garantia (meses)");
                return new Eletronico(nome, descricao, preco, peso, qtd, min, tempo, volts, garantia);
            }
            default:
                throw new IllegalArgumentException("Tipo de produto desconhecido.");
        }
    }
}
