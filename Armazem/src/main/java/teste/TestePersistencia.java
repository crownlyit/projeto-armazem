package teste;

import model.*;
import java.time.LocalDate;

public class TestePersistencia {
    public static void main(String[] args) throws Exception {
        String arq = "/tmp/teste.dat";
        Sistema s = new Sistema();
        GerenteArmazem g = new GerenteArmazem("Joao Gerente", "joao@email.com", "abcdef");
        Cliente c = new Cliente("Maria Silva", "maria@email.com", "123456");
        s.cadastrarUsuario(g);
        s.cadastrarUsuario(c);
        Armazem a = new Armazem("Armazem Central", "Av. Nazare", "100", "Belem", 1000);
        s.cadastrarArmazem(a, g);
        a.adicionarProduto(new Eletronico("Monitor 24", "FHD", 800, 4, 20, 2, 5, 220, 12));
        a.adicionarProduto(new Bebida("Suco de uva", "1L", 10, 1, 50, 5, 1, LocalDate.now().plusDays(30), 8, 1000, false));
        Pedido p = new Pedido(c, a);
        p.adicionarItem(a.buscarProduto(1), 2);
        p.finalizar();
        s.registrarPedido(p);
        s.salvar(arq);

        Sistema r = Sistema.carregar(arq);
        Usuario u = r.autenticar("joao@email.com", "abcdef");
        System.out.println("Login gerente: " + u + " | senha errada: " + r.autenticar("joao@email.com", "xxxxxx"));
        Armazem ra = ((GerenteArmazem) u).getArmazem();
        System.out.println("Armazem do gerente e o da lista? " + (ra == r.listarArmazens().get(0)));
        System.out.println("Produtos: " + ra.listarProdutos().size() + " | estoque monitor: " + ra.buscarProduto(1).getQuantidadeEstoque() + " (esperado 18)");
        Cliente rc = (Cliente) r.autenticar("maria@email.com", "123456");
        Pedido rp = r.listarPedidosDoCliente(rc).get(0);
        System.out.println("Pedido recarregado: " + rp.getStatus() + " | R$ " + rp.calcularTotal() + " | mesmo produto do armazem? " + (rp.getItens().get(0).getProduto() == ra.buscarProduto(1)));
        try { r.cadastrarUsuario(new Cliente("Outra Maria", "MARIA@email.com", "654321")); }
        catch (IllegalArgumentException e) { System.out.println("Duplicado: " + e.getMessage()); }
        System.out.println("Proximo codigo continua sequencial: " + proximo(ra));
    }
    static int proximo(Armazem a) {
        a.adicionarProduto(new Eletronico("Teclado", "ABNT2", 100, 1, 5, 1, 1, 110, 6));
        return a.listarProdutos().get(a.listarProdutos().size() - 1).getCodigo();
    }
}
