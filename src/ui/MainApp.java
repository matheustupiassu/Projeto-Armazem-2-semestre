import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Optional;

/**
 * Janela principal: tela de acesso (login, criar conta, dados de demonstração, arquivos .dat)
 * e moldura da sessão (cabeçalho + painel do perfil).
 *
 * Fica na pasta ui/ mas SEM declaração de pacote: o domínio está no pacote padrão
 * e o Java não permite que um pacote nomeado importe classes do pacote padrão.
 * Regras e operações ficam nos controladores (SistemaController, GerenteController,
 * ClienteController); esta classe só monta telas e trata eventos.
 */
public class MainApp extends Application {

    private static final String CSS_CLASSPATH = "/styles/flat-green-white.css";
    private static final String CSS_ARQUIVO = "resources/styles/flat-green-white.css";

    private final SistemaController sistema = new SistemaController();

    private Stage stage;
    private BorderPane raiz;
    private Label statusLabel;
    private String cssUrl;

    // Controles da tela de acesso
    private TextField emailField;
    private PasswordField senhaField;
    private Label resumoLabel;
    private VBox demoBox;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.cssUrl = localizarCss();

        statusLabel = new Label();
        HBox statusBar = new HBox(statusLabel);
        statusBar.getStyleClass().add("status-bar");

        raiz = new BorderPane();
        raiz.setBottom(statusBar);

