package model;

import java.util.List;

/** Contrato de gerenciamento de produtos (implementado por Armazem). */
public interface GerenciavelEstoque {
    void adicionarProduto(Produto produto);

    void atualizarProduto(Produto produto);

    boolean removerProduto(int codigo);

    Produto buscarProduto(int codigo);

    List<Produto> listarProdutos();
}
