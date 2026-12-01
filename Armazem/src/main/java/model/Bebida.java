package model;

import java.time.LocalDate;

public class Bebida extends ProdutoPerecivel implements Fragil {
    private static final long serialVersionUID = 1L;

    private int volumeMl;
    private boolean alcoolica;

    public Bebida() { super(); }

    public Bebida(String nome, String descricao, double precoUnitario, double peso,
                  int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao,
                  LocalDate dataValidade, double temperaturaConservacao,
                  int volumeMl, boolean alcoolica) {
        super(nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao,
                dataValidade, temperaturaConservacao);
        setVolumeMl(volumeMl);
        this.alcoolica = alcoolica;
    }

    @Override
    public double calcularTaxaManuseio() { return getPrecoUnitario() * 0.03; } // RN05

    @Override
    public String getTipo() { return "Bebida"; }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + " | " + volumeMl + " ml | " + (alcoolica ? "Alcoólica" : "Não alcoólica");
    }

    @Override
    public double getTaxaEmbalagemEspecial() { return TAXA_EMBALAGEM; } // RN06

    @Override
    public String getInstrucoesManuseio() { return "Bebida: transportar na vertical e proteger contra quebra."; }

    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = Validador.maiorQueZero(volumeMl, "Volume"); }

    public boolean isAlcoolica() { return alcoolica; }
    public void setAlcoolica(boolean alcoolica) { this.alcoolica = alcoolica; }
}
