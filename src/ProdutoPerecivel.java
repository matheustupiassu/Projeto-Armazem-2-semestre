import java.time.LocalDate;

public abstract class ProdutoPerecivel extends Produto {
    private static final long serialVersionUID = 67;

    private LocalDate dataValidade;
    private double temperaturaConservacao;

    public ProdutoPerecivel() {
        super();
    }

    public ProdutoPerecivel(String nome, String descricao, double precoUnitario, double pesoKg,
                            int quantidadeEstoque, int estoqueMinimo, int tempoSeparacaoMinutos,
                            LocalDate dataValidade, double temperaturaConservacao) {
        super(nome, descricao, precoUnitario, pesoKg, quantidadeEstoque, estoqueMinimo, tempoSeparacaoMinutos);
        setDataValidade(dataValidade);
        setTemperaturaConservacao(temperaturaConservacao);
    }

    public boolean isVencido() {
        return dataValidade != null && dataValidade.isBefore(LocalDate.now());
    }

    public void reabastecer(int quantidade, LocalDate novaValidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade de reabastecimento deve ser maior que zero.");
        }
        if (novaValidade == null || novaValidade.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Nova data de validade não pode estar no passado.");
        }
        super.reabastecer(quantidade);
        this.dataValidade = novaValidade;
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhesBase()
                + "\nData de Validade: " + dataValidade
                + "\nTemperatura de Conservação: " + temperaturaConservacao + "°C";
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public void setDataValidade(LocalDate dataValidade) {
        if (dataValidade == null || dataValidade.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Data de validade não pode estar no passado.");
        }
        this.dataValidade = dataValidade;
    }

    public double getTemperaturaConservacao() {
        return temperaturaConservacao;
    }

    public void setTemperaturaConservacao(double temperaturaConservacao) {
        this.temperaturaConservacao = temperaturaConservacao;
    }
}
