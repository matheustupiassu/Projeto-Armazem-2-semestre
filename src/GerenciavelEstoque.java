import java.util.ArrayList;

public interface GerenciavelEstoque {
    void adicionarProduto(Produto produto);
    void atualizarProduto(Produto produtoAtualizado);
    void removerProduto(int codigo);
    Produto buscarProduto(int codigo);
    ArrayList<Produto> getProdutos();
}
