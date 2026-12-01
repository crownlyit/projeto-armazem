package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Nível intermediário da hierarquia: produtos com validade e temperatura de conservação. */
public abstract class ProdutoPerecivel extends Produto {
    private static final long serialVersionUID = 1L;

    private LocalDate dataValidade;
    private double temperaturaConservacao; // °C

    protected ProdutoPerecivel() { super(); }

    protected ProdutoPerecivel(String nome, String descricao, double precoUnitario, double peso,
                               int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao,
                               LocalDate dataValidade, double temperaturaConservacao) {
        super(nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao);
        setDataValidade(dataValidade);
        setTemperaturaConservacao(temperaturaConservacao);
    }

    /** Sobrecarga de reabastecer(int): o novo lote traz a sua validade (substitui a anterior). */
    public void reabastecer(int quantidade, LocalDate novaValidade) {
        Validador.maiorQueZero(quantidade, "Quantidade");
        Validador.validadeNaoPassada(novaValidade); // valida antes de alterar qualquer coisa
        super.reabastecer(quantidade);
        this.dataValidade = novaValidade;
    }

    @Override
    public boolean isVencido() { return dataValidade != null && dataValidade.isBefore(LocalDate.now()); }

    @Override
    public String exibirDetalhes() {
        return detalhesBase() + String.format(" | Validade: %s | Conservar a %.1f°C%s",
                dataValidade.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                temperaturaConservacao, isVencido() ? " [VENCIDO]" : "");
    }

    public LocalDate getDataValidade() { return dataValidade; }
    public void setDataValidade(LocalDate d) { this.dataValidade = Validador.validadeNaoPassada(d); }

    public double getTemperaturaConservacao() { return temperaturaConservacao; }
    public void setTemperaturaConservacao(double t) { this.temperaturaConservacao = t; }
}
