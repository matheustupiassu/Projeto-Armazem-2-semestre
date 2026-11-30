public class Eletronico extends Produto implements Fragil {
    private static final long serialVersionUID = 67;

    private int voltagem;
    private int garantiaMeses;

    public Eletronico() {
        super();
    }

    public Eletronico(String nome, String descricao, double precoUnitario, double pesoKg,
                      int quantidadeEstoque, int estoqueMinimo, int tempoSeparacaoMinutos,
                      int voltagem, int garantiaMeses) {
        super(nome, descricao, precoUnitario, pesoKg, quantidadeEstoque, estoqueMinimo, tempoSeparacaoMinutos);
        setVoltagem(voltagem);
        setGarantiaMeses(garantiaMeses);
    }

    @Override
    public double calcularTaxaManuseio() {
        return 0.05 * getPrecoUnitario();
    }

    @Override
    public double getTaxaEmbalagemEspecial() {
        return 4.00;
    }

    @Override
    public String getInstrucoesManuseio() {
        return "Equipamento sensível. Não empilhar e proteger contra umidade.";
    }

    @Override
    public String exibirDetalhes() {
        return "Eletrônico\n" + super.exibirDetalhesBase()
                + "\nVoltagem: " + voltagem + "V"
                + "\nGarantia (meses): " + garantiaMeses
                + "\nInstruções de Manuseio: " + getInstrucoesManuseio();
    }

    public int getVoltagem() {
        return voltagem;
    }

    public void setVoltagem(int voltagem) {
        if (voltagem != 110 && voltagem != 220) {
            throw new IllegalArgumentException("Voltagem deve ser 110 ou 220.");
        }
        this.voltagem = voltagem;
    }

    public int getGarantiaMeses() {
        return garantiaMeses;
    }

    public void setGarantiaMeses(int garantiaMeses) {
        if (garantiaMeses < 0 || garantiaMeses > 60) {
            throw new IllegalArgumentException("Garantia deve estar entre 0 e 60 meses.");
        }
        this.garantiaMeses = garantiaMeses;
    }
}
