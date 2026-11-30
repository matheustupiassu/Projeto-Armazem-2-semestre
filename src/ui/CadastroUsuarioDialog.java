import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * Tela de cadastro de usuário com escolha de perfil (Cliente ou Gerente do Armazém).
 * A criação é delegada a uma {@link Acao} (o controlador); erros de validação viram Alert
 * e o diálogo permanece aberto com os dados digitados.
 */
public class CadastroUsuarioDialog {

    /** Contrato implementado pelo controlador: cria e registra o usuário. */
    public interface Acao {
        Usuario criar(boolean gerente, String nome, String email, String senha);
    }

    private static final String P_CLIENTE = "Cliente";
    private static final String P_GERENTE = "Gerente do Armazém";

    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final ComboBox<String> perfil = new ComboBox<>();
    private final TextField nomeF = new TextField();
    private final TextField emailF = new TextField();
    private final PasswordField senhaF = new PasswordField();
    private final PasswordField confirmaF = new PasswordField();
    private Usuario criado;

    public CadastroUsuarioDialog(Stage owner, String css, Acao acao) {
        dialog.setTitle("Criar conta");
        dialog.setHeaderText("Criar conta");
        ButtonType confirmar = new ButtonType("Criar conta", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmar, ButtonType.CANCEL);

        perfil.getItems().addAll(P_CLIENTE, P_GERENTE);
        perfil.getSelectionModel().selectFirst();
        perfil.setMaxWidth(Double.MAX_VALUE);
        nomeF.setPromptText("Mínimo 3 caracteres");
        emailF.setPromptText("voce@email.com");
        senhaF.setPromptText("Mínimo 6 caracteres");
        confirmaF.setPromptText("Repita a senha");

        GridPane g = new GridPane();
        g.setHgap(12);
        g.setVgap(8);
        g.setPadding(new Insets(4, 0, 0, 0));
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(110);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        c2.setPrefWidth(280);
        g.getColumnConstraints().addAll(c1, c2);
        linha(g, 0, "Perfil", perfil);
        linha(g, 1, "Nome", nomeF);
        linha(g, 2, "E-mail", emailF);
        linha(g, 3, "Senha", senhaF);
        linha(g, 4, "Confirmar senha", confirmaF);
        dialog.getDialogPane().setContent(g);
        UiUtil.prepararDialogo(dialog, owner, css, confirmar);

        Node ok = dialog.getDialogPane().lookupButton(confirmar);
        ok.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                if (!senhaF.getText().equals(confirmaF.getText())) {
                    throw new IllegalArgumentException("As senhas não conferem.");
                }
                criado = acao.criar(P_GERENTE.equals(perfil.getValue()),
                        nomeF.getText(), emailF.getText(), senhaF.getText());
            } catch (IllegalArgumentException | IllegalStateException ex) {
                UiUtil.alertaErro(dialog.getDialogPane().getScene().getWindow(), css,
                        "Não foi possível criar a conta", ex.getMessage());
                ev.consume();
            }
        });
    }

    public Optional<Usuario> mostrar() {
        dialog.showAndWait();
        return Optional.ofNullable(criado);
    }

    private static void linha(GridPane g, int row, String rotulo, javafx.scene.layout.Region campo) {
        Label l = new Label(rotulo);
        l.getStyleClass().add("field-label");
        g.add(l, 0, row);
        g.add(campo, 1, row);
        campo.setMaxWidth(Double.MAX_VALUE);
    }
}
