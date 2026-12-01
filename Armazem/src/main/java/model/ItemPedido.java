package model;

import java.io.Serializable;

public class ItemPedido implements Serializable {
    private static final long serialVersionUID = 1L;

    private Produto produto; // agregação: só referencia
    private int quantidade;

    public ItemPedido() {}

    public ItemPedido(Produto produto) { this(produto, 1); }

    public ItemPedido(Produto produto, int quantidade) {
        setProduto(produto);
        setQuantidade(quantidade);
    }

    public double getTaxaEmbalagemUnitaria() {
        if (produto instanceof Fragil) return ((Fragil) produto).getTaxaEmbalagemEspecial(); // RN06
        return 0;
    }

    /** RN07: (preço + manuseio + embalagem) x quantidade. */
    public double calcularValor() {
        return (produto.getPrecoUnitario() + produto.calcularTaxaManuseio() + getTaxaEmbalagemUnitaria()) * quantidade;
    }

    /** RN08: tempo de separação do item. */
    public int calcularTempo() { return produto.getTempoSeparacao() * quantidade; }

    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) {
        if (produto == null) throw new IllegalArgumentException("Produto inválido.");
        this.produto = produto;
    }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) {
        Validador.maiorQueZero(quantidade, "Quantidade");
        if (produto != null && quantidade > produto.getQuantidadeEstoque())
            throw new IllegalArgumentException("Quantidade maior que o estoque disponível de "
                    + produto.getNome() + " (" + produto.getQuantidadeEstoque() + ").");
        this.quantidade = quantidade;
    }
}
