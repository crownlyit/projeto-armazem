package model;

public class GerenteArmazem extends Usuario {
    private static final long serialVersionUID = 1L;

    private Armazem armazem; // agregação: o armazém existe independentemente do gerente

    public GerenteArmazem() { super(); }

    public GerenteArmazem(String nome, String email, String senha) { super(nome, email, senha); }

    public GerenteArmazem(String nome, String email, String senha, Armazem armazem) {
        super(nome, email, senha);
        this.armazem = armazem;
    }

    @Override
    public String getPerfil() { return "Gerente do Armazém"; }

    public Armazem getArmazem() { return armazem; }
    public void setArmazem(Armazem armazem) { this.armazem = armazem; }
}
