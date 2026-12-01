package teste;

import model.*;
import java.time.LocalDate;

/** Conferência do exemplo do enunciado: total R$ 1.943,00 e 30 minutos. */
public class TesteModelo {
    public static void main(String[] args) {
        Armazem armazem = new Armazem("Armazém Central", "Av. Nazaré", "100", "Belém", 1000);
        Produto arroz = new Alimento("Arroz 5 kg", "Arroz tipo 1", 25.0, 5, 100, 10, 2,
                LocalDate.now().plusYears(1), 25, "grãos", false);
        Produto monitor = new Eletronico("Monitor 24 pol.", "Full HD", 800.0, 4, 20, 2, 5, 220, 12);
        armazem.adicionarProduto(arroz);
        armazem.adicionarProduto(monitor);

        Pedido pedido = new Pedido(new Cliente("Maria Silva", "maria@email.com", "123456"), armazem);
        pedido.adicionarItem(arroz, 10);
        pedido.adicionarItem(monitor, 2);
        System.out.printf("Total: R$ %.2f (esperado 1943,00)%n", pedido.calcularTotal());
        System.out.println("Espera: " + pedido.calcularTempoEspera() + " min (esperado 30)");

        pedido.finalizar();
        System.out.println("Estoque arroz: " + arroz.getQuantidadeEstoque() + " (esperado 90) | status: " + pedido.getStatus());
        for (Produto p : armazem.listarProdutos()) System.out.println(p.exibirDetalhes());

        try { armazem.adicionarProduto(new Eletronico("TV 50", "4K", 3000, 30, 100, 1, 5, 110, 12)); }
        catch (IllegalStateException e) { System.out.println("Capacidade: " + e.getMessage()); }
        try { new Eletronico("TV", "x", 10, 1, 1, 1, 1, 127, 12); }
        catch (IllegalArgumentException e) { System.out.println("Validação: " + e.getMessage()); }
    }
}
