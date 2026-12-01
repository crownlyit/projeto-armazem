package model;

public class Eletronico extends Produto implements Fragil {
    private static final long serialVersionUID = 1L;

    private int voltagem;
    private int garantiaMeses;

    public Eletronico() { super(); }

    public Eletronico(String nome, String descricao, double precoUnitario, double peso,
                      int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao,
                      int voltagem, int garantiaMeses) {
        super(nome, descricao, precoUnitario, peso, quantidadeEstoque, estoqueMinimo, tempoSeparacao);
        setVoltagem(voltagem);
        setGarantiaMeses(garantiaMeses);
    }

    @Override
    public double calcularTaxaManuseio() { return getPrecoUnitario() * 0.05; } // RN05

    @Override
    public String getTipo() { return "Eletrônico"; }

    @Override
    public String exibirDetalhes() {
        return detalhesBase() + " | " + voltagem + "V | Garantia: " + garantiaMeses + " meses";
    }

    @Override
    public double getTaxaEmbalagemEspecial() { return TAXA_EMBALAGEM; } // RN06

    @Override
    public String getInstrucoesManuseio() { return "Eletrônico: evitar impactos e umidade."; }

    public int getVoltagem() { return voltagem; }
    public void setVoltagem(int voltagem) { this.voltagem = Validador.voltagem(voltagem); }

    public int getGarantiaMeses() { return garantiaMeses; }
    public void setGarantiaMeses(int g) { this.garantiaMeses = Validador.garantia(g); }
}
