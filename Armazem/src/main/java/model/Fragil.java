package model;

/** Contrato de produtos frágeis (Eletronico e Bebida, ramos diferentes da hierarquia). */
public interface Fragil {
    double TAXA_EMBALAGEM = 4.00; // RN06

    double getTaxaEmbalagemEspecial();

    String getInstrucoesManuseio();
}
