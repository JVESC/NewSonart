/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dados;

/**
 *
 * @author jvitor
 */
public class SessaoUsuario {
    private static Integer idUsuario;
    private static String nome;
    private static String email;
    private static boolean admin;
    private static int anoe;

    public static void iniciarSessao(
            int id, String nomeUsuario,
            String emailUsuario, boolean administrador, int ano) {

        idUsuario = id;
        nome = nomeUsuario;
        email = emailUsuario;
        admin = administrador;
        anoe = ano;
    }

    public static int getAno(){
        return anoe;
    }
    
    public static Integer getIdUsuario() {
        return idUsuario;
    }

    public static String getNome() {
        return nome;
    }

    public static String getEmail() {
        return email;
    }

    public static boolean isAdmin() {
        return admin;
    }

    public static boolean estaLogado() {
        return idUsuario != null;
    }

    public static void encerrarSessao() {
        idUsuario = null;
        nome = null;
        email = null;
        admin = false;
        anoe = 0;
    }
    
    
  public static void atualizarNome(String novoNome) {
    nome = novoNome;
}

  public static void atualizarEmail(String novoEmail) {
    email = novoEmail;
}

}
