import java.time.LocalDate;

public class Alimento extends ProdutoPerecivel {
    private static final long serialVersionUID = 67;

    private String categoria;
    private boolean organico;

    public Alimento() {
        super();
    }

    public Alimento(String nome, String descricao, double precoUnitario, double pesoKg,
                    int quantidadeEstoque, int estoqueMinimo, int tempoSeparacaoMinutos,
                    LocalDate dataValidade, double temperaturaConservacao,
                    String categoria, boolean organico) {
        super(nome, descricao, precoUnitario, pesoKg, quantidadeEstoque, estoqueMinimo,
              tempoSeparacaoMinutos, dataValidade, temperaturaConservacao);
        setCategoria(categoria);
        setOrganico(organico);
    }

    @Override
    public double calcularTaxaManuseio() {
        return 0.02 * getPrecoUnitario();
    }

    @Override
    public String exibirDetalhes() {
        return "Alimento\n" + super.exibirDetalhes()
                + "\nCategoria: " + categoria
                + "\nOrgânico: " + (organico ? "Sim" : "Não");
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().length() < 3) {
            throw new IllegalArgumentException("Categoria deve ter no mínimo 3 caracteres.");
        }
        this.categoria = categoria.trim();
    }

    public boolean isOrganico() {
        return organico;
    }

    public void setOrganico(boolean organico) {
        this.organico = organico;
    }
}
