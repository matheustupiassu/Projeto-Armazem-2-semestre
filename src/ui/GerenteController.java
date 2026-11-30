import java.time.LocalDate;

/**
 * Controlador do painel do gerente: cada método delega uma operação ao Armazem.
 * Sem dependência de javafx. Exceções de validação do domínio sobem para a tela.
 */
public class GerenteController {

    private final Armazem armazem;

    public GerenteController(Armazem armazem) {
        if (armazem == null) {
            throw new IllegalArgumentException("Armazém não pode ser nulo.");
        }
        this.armazem = armazem;
    }

    public Armazem getArmazem() {
        return armazem;
    }

    public void adicionarProduto(Produto produto) {
        armazem.adicionarProduto(produto); // gera o código sequencial (RN02) e valida capacidade (RN03)
    }

    public void atualizarProduto(int codigo, Produto novo) {
        novo.setCodigo(codigo);
        armazem.atualizarProduto(novo);
    }

    public void removerProduto(int codigo) {
        armazem.removerProduto(codigo);
    }

    /** Com novaValidade não nula usa a sobrecarga de perecíveis; senão, o reabastecimento simples. */
    public void reabastecer(int codigo, int quantidade, LocalDate novaValidade) {
        if (novaValidade != null) {
            armazem.reabastecerProduto(codigo, quantidade, novaValidade);
        } else {
            armazem.reabastecerProduto(codigo, quantidade);
        }
    }
}
