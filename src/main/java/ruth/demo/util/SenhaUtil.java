package ruth.demo.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class SenhaUtil {

    private static final int ITERACOES = 65536;
    private static final int TAMANHO_CHAVE_BITS = 256;
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";

    private SenhaUtil() {}

    public static String gerarHash(String senhaPura) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] hash = derivarChave(senhaPura, salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificar(String senhaPura, String hashArmazenado) {
        if (senhaPura == null || hashArmazenado == null || !hashArmazenado.contains(":")) {
            return false;
        }
        String[] partes = hashArmazenado.split(":");
        if (partes.length != 2) {
            return false;
        }
        try {
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[1]);
            byte[] hashCalculado = derivarChave(senhaPura, salt);
            return MessageDigest.isEqual(hashEsperado, hashCalculado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derivarChave(String senhaPura, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senhaPura.toCharArray(), salt, ITERACOES, TAMANHO_CHAVE_BITS);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO);
            return skf.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao processar hash da senha.", e);
        }
    }
}