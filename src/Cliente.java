import java.util.ArrayList;

public class Cliente extends Usuario {
    private static final long serialVersionUID = 67;

    private ArrayList<Pedido> pedidos;

    public Cliente() {
        super();
        this.pedidos = new ArrayList<>();
    }

    public Cliente(String nome, String email, String senha) {
        super(nome, email, senha);
        this.pedidos = new ArrayList<>();
    }

    public void adicionarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não pode ser nulo.");
        }
        this.pedidos.add(pedido);
    }

    public ArrayList<Pedido> getPedidos() {
        return pedidos;
    }
}
