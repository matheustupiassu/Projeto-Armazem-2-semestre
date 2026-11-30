import java.time.LocalDate;

public class Bebida extends ProdutoPerecivel implements Fragil {
    private static final long serialVersionUID = 67;

    private double volumeMl;
    private boolean alcoolica;

    public Bebida() {
        super();
    }

    public Bebida(String nome, String descricao, double precoUnitario, double pesoKg,
                  int quantidadeEstoque, int estoqueMinimo, int tempoSeparacaoMinutos,
                  LocalDate dataValidade, double temperaturaConservacao,
                  double volumeMl, boolean alcoolica) {
        super(nome, descricao, precoUnitario, pesoKg, quantidadeEstoque, estoqueMinimo,
              tempoSeparacaoMinutos, dataValidade, temperaturaConservacao);
        setVolumeMl(volumeMl);
        setAlcoolica(alcoolica);
    }

    @Override
    public double calcularTaxaManuseio() {
        return 0.03 * getPrecoUnitario();
    }

    @Override
    public double getTaxaEmbalagemEspecial() {
        return 4.00;
    }

    @Override
    public String getInstrucoesManuseio() {
        return "Manter na vertical. Recipiente frágil, evitar impactos.";
    }

    @Override
    public String exibirDetalhes() {
        return "Bebida\n" + super.exibirDetalhes()
                + "\nVolume (ml): " + volumeMl
                + "\nAlcoólica: " + (alcoolica ? "Sim" : "Não")
                + "\nInstruções de Manuseio: " + getInstrucoesManuseio();
    }

    public double getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(double volumeMl) {
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Volume (ml) deve ser maior que zero.");
        }
        this.volumeMl = volumeMl;
    }

    public boolean isAlcoolica() {
        return alcoolica;
    }

    public void setAlcoolica(boolean alcoolica) {
        this.alcoolica = alcoolica;
    }
}
