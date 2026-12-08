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

    public static void iniciarSessao(
            int id, String nomeUsuario,
            String emailUsuario, boolean administrador) {

        idUsuario = id;
        nome = nomeUsuario;
        email = emailUsuario;
        admin = administrador;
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
    }
}
