import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

public class Armazem implements GerenciavelEstoque, Serializable {
    private static final long serialVersionUID = 67;

    private String nome;
    private Endereco endereco;
    private double capacidadeMaximaKg;
    private ArrayList<Produto> produtos;
    private int proximoCodigo;

    public Armazem() {
        this.endereco = new Endereco();
        this.produtos = new ArrayList<>();
        this.proximoCodigo = 1;
    }

    public Armazem(String nome, String rua, String numero, String cidade, double capacidadeMaximaKg) {
        this.produtos = new ArrayList<>();
        this.proximoCodigo = 1;
        setNome(nome);
        this.endereco = new Endereco(rua, numero, cidade);
        setCapacidadeMaximaKg(capacidadeMaximaKg);
    }

    public double calcularPesoOcupado() {
        double pesoAtual = 0.0;
        for (Produto p : produtos) {
            pesoAtual += p.getPesoTotal();
        }
        return pesoAtual;
    }

    public double calcularEspacoDisponivel() {
        return capacidadeMaximaKg - calcularPesoOcupado();
    }

    @Override
    public void adicionarProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto inválido.");
        }
        double disponivel = calcularEspacoDisponivel();
        if (produto.getPesoTotal() > disponivel) {
            throw new IllegalArgumentException(String.format(
                    "Capacidade excedida. Espaço disponível: %.2f kg.", disponivel));
        }
        produto.setCodigo(proximoCodigo++);
        produtos.add(produto);
    }

    @Override
    public void atualizarProduto(Produto produtoAtualizado) {
        if (produtoAtualizado == null) {
            throw new IllegalArgumentException("Produto inválido.");
        }
        int indice = -1;
        for (int i = 0; i < produtos.size(); i++) {
            if (produtos.get(i).getCodigo() == produtoAtualizado.getCodigo()) {
                indice = i;
                break;
            }
        }
        if (indice == -1) {
            throw new IllegalArgumentException("Produto com código " + produtoAtualizado.getCodigo() + " não encontrado.");
        }

        Produto antigo = produtos.get(indice);
        double pesoSemAntigo = calcularPesoOcupado() - antigo.getPesoTotal();
        double disponivel = capacidadeMaximaKg - pesoSemAntigo;

        if (produtoAtualizado.getPesoTotal() > disponivel) {
            throw new IllegalArgumentException(String.format(
                    "Edição excede a capacidade máxima do armazém. Espaço disponível: %.2f kg.", disponivel));
        }

        produtos.set(indice, produtoAtualizado);
    }

    @Override
    public void removerProduto(int codigo) {
        Produto p = buscarProduto(codigo);
        if (p == null) {
            throw new IllegalArgumentException("Produto com código " + codigo + " não encontrado.");
        }
        produtos.remove(p);
    }

    @Override
    public Produto buscarProduto(int codigo) {
        for (Produto p : produtos) {
            if (p.getCodigo() == codigo) {
                return p;
            }
        }
        return null;
    }

    public void reabastecerProduto(int codigo, int quantidade) {
        reabastecerProduto(codigo, quantidade, null);
    }

    public void reabastecerProduto(int codigo, int quantidade, LocalDate novaValidade) {
        Produto p = buscarProduto(codigo);
        if (p == null) {
            throw new IllegalArgumentException("Produto com código " + codigo + " não encontrado.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade de reabastecimento deve ser maior que zero.");
        }

        double pesoAdicional = p.getPesoKg() * quantidade;
        double disponivel = calcularEspacoDisponivel();
        if (pesoAdicional > disponivel) {
            throw new IllegalArgumentException(String.format(
                    "Reabastecimento excede a capacidade do armazém. Espaço disponível: %.2f kg.", disponivel));
        }

        if (p instanceof ProdutoPerecivel && novaValidade != null) {
            ((ProdutoPerecivel) p).reabastecer(quantidade, novaValidade);
        } else {
            p.reabastecer(quantidade);
        }
    }

    public ArrayList<Produto> listarProdutosParaCliente() {
        ArrayList<Produto> disponiveis = new ArrayList<>();
        for (Produto p : produtos) {
            if (p instanceof ProdutoPerecivel && ((ProdutoPerecivel) p).isVencido()) {
                continue;
            }
            if (p.getQuantidadeEstoque() > 0) {
                disponiveis.add(p);
            }
        }
        return disponiveis;
    }

    public ArrayList<Produto> listarAlertasGerente() {
        ArrayList<Produto> alertas = new ArrayList<>();
        for (Produto p : produtos) {
            boolean vencido = (p instanceof ProdutoPerecivel) && ((ProdutoPerecivel) p).isVencido();
            if (p.isEstoqueBaixo() || vencido) {
                alertas.add(p);
            }
        }
        return alertas;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3) {
            throw new IllegalArgumentException("Nome do armazém deve ter no mínimo 3 caracteres.");
        }
        this.nome = nome.trim();
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public double getCapacidadeMaximaKg() {
        return capacidadeMaximaKg;
    }

    public void setCapacidadeMaximaKg(double capacidadeMaximaKg) {
        if (capacidadeMaximaKg <= 0) {
            throw new IllegalArgumentException("Capacidade máxima deve ser maior que zero.");
        }
        if (capacidadeMaximaKg < calcularPesoOcupado()) {
            throw new IllegalArgumentException(String.format(
                    "Nova capacidade (%.2f kg) é menor que o peso já ocupado (%.2f kg).",
                    capacidadeMaximaKg, calcularPesoOcupado()));
        }
        this.capacidadeMaximaKg = capacidadeMaximaKg;
    }

    @Override
    public ArrayList<Produto> getProdutos() {
        return produtos;
    }

    @Override
    public String toString() {
        return nome + " (" + endereco.getCidade() + ")";
    }
}
