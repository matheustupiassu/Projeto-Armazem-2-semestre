public class GerenteArmazem extends Usuario {
    private static final long serialVersionUID = 67;

    private Armazem armazem;

    public GerenteArmazem() {
        super();
    }

    public GerenteArmazem(String nome, String email, String senha) {
        super(nome, email, senha);
    }

    public GerenteArmazem(String nome, String email, String senha, Armazem armazem) {
        super(nome, email, senha);
        setArmazem(armazem);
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
}