        Scene scene = new Scene(raiz, 1000, 660);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl);
        }

        stage.setTitle("Gestão de Armazéns");
        stage.setMinWidth(900);
        stage.setMinHeight(580);
        stage.setScene(scene);

        mostrarTelaAcesso();
        carregarArquivoPadraoSilencioso();
        stage.show();
    }

    // =====================================================================
    //  Tela de acesso
    // =====================================================================

    private void mostrarTelaAcesso() {
        raiz.setCenter(construirTelaAcesso());
        atualizarResumo();
        emailField.requestFocus();
    }

    private Node construirTelaAcesso() {
        // ---- Painel de marca ----
        Label titulo = new Label("Gestão de Armazéns");
        titulo.getStyleClass().add("brand-title");
        titulo.setWrapText(true);

        Label subtitulo = new Label("Controle de estoque, validade e pedidos em um só lugar.");
        subtitulo.getStyleClass().add("brand-subtitle");
        subtitulo.setWrapText(true);

        Region divisor = new Region();
        divisor.getStyleClass().add("brand-divider");

        Label nota = new Label("Os dados ficam em arquivo .dat no seu computador.");
        nota.getStyleClass().add("brand-note");
        nota.setWrapText(true);

        VBox marca = new VBox(16, titulo, subtitulo, divisor, nota);
        marca.getStyleClass().add("brand-panel");
        marca.setAlignment(Pos.CENTER_LEFT);
        marca.setPrefWidth(340);
        marca.setMinWidth(300);
        marca.setMaxWidth(340);

        // ---- Login ----
        Label tituloForm = new Label("Entrar");
        tituloForm.getStyleClass().add("form-title");

        emailField = new TextField();
        emailField.setPromptText("voce@email.com");
        senhaField = new PasswordField();
        senhaField.setPromptText("Sua senha");
        senhaField.setOnAction(e -> tentarLogin());
        emailField.setOnAction(e -> senhaField.requestFocus());

        Button entrar = new Button("Entrar");
        entrar.getStyleClass().addAll("button", "button-primary");
        entrar.setMaxWidth(Double.MAX_VALUE);
        entrar.setDefaultButton(true);
        entrar.setOnAction(e -> tentarLogin());

        Button criarConta = new Button("Criar conta");
        criarConta.getStyleClass().addAll("button", "button-outline");
        criarConta.setMaxWidth(Double.MAX_VALUE);
        criarConta.setOnAction(e -> abrirCadastroUsuario());

        // ---- Dados e arquivos ----
        Label tituloDados = new Label("Dados do sistema");
        tituloDados.getStyleClass().add("section-title");

        Button demo = new Button("Carregar dados de demonstração");
        demo.getStyleClass().addAll("button", "button-outline");
        demo.setOnAction(e -> carregarDemonstracao());

        Button abrir = new Button("Abrir .dat…");
        abrir.getStyleClass().addAll("button", "button-outline");
        abrir.setOnAction(e -> escolherEAbrirArquivo());

        Button salvar = new Button("Salvar .dat…");
        salvar.getStyleClass().addAll("button", "button-outline");
        salvar.setOnAction(e -> escolherESalvarArquivo());

        resumoLabel = new Label();
        resumoLabel.getStyleClass().add("hint");

        // ---- Atalhos das contas de demonstração (aparecem só se a demonstração estiver carregada) ----
        Label demoTitulo = new Label("Contas de demonstração");
        demoTitulo.getStyleClass().add("field-label");
        Button chipCliente = new Button("Cliente (Ana)");
        chipCliente.getStyleClass().addAll("button", "button-chip");
        chipCliente.setOnAction(e -> preencher(DemoData.CLIENTE_EMAIL, DemoData.CLIENTE_SENHA));
        Button chipGerente = new Button("Gerente (Carlos)");
        chipGerente.getStyleClass().addAll("button", "button-chip");
        chipGerente.setOnAction(e -> preencher(DemoData.GERENTE_EMAIL, DemoData.GERENTE_SENHA));
        demoBox = new VBox(6, demoTitulo, new HBox(8, chipCliente, chipGerente));
        demoBox.getStyleClass().add("card-focus");

        VBox form = new VBox(10,
                tituloForm,
                rotulo("E-mail"), emailField,
                rotulo("Senha"), senhaField,
                entrar, criarConta,
                espaco(6), linha(), espaco(2),
                tituloDados, demo, new HBox(8, abrir, salvar), resumoLabel,
                demoBox);
        form.setMaxWidth(400);
        form.setAlignment(Pos.CENTER_LEFT);

        StackPane lado = new StackPane(form);
        lado.getStyleClass().add("form-pane");
        HBox.setHgrow(lado, Priority.ALWAYS);

        return new HBox(marca, lado);
    }

    private void preencher(String email, String senha) {
        emailField.setText(email);
        senhaField.setText(senha);
        senhaField.requestFocus();
    }

    private void tentarLogin() {
        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String senha = senhaField.getText() == null ? "" : senhaField.getText();
        if (email.isEmpty() || senha.isEmpty()) {
            falha("Acesso", "Informe e-mail e senha.");
            return;
        }
        try {
            Usuario usuario = sistema.autenticar(email, senha);
            if (usuario == null) {
                falha("Acesso", "E-mail ou senha incorretos. Confira os dados e tente de novo.");
                return;
            }
            statusOk("Bem-vindo(a), " + usuario.getNome() + ".");
            mostrarSessao(usuario);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            falha("Acesso", ex.getMessage());
        }
    }

    private void abrirCadastroUsuario() {
        CadastroUsuarioDialog dlg = new CadastroUsuarioDialog(stage, cssUrl,
                (gerente, nome, email, senha) -> gerente
                        ? sistema.cadastrarGerente(nome, email, senha)
                        : sistema.cadastrarCliente(nome, email, senha));
        dlg.mostrar().ifPresent(u -> {
            atualizarResumo();
            preencher(u.getEmail(), "");
            statusOk("Conta criada para " + u.getNome() + ". Informe a senha para entrar.");
            UiUtil.alertaInfo(stage, cssUrl, "Conta criada",
                    "Conta criada com sucesso. Use o e-mail e a senha cadastrados para entrar.");
        });
    }

    // =====================================================================
    //  Sessão (cabeçalho + painel do perfil)
    // =====================================================================

    private void mostrarSessao(Usuario usuario) {
        String papel = usuario instanceof GerenteArmazem ? "Gerente de armazém"
                : usuario instanceof Cliente ? "Cliente" : "Usuário";

        Label titulo = new Label(usuario.getNome());
        titulo.getStyleClass().add("app-header-title");
        Label sub = new Label(usuario.getEmail());
        sub.getStyleClass().add("app-header-sub");
        VBox identidade = new VBox(2, titulo, sub);

        Label badge = new Label(papel);
        badge.getStyleClass().add("badge");

        Region folga = new Region();
        HBox.setHgrow(folga, Priority.ALWAYS);

        Button salvar = new Button("Salvar");
        salvar.getStyleClass().addAll("button", "button-light");
        salvar.setOnAction(e -> gravar(sistema.getArquivoAtual()));
        Button sair = new Button("Sair");
        sair.getStyleClass().addAll("button", "button-light");
        sair.setOnAction(e -> {
            statusOk("Sessão encerrada.");
            mostrarTelaAcesso();
        });

        HBox cabecalho = new HBox(12, identidade, badge, folga, salvar, sair);
        cabecalho.setAlignment(Pos.CENTER_LEFT);
        cabecalho.getStyleClass().add("app-header");

        BorderPane sessao = new BorderPane();
        sessao.setTop(cabecalho);
        sessao.setCenter(construirPainel(usuario));
        raiz.setCenter(sessao);
    }

    private Node construirPainel(Usuario usuario) {
        if (usuario instanceof GerenteArmazem) {
            GerenteArmazem gerente = (GerenteArmazem) usuario;
            if (gerente.getArmazem() != null) {
                return new GerentePanel(new GerenteController(gerente.getArmazem()), stage, cssUrl,
                        this::statusOk, this::statusErro).getView();
            }
            // Gerente recém-cadastrado: primeiro cadastra o armazém, depois abre o painel
            return new CadastroArmazemPanel(sistema, gerente, stage, cssUrl,
                    () -> mostrarSessao(gerente), this::statusOk, this::statusErro).getView();
        }
        if (usuario instanceof Cliente) {
            return new ClientePanel(new ClienteController((Cliente) usuario, sistema.getRepo()), stage, cssUrl,
                    this::statusOk, this::statusErro).getView();
        }
        return new Label("Não há painel disponível para este tipo de usuário.");
    }

    // =====================================================================
    //  Demonstração e persistência
    // =====================================================================

    private void carregarDemonstracao() {
        if (sistema.haDados()) {
            Optional<ButtonType> r = confirmacao("Substituir dados",
                    "Os dados atuais em memória serão substituídos pelos dados de demonstração. Continuar?");
            if (r.isEmpty() || r.get() != ButtonType.OK) {
                return;
            }
        }
        try {
            sistema.carregarDemonstracao();
            statusOk("Dados de demonstração carregados.");
            atualizarResumo();
            preencher(DemoData.CLIENTE_EMAIL, DemoData.CLIENTE_SENHA);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            falha("Dados de demonstração", "Não foi possível criar os dados: " + ex.getMessage());
        }
    }

    /** Ao abrir o app: se o arquivo padrão existir, carrega sem incomodar com diálogos. */
    private void carregarArquivoPadraoSilencioso() {
        File f = sistema.getArquivoAtual();
        if (!f.isFile()) {
            statusOk("Nenhum arquivo de dados encontrado. Carregue a demonstração, abra um .dat ou crie uma conta.");
            return;
        }
        if (lerArquivo(f, false)) {
            statusOk("Dados carregados de " + f.getName() + ".");
        }
    }

    private void escolherEAbrirArquivo() {
        File f = criarFileChooser("Abrir arquivo de dados").showOpenDialog(stage);
        if (f != null && lerArquivo(f, true)) {
            statusOk("Dados carregados de " + f.getName() + ".");
        }
    }

    private boolean lerArquivo(File f, boolean mostrarDialogoErro) {
        try {
            sistema.carregar(f);
            atualizarResumo();
            return true;
        } catch (IOException | ClassNotFoundException | ClassCastException ex) {
            String msg = "Não foi possível ler \"" + f.getName() + "\". O arquivo pode estar corrompido "
                    + "ou ter sido gerado por outra versão. Detalhe: " + ex.getMessage();
            if (mostrarDialogoErro) {
                falha("Abrir arquivo", msg);
            } else {
                statusErro(msg);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            if (mostrarDialogoErro) {
                falha("Abrir arquivo", ex.getMessage());
            } else {
                statusErro(ex.getMessage());
            }
        }
        return false;
    }

    private void escolherESalvarArquivo() {
        FileChooser fc = criarFileChooser("Salvar arquivo de dados");
        fc.setInitialFileName(sistema.getArquivoAtual().getName());
        File f = fc.showSaveDialog(stage);
        if (f == null) {
            return;
        }
        if (!f.getName().toLowerCase().endsWith(".dat")) {
            f = new File(f.getParentFile(), f.getName() + ".dat");
        }
        gravar(f);
    }

    private void gravar(File f) {
        try {
            sistema.salvar(f);
            statusOk("Dados salvos em " + f.getName() + ".");
            UiUtil.alertaInfo(stage, cssUrl, "Dados salvos", "Alterações salvas em " + f.getName() + ".");
        } catch (IOException ex) {
            falha("Salvar dados", "Não foi possível salvar em \"" + f.getPath() + "\": " + ex.getMessage());
        }
    }

    private FileChooser criarFileChooser(String titulo) {
        FileChooser fc = new FileChooser();
        fc.setTitle(titulo);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Dados do sistema (*.dat)", "*.dat"));
        File dir = sistema.getArquivoAtual().getAbsoluteFile().getParentFile();
        if (dir != null && dir.isDirectory()) {
            fc.setInitialDirectory(dir);
        }
        return fc;
    }

    // =====================================================================
    //  Utilitários de UI
    // =====================================================================

    private void atualizarResumo() {
        if (resumoLabel == null) {
            return;
        }
        resumoLabel.setText(sistema.resumo());
        boolean temDemo = sistema.temDemo();
        demoBox.setVisible(temDemo);
        demoBox.setManaged(temDemo);
    }

    /** Erro: barra de status + Alert. */
    private void falha(String titulo, String msg) {
        statusErro(msg);
        UiUtil.alertaErro(stage, cssUrl, titulo, msg);
    }

    private void statusOk(String msg) {
        definirStatus(msg, "status-ok");
    }

    private void statusErro(String msg) {
        definirStatus(msg, "status-error");
    }

    private void definirStatus(String msg, String classe) {
        statusLabel.getStyleClass().removeAll("status-ok", "status-error", "status-warn");
        statusLabel.getStyleClass().add(classe);
        statusLabel.setText(msg);
    }

    private Optional<ButtonType> confirmacao(String titulo, String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.OK, ButtonType.CANCEL);
        a.setTitle(titulo);
        a.setHeaderText(titulo);
        a.initOwner(stage);
        if (cssUrl != null) {
            a.getDialogPane().getStylesheets().add(cssUrl);
        }
        return a.showAndWait();
    }

    private Label rotulo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("field-label");
        return l;
    }

    private Region linha() {
        Region r = new Region();
        r.getStyleClass().add("divider");
        return r;
    }

    private Region espaco(double h) {
        Region r = new Region();
        r.setMinHeight(h);
        r.setPrefHeight(h);
        return r;
    }

    /** Procura o CSS no classpath (/styles/...) e, se não achar, na pasta resources/ do projeto. */
    private String localizarCss() {
        URL url = MainApp.class.getResource(CSS_CLASSPATH);
        if (url != null) {
            return url.toExternalForm();
        }
        File f = new File(CSS_ARQUIVO);
        if (f.isFile()) {
            return f.toURI().toString();
        }
        System.err.println("Aviso: flat-green-white.css não encontrado; a interface usará o tema padrão.");
        return null;
    }
}
