import java.io.Serializable;
import java.util.ArrayList;

public class Pedido implements Serializable {
    private static final long serialVersionUID = 67;

    private Cliente cliente;
    private Armazem armazem;
    private ArrayList<ItemPedido> itens;
    private String status;

    public Pedido() {
        this.itens = new ArrayList<>();
        this.status = "ABERTO";
    }

    public Pedido(Cliente cliente, Armazem armazem) {
        setCliente(cliente);
        setArmazem(armazem);
        this.itens = new ArrayList<>();
        this.status = "ABERTO";
    }

    public void adicionarItem(Produto produto, int quantidade) {
        if (!"ABERTO".equals(status)) {
            throw new IllegalStateException("Pedido já finalizado não pode ser alterado.");
        }
        if (produto == null) {
            throw new IllegalArgumentException("Produto inválido.");
        }
        if (produto instanceof ProdutoPerecivel && ((ProdutoPerecivel) produto).isVencido()) {
            throw new IllegalArgumentException("Produto vencido não pode ser adicionado ao pedido: " + produto.getNome());
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }

        for (ItemPedido item : itens) {
            if (item.getProduto().getCodigo() == produto.getCodigo()) {
                int novaQuantidade = item.getQuantidade() + quantidade;
                item.setQuantidade(novaQuantidade);
                return;
            }
        }

        itens.add(new ItemPedido(produto, quantidade));
    }

    public void removerItem(int codigoProduto) {
        if (!"ABERTO".equals(status)) {
            throw new IllegalStateException("Pedido já finalizado não pode ser alterado.");
        }
        itens.removeIf(item -> item.getProduto().getCodigo() == codigoProduto);
    }

    public double calcularTotal() {
        double total = 0.0;
        for (ItemPedido item : itens) {
            total += item.calcularValorItem();
        }
        return total;
    }

    public int calcularTempoEspera() {
        int tempo = 0;
        for (ItemPedido item : itens) {
            tempo += item.calcularTempoSeparacao();
        }
        return tempo;
    }

    public void finalizarPedido() {
        if (!"ABERTO".equals(status)) {
            throw new IllegalStateException("Este pedido já foi finalizado.");
        }
        if (itens.isEmpty()) {
            throw new IllegalStateException("Pedido vazio não pode ser finalizado.");
        }

        // 1. Valida o estoque de TODOS os itens antes de efetuar qualquer baixa
        for (ItemPedido item : itens) {
            Produto p = item.getProduto();
            if (p instanceof ProdutoPerecivel && ((ProdutoPerecivel) p).isVencido()) {
                throw new IllegalStateException("Não é possível finalizar: o produto '" + p.getNome() + "' está vencido.");
            }
            if (item.getQuantidade() > p.getQuantidadeEstoque()) {
                throw new IllegalStateException(
                        "Estoque insuficiente para o item '" + p.getNome()
                        + "'. Solicitado: " + item.getQuantidade()
                        + ", disponível: " + p.getQuantidadeEstoque() + ".");
            }
        }

        // 2. Efetua a baixa atômica no estoque
        for (ItemPedido item : itens) {
            item.getProduto().baixarEstoque(item.getQuantidade());
        }

        this.status = "FINALIZADO";
        if (this.cliente != null) {
            this.cliente.adicionarPedido(this);
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo.");
        }
        this.cliente = cliente;
    }

    public Armazem getArmazem() {
        return armazem;
    }

    public void setArmazem(Armazem armazem) {
        if (armazem == null) {
            throw new IllegalArgumentException("Armazém não pode ser nulo.");
        }
        this.armazem = armazem;
    }

    public ArrayList<ItemPedido> getItens() {
        return itens;
    }

    public String getStatus() {
        return status;
    }
}
