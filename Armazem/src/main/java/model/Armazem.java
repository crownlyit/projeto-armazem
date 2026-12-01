package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Armazem implements GerenciavelEstoque, Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private Endereco endereco;          // composição: criado e controlado pelo Armazem
    private double capacidadeMaxima;    // kg
    private final List<Produto> produtos = new ArrayList<>(); // agregação
    private int proximoCodigo = 1;      // RN02

    public Armazem() { this.endereco = new Endereco(); }

    public Armazem(String nome, String rua, String numero, String cidade, double capacidadeMaxima) {
        setNome(nome);
        this.endereco = new Endereco(rua, numero, cidade);
        setCapacidadeMaxima(capacidadeMaxima);
    }

    // ---- capacidade (RN03) ----
    public double getPesoOcupado() {
        double total = 0;
        for (Produto p : produtos) total += p.getPesoTotal();
        return total;
    }

    public double getEspacoDisponivel() { return capacidadeMaxima - getPesoOcupado(); }

    private void verificarCapacidade(double pesoNovoOcupado) {
        if (pesoNovoOcupado > capacidadeMaxima + 1e-9)
            throw new IllegalStateException(String.format(
                    "Capacidade excedida. Espaço ainda disponível: %.2f kg.", getEspacoDisponivel()));
    }

    // ---- GerenciavelEstoque ----
    @Override
    public void adicionarProduto(Produto produto) {
        if (produto == null) throw new IllegalArgumentException("Produto inválido.");
        verificarCapacidade(getPesoOcupado() + produto.getPesoTotal());
        produto.setCodigo(proximoCodigo++); // só consome o código se passou na capacidade
        produtos.add(produto);
    }

    /** Substitui o produto de mesmo código pelo objeto recebido (já validado), checando a capacidade. */
    @Override
    public void atualizarProduto(Produto atualizado) {
        Produto antigo = atualizado == null ? null : buscarProduto(atualizado.getCodigo());
        if (antigo == null) throw new IllegalArgumentException("Produto não encontrado neste armazém.");
        verificarCapacidade(getPesoOcupado() - antigo.getPesoTotal() + atualizado.getPesoTotal());
        produtos.set(produtos.indexOf(antigo), atualizado);
    }

    @Override
    public boolean removerProduto(int codigo) {
        Produto p = buscarProduto(codigo);
        return p != null && produtos.remove(p);
    }

    @Override
    public Produto buscarProduto(int codigo) {
        for (Produto p : produtos) if (p.getCodigo() == codigo) return p;
        return null;
    }

    @Override
    public List<Produto> listarProdutos() { return new ArrayList<>(produtos); }

    // ---- reabastecimento (sobrecarga) ----
    public void reabastecer(int codigo, int quantidade) {
        Produto p = buscarExistente(codigo);
        Validador.maiorQueZero(quantidade, "Quantidade");
        verificarCapacidade(getPesoOcupado() + p.getPeso() * quantidade);
        p.reabastecer(quantidade);
    }

    public void reabastecer(int codigo, int quantidade, LocalDate novaValidade) {
        Produto p = buscarExistente(codigo);
        if (!(p instanceof ProdutoPerecivel))  // downcast só para recurso exclusivo de perecíveis
            throw new IllegalArgumentException("Este produto não é perecível; não possui validade.");
        Validador.maiorQueZero(quantidade, "Quantidade");
        verificarCapacidade(getPesoOcupado() + p.getPeso() * quantidade);
        ((ProdutoPerecivel) p).reabastecer(quantidade, novaValidade);
    }

    private Produto buscarExistente(int codigo) {
        Produto p = buscarProduto(codigo);
        if (p == null) throw new IllegalArgumentException("Produto não encontrado.");
        return p;
    }

    // ---- consultas para as telas ----
    /** Visão do Cliente: sem vencidos e sem estoque zerado (RN04). */
    public List<Produto> listarProdutosDisponiveis() {
        List<Produto> lista = new ArrayList<>();
        for (Produto p : produtos) if (!p.isVencido() && p.getQuantidadeEstoque() > 0) lista.add(p);
        return lista;
    }

    public List<Produto> listarVencidos() {
        List<Produto> lista = new ArrayList<>();
        for (Produto p : produtos) if (p.isVencido()) lista.add(p);
        return lista;
    }

    public List<Produto> listarEstoqueBaixo() {
        List<Produto> lista = new ArrayList<>();
        for (Produto p : produtos) if (p.isEstoqueBaixo()) lista.add(p);
        return lista;
    }

    // ---- getters / setters ----
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = Validador.nome(nome, "Nome do armazém"); }

    public Endereco getEndereco() { return endereco; }

    public double getCapacidadeMaxima() { return capacidadeMaxima; }
    public void setCapacidadeMaxima(double c) {
        Validador.maiorQueZero(c, "Capacidade máxima");
        if (c < getPesoOcupado())
            throw new IllegalStateException(String.format("Capacidade menor que o peso já armazenado (%.2f kg).", getPesoOcupado()));
        this.capacidadeMaxima = c;
    }

    @Override
    public String toString() { return nome + " - " + endereco.getCidade(); }
}
