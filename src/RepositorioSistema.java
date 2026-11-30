import java.io.*;
import java.util.ArrayList;

public class RepositorioSistema implements Persistivel, Serializable {
    private static final long serialVersionUID = 67;

    private ArrayList<Usuario> usuarios;
    private ArrayList<Armazem> armazens;
    private ArrayList<Pedido> pedidos;

    public RepositorioSistema() {
        this.usuarios = new ArrayList<>();
        this.armazens = new ArrayList<>();
        this.pedidos = new ArrayList<>();
    }

    public void adicionarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário inválido.");
        }
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(usuario.getEmail())) {
                throw new IllegalArgumentException("Já existe um usuário cadastrado com este e-mail.");
            }
        }
        usuarios.add(usuario);
    }

    public Usuario autenticar(String email, String senha) {
        if (email == null || senha == null) {
            return null;
        }
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email.trim()) && u.getSenha().equals(senha)) {
                return u;
            }
        }
        return null;
    }

    public void adicionarArmazem(Armazem armazem) {
        if (armazem == null) {
            throw new IllegalArgumentException("Armazém inválido.");
        }
        armazens.add(armazem);
    }

    public void registrarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido inválido.");
        }
        pedidos.add(pedido);
    }

    @Override
    public void salvarDados(String caminhoArquivo) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(caminhoArquivo))) {
            oos.writeObject(this);
        }
    }

    @Override
    public void carregarDados(String caminhoArquivo) throws IOException, ClassNotFoundException {
        File arquivo = new File(caminhoArquivo);
        if (!arquivo.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
            RepositorioSistema carregado = (RepositorioSistema) ois.readObject();
            this.usuarios = carregado.usuarios != null ? carregado.usuarios : new ArrayList<>();
            this.armazens = carregado.armazens != null ? carregado.armazens : new ArrayList<>();
            this.pedidos = carregado.pedidos != null ? carregado.pedidos : new ArrayList<>();
        }
    }

    public ArrayList<Usuario> getUsuarios() {
        return usuarios;
    }

    public ArrayList<Armazem> getArmazens() {
        return armazens;
    }

    public ArrayList<Pedido> getPedidos() {
        return pedidos;
    }
}
