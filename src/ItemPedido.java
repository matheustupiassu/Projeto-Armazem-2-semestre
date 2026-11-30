import java.io.Serializable;

public class ItemPedido implements Serializable {
    private static final long serialVersionUID = 67;

    private Produto produto;
    private int quantidade;

    public ItemPedido() {
    }

    public ItemPedido(Produto produto, int quantidade) {
        setProduto(produto);
        setQuantidade(quantidade);
    }

    public double calcularTaxaEmbalagemUnitaria() {
        if (produto instanceof Fragil) {
            return ((Fragil) produto).getTaxaEmbalagemEspecial();
        }
        return 0.0;
    }

    public double calcularValorItem() {
        double unitarioComTaxas = produto.getPrecoUnitario()
                + produto.calcularTaxaManuseio()
                + calcularTaxaEmbalagemUnitaria();
        return unitarioComTaxas * quantidade;
    }

    public int calcularTempoSeparacao() {
        return produto.getTempoSeparacaoMinutos() * quantidade;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        this.produto = produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        if (produto != null && quantidade > produto.getQuantidadeEstoque()) {
            throw new IllegalArgumentException(
                    "Quantidade solicitada (" + quantidade + ") excede o estoque disponível ("
                    + produto.getQuantidadeEstoque() + ") de " + produto.getNome() + ".");
        }
        this.quantidade = quantidade;
    }
}
