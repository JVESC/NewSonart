package Dados;

/** Dados de um usuário, como a tela de administração precisa deles. */
public class Usuario {
    public int id;
    public String nome;
    public String email;
    public boolean admin;
    public String fotoPerfil;   // caminho local da foto (pode ser null)
}