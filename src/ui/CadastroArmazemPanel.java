import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.function.Consumer;

/**
 * Tela de Cadastro do Armazém, mostrada ao gerente que ainda não tem armazém vinculado.
 * Coleta nome, endereço (rua, número, cidade) e capacidade máxima (kg) e delega ao controlador.
 */
public class CadastroArmazemPanel {

    private final SistemaController sistema;
    private final GerenteArmazem gerente;
    private final Stage owner;
    private final String css;
    private final Runnable aoCadastrar;
    private final Consumer<String> statusOk;
    private final Consumer<String> statusErro;

    private final TextField nomeF = new TextField();
    private final TextField ruaF = new TextField();
    private final TextField numeroF = new TextField();
    private final TextField cidadeF = new TextField();
    private final TextField capacidadeF = new TextField();
    private final StackPane view = new StackPane();

    public CadastroArmazemPanel(SistemaController sistema, GerenteArmazem gerente, Stage owner, String css,
                                Runnable aoCadastrar, Consumer<String> statusOk, Consumer<String> statusErro) {
        this.sistema = sistema;
        this.gerente = gerente;
        this.owner = owner;
        this.css = css;
        this.aoCadastrar = aoCadastrar;
        this.statusOk = statusOk;
        this.statusErro = statusErro;
        construir();
    }

    public Node getView() {
        return view;
    }

    private void construir() {
        Label titulo = new Label("Cadastro do armazém");
        titulo.getStyleClass().add("form-title");
        Label dica = new Label("Você ainda não tem um armazém vinculado. Cadastre o seu para começar a gerenciar o estoque.");
        dica.getStyleClass().add("hint");
        dica.setWrapText(true);

        nomeF.setPromptText("Mínimo 3 caracteres");
        ruaF.setPromptText("Mínimo 3 caracteres");
        numeroF.setPromptText("Ex.: 100");
        cidadeF.setPromptText("Mínimo 3 caracteres");
        capacidadeF.setPromptText("Ex.: 500");
        capacidadeF.setOnAction(e -> cadastrar());

        Button cadastrar = new Button("Cadastrar armazém");
        cadastrar.getStyleClass().addAll("button", "button-primary");
        cadastrar.setMaxWidth(Double.MAX_VALUE);
        cadastrar.setOnAction(e -> cadastrar());

        VBox card = new VBox(8, titulo, dica,
                rotulo("Nome do armazém"), nomeF,
                rotulo("Rua"), ruaF,
                rotulo("Número"), numeroF,
                rotulo("Cidade"), cidadeF,
                rotulo("Capacidade máxima (kg)"), capacidadeF,
                cadastrar);
        card.getStyleClass().add("card");
        card.setMaxWidth(480);
        card.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        view.getChildren().add(card);
        view.setAlignment(Pos.CENTER);
        view.setPadding(new javafx.geometry.Insets(24));
    }

    private void cadastrar() {
        try {
            double capacidade = UiUtil.decimal(capacidadeF, "Capacidade máxima");
            Armazem a = sistema.cadastrarArmazem(gerente, nomeF.getText(), ruaF.getText(),
                    numeroF.getText(), cidadeF.getText(), capacidade);
            statusOk.accept("Armazém cadastrado: " + a.getNome() + ".");
            UiUtil.alertaInfo(owner, css, "Armazém cadastrado",
                    "O armazém \"" + a.getNome() + "\" foi cadastrado. Agora você já pode adicionar produtos.");
            aoCadastrar.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            statusErro.accept(ex.getMessage());
            UiUtil.alertaErro(owner, css, "Dados inválidos", ex.getMessage());
        }
    }

    private static Label rotulo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("field-label");
        return l;
    }
}
