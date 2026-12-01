package model;

import java.time.LocalDate;

public class Alimento extends ProdutoPerecivel {
    private static final long serialVersionUID = 1L;

    private String categoria;
    private boolean organico;

    public Alimento() { super(); }

    public Alimento(String nome, String descricao, double precoUnitario, double peso,
                    int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao,
                    LocalDate dataValidade, double temperaturaConservacao,
                    String categoria, boolean organico) {
        super(nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao,
                dataValidade, temperaturaConservacao);
        setCategoria(categoria);
        this.organico = organico;
    }

    @Override
    public double calcularTaxaManuseio() { return getPrecoUnitario() * 0.02; } // RN05

    @Override
    public String getTipo() { return "Alimento"; }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + " | Categoria: " + categoria + (organico ? " | Orgânico" : "");
    }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = Validador.texto(categoria, 3, "Categoria"); }

    public boolean isOrganico() { return organico; }
    public void setOrganico(boolean organico) { this.organico = organico; }
}
