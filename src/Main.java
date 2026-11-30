import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Cliente cliente = new Cliente("Ana", "ana@email.com", "123456");
        GerenteArmazem gerente = new GerenteArmazem("Carlos", "carlos@email.com", "senha123");

        Armazem armazem = new Armazem("Armazém Central", "Av. Nazaré", "100", "Belém", 500.0);
        gerente.setArmazem(armazem);

        Alimento arroz = new Alimento(
                "Arroz 5kg", "Arroz branco", 25.0, 5.0,
                10, 2, 2, LocalDate.now().plusMonths(6), 20.0,
                "Grãos", false
        );
        armazem.adicionarProduto(arroz);

        Pedido pedido = new Pedido(cliente, armazem);
        pedido.adicionarItem(arroz, 3);
        System.out.println("Total: " + pedido.calcularTotal());
        System.out.println("Tempo de espera: " + pedido.calcularTempoEspera() + " min");
        pedido.finalizarPedido();
        System.out.println("Estoque restante: " + arroz.getQuantidadeEstoque());
    }
}
