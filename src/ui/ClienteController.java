import java.util.ArrayList;
import java.util.List;

/**
 * Controlador do painel do cliente: armazéns, montagem e finalização de pedidos, histórico.
 * Sem dependência de javafx. Exceções de validação do domínio sobem para a tela.
 */
public class ClienteController {

    private final Cliente cliente;
    private final RepositorioSistema repo;

    public ClienteController(Cliente cliente, RepositorioSistema repo) {
        this.cliente = cliente;
        this.repo = repo;
    }

    public List<Armazem> armazens() {
        return repo.getArmazens();
    }

    public List<Produto> produtosDisponiveis(Armazem armazem) {
        return armazem.listarProdutosParaCliente(); // sem vencidos e sem estoque zero (RN04)
    }

    public Pedido novoPedido(Armazem armazem) {
        return new Pedido(cliente, armazem);
    }

    public void adicionarItem(Pedido pedido, Produto produto, int quantidade) {
        pedido.adicionarItem(produto, quantidade);
    }

    public void removerItem(Pedido pedido, int codigoProduto) {
        pedido.removerItem(codigoProduto);
    }

    /** Baixa o estoque, muda o status e registra o pedido no repositório (RN09). */
    public void finalizar(Pedido pedido) {
        pedido.finalizarPedido();
        repo.registrarPedido(pedido);
    }

    public List<Pedido> historico() {
        return new ArrayList<>(cliente.getPedidos());
    }

    public int numeroDo(Pedido pedido) {
        return cliente.getPedidos().indexOf(pedido) + 1;
    }
}
