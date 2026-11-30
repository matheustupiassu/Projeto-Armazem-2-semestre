import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * Controlador geral: autenticação, cadastros, persistência e dados de demonstração.
 * Não importa nada de javafx; apenas delega ao modelo (RepositorioSistema e entidades).
 * Os métodos lançam as exceções de validação do domínio para a tela exibir.
 */
public class SistemaController {

    public static final String ARQUIVO_PADRAO = "dados_armazem.dat";

    private RepositorioSistema repo = new RepositorioSistema();
    private File arquivoAtual = new File(ARQUIVO_PADRAO);

    public RepositorioSistema getRepo() {
        return repo;
    }

    public File getArquivoAtual() {
        return arquivoAtual;
    }

    // ---------- Acesso e cadastros ----------

    public Usuario autenticar(String email, String senha) {
        return repo.autenticar(email, senha);
    }

    public Usuario cadastrarCliente(String nome, String email, String senha) {
        Cliente c = new Cliente(nome, email, senha);
        repo.adicionarUsuario(c);
        return c;
    }

    /** O gerente nasce sem armazém; ele o cadastra no primeiro acesso. */
    public Usuario cadastrarGerente(String nome, String email, String senha) {
        GerenteArmazem g = new GerenteArmazem(nome, email, senha);
        repo.adicionarUsuario(g);
        return g;
    }

    public Armazem cadastrarArmazem(GerenteArmazem gerente, String nome, String rua, String numero,
                                    String cidade, double capacidadeKg) {
        Armazem a = new Armazem(nome, rua, numero, cidade, capacidadeKg);
        gerente.setArmazem(a);
        repo.adicionarArmazem(a);
        return a;
    }

    // ---------- Demonstração e persistência ----------

    public boolean haDados() {
        return !repo.getUsuarios().isEmpty() || !repo.getArmazens().isEmpty();
    }

    public boolean temDemo() {
        return repo.autenticar(DemoData.CLIENTE_EMAIL, DemoData.CLIENTE_SENHA) != null
                && repo.autenticar(DemoData.GERENTE_EMAIL, DemoData.GERENTE_SENHA) != null;
    }

    public String resumo() {
        return repo.getUsuarios().size() + " usuário(s), " + repo.getArmazens().size()
                + " armazém(ns), " + repo.getPedidos().size() + " pedido(s) em memória.";
    }

    /** Monta num repositório novo e só troca se tudo deu certo. */
    public void carregarDemonstracao() {
        repo = DemoData.criar();
    }

    /** Lê para um repositório novo; o atual só é substituído se a leitura funcionar. */
    public void carregar(File f) throws IOException, ClassNotFoundException {
        if (!f.isFile()) {
            throw new FileNotFoundException("Arquivo não encontrado: " + f.getPath());
        }
        RepositorioSistema novo = new RepositorioSistema();
        novo.carregarDados(f.getPath());
        repo = novo;
        arquivoAtual = f;
    }

    public void salvar(File f) throws IOException {
        repo.salvarDados(f.getPath());
        arquivoAtual = f;
    }
}
