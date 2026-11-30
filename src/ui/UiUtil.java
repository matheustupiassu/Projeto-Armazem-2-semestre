import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Funções auxiliares da camada gráfica. Não depende de estado e não altera o domínio. */
final class UiUtil {

    static final Locale BR = Locale.forLanguageTag("pt-BR");
    static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private UiUtil() {
    }

    // ---------- Formatação ----------

    static String moeda(double v) {
        return String.format(BR, "R$ %.2f", v);
    }

    static String kg(double v) {
        return String.format(BR, "%.2f kg", v);
    }

    static String data(LocalDate d) {
        return d == null ? "-" : DATA.format(d);
    }

    /** Número para campo de texto, com vírgula decimal e sem zeros à direita. */
    static String num(double v) {
        return BigDecimal.valueOf(v).stripTrailingZeros().toPlainString().replace('.', ',');
    }

    // ---------- Leitura de campos (lançam IllegalArgumentException com mensagem clara) ----------

    static double decimal(TextField f, String campo) {
        String t = f.getText() == null ? "" : f.getText().trim().replace(',', '.');
        if (t.isEmpty()) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }
        try {
            double v = Double.parseDouble(t);
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                throw new NumberFormatException();
            }
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + ": informe um número válido (ex.: 12,50).");
        }
    }

    static int inteiro(TextField f, String campo) {
        String t = f.getText() == null ? "" : f.getText().trim();
        if (t.isEmpty()) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + ": informe um número inteiro.");
        }
    }

    /** Lê a data digitada no editor do DatePicker (assim não depende do foco/commit). */
    static LocalDate data(DatePicker dp, boolean obrigatoria, String campo) {
        String txt = dp.getEditor().getText();
        if (txt == null || txt.trim().isEmpty()) {
            if (obrigatoria) {
                throw new IllegalArgumentException(campo + " é obrigatória (formato dd/mm/aaaa).");
            }
            return null;
        }
        LocalDate d = dp.getConverter().fromString(txt);
        if (d == null) {
            throw new IllegalArgumentException(campo + " inválida. Use o formato dd/mm/aaaa.");
        }
        return d;
    }

    static void configurarData(DatePicker dp) {
        dp.setPromptText("dd/mm/aaaa");
        dp.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate d) {
                return d == null ? "" : DATA.format(d);
            }

            @Override
            public LocalDate fromString(String s) {
                if (s == null || s.trim().isEmpty()) {
                    return null;
                }
                try {
                    return LocalDate.parse(s.trim(), DATA);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
    }

    // ---------- Diálogos ----------

    static Label criarErroInline() {
        Label l = new Label();
        l.getStyleClass().add("message-error");
        l.setWrapText(true);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setVisible(false);
        l.setManaged(false);
        return l;
    }

    static void mostrarErro(Label l, String msg) {
        l.setText(msg);
        l.setVisible(true);
        l.setManaged(true);
    }

    static void limparErro(Label l) {
        l.setVisible(false);
        l.setManaged(false);
    }

    /** Alerta de erro (usado para validações e falhas do domínio). */
    static void alertaErro(Window owner, String css, String titulo, String msg) {
        mostrarAlerta(Alert.AlertType.ERROR, owner, css, titulo, msg);
    }

    /** Alerta de confirmação/aviso de sucesso. */
    static void alertaInfo(Window owner, String css, String titulo, String msg) {
        mostrarAlerta(Alert.AlertType.INFORMATION, owner, css, titulo, msg);
    }

    private static void mostrarAlerta(Alert.AlertType tipo, Window owner, String css, String titulo, String msg) {
        Alert a = new Alert(tipo, msg, ButtonType.OK);
        a.setTitle(titulo);
        a.setHeaderText(titulo);
        if (owner != null) {
            a.initOwner(owner);
        }
        if (css != null) {
            a.getDialogPane().getStylesheets().add(css);
        }
        a.showAndWait();
    }

    /** Aplica dono, CSS e classes dos botões (primário no confirmar, contorno nos demais). */
    static void prepararDialogo(Dialog<?> d, Stage owner, String css, ButtonType confirmar) {
        if (owner != null) {
            d.initOwner(owner);
        }
        if (css != null) {
            d.getDialogPane().getStylesheets().add(css);
        }
        for (ButtonType bt : d.getDialogPane().getButtonTypes()) {
            javafx.scene.Node n = d.getDialogPane().lookupButton(bt);
            if (n != null) {
                n.getStyleClass().add(bt == confirmar ? "button-primary" : "button-outline");
            }
        }
    }
}
