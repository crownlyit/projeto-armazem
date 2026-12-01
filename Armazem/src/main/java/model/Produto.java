package model;

import java.io.Serializable;

/** Superclasse abstrata de todos os produtos. */
public abstract class Produto implements Serializable {
    private static final long serialVersionUID = 1L;

    private int codigo; // gerado pelo Armazem (RN02)
    private String nome;
    private String descricao;
    private double precoUnitario;
    private double peso; // kg
    private int quantidadeEstoque;
    private int estoqueMinimo;
    private int tempoSeparacao; // minutos por unidade

    protected Produto() {}

    protected Produto(String nome, String descricao, double precoUnitario, double peso,
                      int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao) {
        setNome(nome);
        setDescricao(descricao);
        setPrecoUnitario(precoUnitario);
        setPeso(peso);
        setQuantidadeEstoque(quantidadeEstoque);
        setEstoqueMinimo(estoqueMinimo);
        setTempoSeparacao(tempoSeparacao);
    }

    // ---- comportamento polimórfico ----
    public abstract double calcularTaxaManuseio();   // RN05, por unidade

    public abstract String exibirDetalhes();

    public abstract String getTipo();

    /** Só perecíveis sobrescrevem; os demais nunca vencem. */
    public boolean isVencido() { return false; }

    // ---- estoque ----
    public boolean isEstoqueBaixo() { return quantidadeEstoque <= estoqueMinimo; }

    public double getPesoTotal() { return peso * quantidadeEstoque; }

    /** Entrada de novas unidades. A checagem de capacidade (RN03) é feita pelo Armazem. */
    public void reabastecer(int quantidade) {
        Validador.maiorQueZero(quantidade, "Quantidade");
        quantidadeEstoque += quantidade;
    }

    /** Baixa de estoque usada na finalização do pedido (RN09). */
    public void baixarEstoque(int quantidade) {
        Validador.maiorQueZero(quantidade, "Quantidade");
        if (quantidade > quantidadeEstoque)
            throw new IllegalStateException("Estoque insuficiente para " + nome + ".");
        quantidadeEstoque -= quantidade;
    }

    /** Linha-base com os dados comuns, reutilizada pelas subclasses. */
    protected String detalhesBase() {
        return String.format("[%d] %s (%s) - R$ %.2f | %.2f kg | Estoque: %d (mín. %d)",
                codigo, nome, getTipo(), precoUnitario, peso, quantidadeEstoque, estoqueMinimo);
    }

    // ---- getters / setters com validação (RN01) ----
    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = Validador.maiorQueZero(codigo, "Código"); }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = Validador.nome(nome, "Nome do produto"); }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao == null ? "" : descricao.trim(); }

    public double getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(double p) { this.precoUnitario = Validador.maiorQueZero(p, "Preço unitário"); }

    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = Validador.maiorQueZero(peso, "Peso"); }

    public int getQuantidadeEstoque() { return quantidadeEstoque; }
    public void setQuantidadeEstoque(int q) { this.quantidadeEstoque = Validador.naoNegativo(q, "Quantidade em estoque"); }

    public int getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(int m) { this.estoqueMinimo = Validador.naoNegativo(m, "Estoque mínimo"); }

    public int getTempoSeparacao() { return tempoSeparacao; }
    public void setTempoSeparacao(int t) { this.tempoSeparacao = Validador.maiorQueZero(t, "Tempo de separação"); }

    @Override
    public String toString() { return nome; }
}
