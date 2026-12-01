package model;

import java.io.Serializable;

/** Superclasse abstrata de Cliente e GerenteArmazem. */
public abstract class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private String email;
    private String senha;

    protected Usuario() {}

    protected Usuario(String nome, String email, String senha) {
        setNome(nome);
        setEmail(email);
        setSenha(senha);
    }

    public abstract String getPerfil();

    public boolean autenticar(String email, String senha) {
        return this.email != null && this.email.equalsIgnoreCase(email) && this.senha.equals(senha);
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = Validador.nome(nome, "Nome"); }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = Validador.email(email); }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = Validador.senha(senha); }

    @Override
    public String toString() { return nome + " (" + getPerfil() + ")"; }
}
