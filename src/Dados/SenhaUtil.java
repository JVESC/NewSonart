/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dados;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
/**
 *
 * @author jvitor
 */
public class SenhaUtil {
     private static final int ITERACOES = 210000;
    private static final int TAMANHO_SALT = 16;
    private static final int TAMANHO_HASH = 256;

    public static String gerarHash(char[] senha) throws Exception {

        byte[] salt = new byte[TAMANHO_SALT];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
            senha, salt, ITERACOES, TAMANHO_HASH
        );

        byte[] hash = SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .getEncoded();

        spec.clearPassword();

        return ITERACOES + ":"
            + Base64.getEncoder().encodeToString(salt) + ":"
            + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificarSenha(
            char[] senha, String senhaArmazenada) throws Exception {

        String[] partes = senhaArmazenada.split(":");

        if (partes.length != 3) {
            return false;
        }

        int iteracoes = Integer.parseInt(partes[0]);

        if (iteracoes < 100000 || iteracoes > 1000000) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(partes[1]);
        byte[] hashOriginal = Base64.getDecoder().decode(partes[2]);

        PBEKeySpec spec = new PBEKeySpec(
            senha, salt, iteracoes, hashOriginal.length * 8
        );

        byte[] hashCalculado = SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .getEncoded();

        spec.clearPassword();

        return java.security.MessageDigest.isEqual(
            hashOriginal, hashCalculado
        );
    }
}
