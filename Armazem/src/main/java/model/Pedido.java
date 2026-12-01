package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pedido implements Serializable {
    private static final long serialVersionUID = 1L;

    private Cliente cliente;                                   // agregação
    private Armazem armazem;                                   // agregação
    private final List<ItemPedido> itens = new ArrayList<>();  // composição
    private StatusPedido status = StatusPedido.ABERTO;
    private LocalDateTime dataHora = LocalDateTime.now();

    public Pedido() {}

    public Pedido(Cliente cliente, Armazem armazem) {
        if (cliente == null || armazem == null) throw new IllegalArgumentException("Cliente e armazém são obrigatórios.");
        this.cliente = cliente;
        this.armazem = armazem;
    }

    public void adicionarItem(Produto produto, int quantidade) {
        if (status != StatusPedido.ABERTO) throw new IllegalStateException("Pedido finalizado não pode ser alterado.");
        if (produto == null || armazem.buscarProduto(produto.getCodigo()) != produto)
            throw new IllegalArgumentException("Produto não pertence a este armazém.");
        if (produto.isVencido()) throw new IllegalArgumentException("Produto vencido não pode ser pedido.");
        Validador.maiorQueZero(quantidade, "Quantidade");

        for (ItemPedido item : itens) {
            if (item.getProduto() == produto) {                // RN07: soma ao item existente
                item.setQuantidade(item.getQuantidade() + quantidade);
                return;
            }
        }
        itens.add(new ItemPedido(produto, quantidade));
    }

    public boolean removerItem(Produto produto) {
        if (status != StatusPedido.ABERTO) throw new IllegalStateException("Pedido finalizado não pode ser alterado.");
        return itens.removeIf(i -> i.getProduto() == produto);
    }

    /** RN08 */
    public double calcularTotal() {
        double total = 0;
        for (ItemPedido i : itens) total += i.calcularValor();
        return total;
    }

    /** RN08, em minutos. */
    public int calcularTempoEspera() {
        int minutos = 0;
        for (ItemPedido i : itens) minutos += i.calcularTempo();
        return minutos;
    }

    /** Instruções de manuseio, obtidas pela interface Fragil (sem depender das classes concretas). */
    public List<String> getInstrucoesManuseio() {
        List<String> instrucoes = new ArrayList<>();
        for (ItemPedido i : itens) {
            if (i.getProduto() instanceof Fragil)
                instrucoes.add(i.getProduto().getNome() + ": " + ((Fragil) i.getProduto()).getInstrucoesManuseio());
        }
        return instrucoes;
    }

    /** RN09 */
    public void finalizar() {
        if (status != StatusPedido.ABERTO) throw new IllegalStateException("Pedido já finalizado.");
        if (itens.isEmpty()) throw new IllegalStateException("O pedido precisa ter pelo menos um item.");

        for (ItemPedido i : itens) { // verifica tudo antes de baixar qualquer estoque
            if (i.getProduto().isVencido())
                throw new IllegalStateException("O produto " + i.getProduto().getNome() + " está vencido.");
            if (i.getQuantidade() > i.getProduto().getQuantidadeEstoque())
                throw new IllegalStateException("Estoque insuficiente para " + i.getProduto().getNome() + ".");
        }
        for (ItemPedido i : itens) i.getProduto().baixarEstoque(i.getQuantidade());
        status = StatusPedido.FINALIZADO;
    }

    public List<ItemPedido> getItens() { return Collections.unmodifiableList(itens); }
    public Cliente getCliente() { return cliente; }
    public Armazem getArmazem() { return armazem; }
    public StatusPedido getStatus() { return status; }
    public LocalDateTime getDataHora() { return dataHora; }
}
