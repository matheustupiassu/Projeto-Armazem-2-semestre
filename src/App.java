import java.time.LocalDate;

public class App {
    public static void main(String[] args) {
        try {
            RepositorioSistema repo = new RepositorioSistema();

            Cliente cliente = new Cliente("Ana", "ana@email.com", "123456");
            Armazem armazem = new Armazem("Armazém Central", "Av. Nazaré", "100", "Belém", 500.0);
            GerenteArmazem gerente = new GerenteArmazem("Carlos", "carlos@email.com", "senha123", armazem);

            repo.adicionarUsuario(cliente);
            repo.adicionarUsuario(gerente);
            repo.adicionarArmazem(armazem);

            // Exemplo exato do enunciado para conferência (Total esperado: R$ 1943,00 | Tempo: 30 min)
            Alimento arroz = new Alimento(
                    "Arroz 5 kg", "Arroz branco tipo 1", 25.00, 5.0,
                    20, 5, 2, LocalDate.now().plusMonths(6), 20.0,
                    "Grãos", false
            );
            Eletronico monitor = new Eletronico(
                    "Monitor 24 pol.", "Monitor Full HD", 800.00, 4.5,
                    10, 2, 5, 220, 24
            );

            armazem.adicionarProduto(arroz);
            armazem.adicionarProduto(monitor);

            Pedido pedido = new Pedido(cliente, armazem);
            pedido.adicionarItem(arroz, 6);
            pedido.adicionarItem(arroz, 4); // Soma para 10 unidades (RN07)
            pedido.adicionarItem(monitor, 2);

            System.out.printf("Total do pedido: R$ %.2f%n", pedido.calcularTotal());
            System.out.println("Tempo estimado de espera: " + pedido.calcularTempoEspera() + " min");

            pedido.finalizarPedido();
            repo.registrarPedido(pedido);

            System.out.println("Status do pedido: " + pedido.getStatus());
            System.out.println("Estoque restante Arroz: " + arroz.getQuantidadeEstoque());
            System.out.println("Estoque restante Monitor: " + monitor.getQuantidadeEstoque());

            // Teste de persistência (RN10)
            repo.salvarDados("dados_armazem.dat");
            RepositorioSistema repoCarregado = new RepositorioSistema();
            repoCarregado.carregarDados("dados_armazem.dat");
            System.out.println("Armazéns recarregados do arquivo: " + repoCarregado.getArmazens().size());

        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
        }
    }
}
