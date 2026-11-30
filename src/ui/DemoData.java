import java.time.LocalDate;

/**
 * Monta um RepositorioSistema de demonstração usando apenas a API pública do domínio.
 * Nenhuma classe de domínio é alterada.
 *
 * Credenciais:
 *   Cliente : ana@email.com    / 123456
 *   Gerente : carlos@email.com / senha123   (Armazém Central)
 *   Gerente : marina@email.com / senha123   (Armazém Norte)
 */
public final class DemoData {

    public static final String CLIENTE_EMAIL = "ana@email.com";
    public static final String CLIENTE_SENHA = "123456";
    public static final String GERENTE_EMAIL = "carlos@email.com";
    public static final String GERENTE_SENHA = "senha123";

    private DemoData() {
    }

    /** Cria um repositório novo e completo. Lança IllegalArgumentException se algum dado violar o domínio. */
    public static RepositorioSistema criar() {
        RepositorioSistema repo = new RepositorioSistema();
        LocalDate hoje = LocalDate.now();

        Armazem central = new Armazem("Armazém Central", "Av. Nazaré", "100", "Belém", 500.0);
        Armazem norte = new Armazem("Armazém Norte", "Rod. Augusto Montenegro", "2500", "Belém", 300.0);

        Cliente ana = new Cliente("Ana", CLIENTE_EMAIL, CLIENTE_SENHA);
        GerenteArmazem carlos = new GerenteArmazem("Carlos", GERENTE_EMAIL, GERENTE_SENHA, central);
        GerenteArmazem marina = new GerenteArmazem("Marina", "marina@email.com", "senha123", norte);

        repo.adicionarUsuario(ana);
        repo.adicionarUsuario(carlos);
        repo.adicionarUsuario(marina);
        repo.adicionarArmazem(central);
        repo.adicionarArmazem(norte);

        // ---- Armazém Central ----
        Alimento arroz = new Alimento("Arroz 5 kg", "Arroz branco tipo 1", 25.00, 5.0,
                20, 5, 2, hoje.plusMonths(6), 20.0, "Grãos", false);
        Alimento feijao = new Alimento("Feijão 1 kg", "Feijão carioca orgânico", 9.50, 1.0,
                3, 5, 1, hoje.plusMonths(4), 20.0, "Grãos", true); // estoque baixo -> aparece nos alertas
        Bebida suco = new Bebida("Suco de Açaí", "Polpa de açaí integral 1 L", 14.00, 1.0,
                30, 8, 1, hoje.plusDays(45), 5.0, 1000.0, false);
        Bebida vinho = new Bebida("Vinho Tinto", "Vinho tinto seco 750 ml", 62.00, 1.3,
                12, 4, 2, hoje.plusYears(2), 16.0, 750.0, true);
        Eletronico monitor = new Eletronico("Monitor 24 pol.", "Monitor Full HD", 800.00, 4.5,
                10, 2, 5, 220, 24);

        central.adicionarProduto(arroz);
        central.adicionarProduto(feijao);
        central.adicionarProduto(suco);
        central.adicionarProduto(vinho);
        central.adicionarProduto(monitor);

        // ---- Armazém Norte ----
        Alimento castanha = new Alimento("Castanha-do-pará", "Castanha selecionada 500 g", 32.00, 0.5,
                40, 10, 1, hoje.plusMonths(8), 22.0, "Oleaginosas", true);
        Bebida agua = new Bebida("Água Mineral 5 L", "Água mineral sem gás", 11.00, 5.0,
                25, 10, 1, hoje.plusYears(1), 18.0, 5000.0, false);
        Eletronico carregador = new Eletronico("Carregador USB-C", "Carregador rápido 65 W", 120.00, 0.3,
                3, 5, 3, 110, 12); // estoque baixo

        norte.adicionarProduto(castanha);
        norte.adicionarProduto(agua);
        norte.adicionarProduto(carregador);

        // ---- Um pedido finalizado para o histórico da Ana ----
        Pedido pedido = new Pedido(ana, central);
        pedido.adicionarItem(arroz, 2);
        pedido.adicionarItem(suco, 3);
        pedido.finalizarPedido();
        repo.registrarPedido(pedido);

        return repo;
    }
}
