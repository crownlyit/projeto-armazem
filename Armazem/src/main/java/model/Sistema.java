package model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Raiz dos dados: usuários, armazéns e pedidos. O objeto inteiro é serializado de uma vez,
 * o que preserva as referências (gerente -> armazém, pedido -> cliente/armazém/produtos).
 */
public class Sistema implements Persistivel, Serializable {
    private static final long serialVersionUID = 1L;
    public static final String ARQUIVO_PADRAO = "dados_armazem.dat";

    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Armazem> armazens = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();

    // ---- usuários ----
    public void cadastrarUsuario(Usuario usuario) {
        if (usuario == null) throw new IllegalArgumentException("Usuário inválido.");
        for (Usuario u : usuarios)
            if (u.getEmail().equalsIgnoreCase(usuario.getEmail()))
                throw new IllegalArgumentException("Já existe um usuário com esse e-mail.");
        usuarios.add(usuario);
    }

    /** Retorna o usuário (Cliente ou GerenteArmazem, via upcast) ou null se as credenciais não conferem. */
    public Usuario autenticar(String email, String senha) {
        for (Usuario u : usuarios) if (u.autenticar(email, senha)) return u;
        return null;
    }

    // ---- armazéns ----
    public void cadastrarArmazem(Armazem armazem, GerenteArmazem gerente) {
        if (armazem == null || gerente == null) throw new IllegalArgumentException("Armazém e gerente são obrigatórios.");
        if (gerente.getArmazem() != null) throw new IllegalStateException("Este gerente já possui um armazém cadastrado.");
        armazens.add(armazem);
        gerente.setArmazem(armazem);
    }

    public List<Armazem> listarArmazens() { return new ArrayList<>(armazens); }

    // ---- pedidos ----
    public void registrarPedido(Pedido pedido) {
        if (pedido == null || pedido.getStatus() != StatusPedido.FINALIZADO)
            throw new IllegalStateException("Só pedidos finalizados podem ser registrados.");
        pedidos.add(pedido);
    }

    public List<Pedido> listarPedidosDoCliente(Cliente cliente) {
        List<Pedido> lista = new ArrayList<>();
        for (Pedido p : pedidos) if (p.getCliente() == cliente) lista.add(p);
        return lista;
    }

    public List<Usuario> listarUsuarios() { return new ArrayList<>(usuarios); }

    // ---- persistência (RN10) ----
    @Override
    public void salvar(String caminho) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(caminho))) {
            out.writeObject(this);
        }
    }

    /** Carrega o arquivo; se ele não existir (primeira execução), devolve um sistema vazio. */
    public static Sistema carregar(String caminho) throws IOException, ClassNotFoundException {
        File arquivo = new File(caminho);
        if (!arquivo.exists()) return new Sistema();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(arquivo))) {
            return (Sistema) in.readObject();
        }
    }
}
