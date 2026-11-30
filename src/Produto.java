import java.io.Serializable;

public abstract class Produto implements Serializable {
    private static final long serialVersionUID = 67;

    private int codigo;
    private String nome;
    private String descricao;
    private double precoUnitario;
    private double pesoKg;
    private int quantidadeEstoque;
    private int estoqueMinimo;
    private int tempoSeparacaoMinutos;

    public Produto() {
    }

    public Produto(String nome, String descricao, double precoUnitario, double pesoKg,
                   int quantidadeEstoque, int estoqueMinimo, int tempoSeparacaoMinutos) {
        setNome(nome);
        setDescricao(descricao);
        setPrecoUnitario(precoUnitario);
        setPesoKg(pesoKg);
        setQuantidadeEstoque(quantidadeEstoque);
        setEstoqueMinimo(estoqueMinimo);
        setTempoSeparacaoMinutos(tempoSeparacaoMinutos);
    }

    public abstract double calcularTaxaManuseio();

    public abstract String exibirDetalhes();

    protected String exibirDetalhesBase() {
        return "Código: " + codigo
                + "\nNome: " + nome
                + "\nDescrição: " + descricao
                + "\nPreço Unitário: R$ " + String.format("%.2f", precoUnitario)
                + "\nPeso (kg): " + pesoKg
                + "\nQuantidade em Estoque: " + quantidadeEstoque
                + "\nEstoque Mínimo: " + estoqueMinimo
                + "\nTempo de Separação (min/un): " + tempoSeparacaoMinutos;
    }

    public void reabastecer(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade de reabastecimento deve ser maior que zero.");
        }
        this.quantidadeEstoque += quantidade;
    }

    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade de baixa deve ser maior que zero.");
        }
        if (quantidade > this.quantidadeEstoque) {
            throw new IllegalStateException("Estoque insuficiente para o produto: " + this.nome);
        }
        this.quantidadeEstoque -= quantidade;
    }

    public double getPesoTotal() {
        return this.pesoKg * this.quantidadeEstoque;
    }

    public boolean isEstoqueBaixo() {
        return this.quantidadeEstoque <= this.estoqueMinimo;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("Código do produto deve ser maior que zero.");
        }
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3) {
            throw new IllegalArgumentException("Nome do produto deve ter no mínimo 3 caracteres.");
        }
        this.nome = nome.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        if (descricao == null || descricao.trim().length() < 3) {
            throw new IllegalArgumentException("Descrição deve ter no mínimo 3 caracteres.");
        }
        this.descricao = descricao.trim();
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) {
        if (precoUnitario <= 0) {
            throw new IllegalArgumentException("Preço unitário deve ser maior que zero.");
        }
        this.precoUnitario = precoUnitario;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (pesoKg <= 0) {
            throw new IllegalArgumentException("Peso deve ser maior que zero.");
        }
        this.pesoKg = pesoKg;
    }

    public int getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void setQuantidadeEstoque(int quantidadeEstoque) {
        if (quantidadeEstoque < 0) {
            throw new IllegalArgumentException("Quantidade em estoque não pode ser negativa.");
        }
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(int estoqueMinimo) {
        if (estoqueMinimo < 0) {
            throw new IllegalArgumentException("Estoque mínimo não pode ser negativo.");
        }
        this.estoqueMinimo = estoqueMinimo;
    }

    public int getTempoSeparacaoMinutos() {
        return tempoSeparacaoMinutos;
    }

    public void setTempoSeparacaoMinutos(int tempoSeparacaoMinutos) {
        if (tempoSeparacaoMinutos <= 0) {
            throw new IllegalArgumentException("Tempo de separação deve ser maior que zero.");
        }
        this.tempoSeparacaoMinutos = tempoSeparacaoMinutos;
    }
}
