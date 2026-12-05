package util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Geração e verificação de hash seguro de senhas com PBKDF2-HMAC-SHA256
 * (algoritmo nativo do Java, sem bibliotecas externas).
 *
 * Formato armazenado no banco:  pbkdf2$ITERACOES$SALT_BASE64$HASH_BASE64
 * - Cada senha recebe um salt aleatório de 16 bytes.
 * - 120.000 iterações tornam ataques de força bruta muito mais lentos.
 */
public final class PasswordHasher {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final String PREFIXO = "pbkdf2";
    private static final int ITERACOES = 120_000;
    private static final int TAMANHO_SALT = 16;
    private static final int TAMANHO_HASH_BITS = 256;

    private PasswordHasher() {
    }

    /** Gera o hash de uma senha em texto puro. */
    public static String gerarHash(String senha) {
        byte[] salt = new byte[TAMANHO_SALT];
        new SecureRandom().nextBytes(salt);
        byte[] hash = calcular(senha.toCharArray(), salt, ITERACOES);
        Base64.Encoder b64 = Base64.getEncoder();
        return PREFIXO + "$" + ITERACOES + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(hash);
    }

    /** Confere se a senha digitada corresponde ao hash armazenado. */
    public static boolean verificar(String senhaDigitada, String hashArmazenado) {
        if (senhaDigitada == null || hashArmazenado == null) {
            return false;
        }
        String[] partes = hashArmazenado.split("\\$");
        if (partes.length != 4 || !PREFIXO.equals(partes[0])) {
            return false;
        }
        int iteracoes = Integer.parseInt(partes[1]);
        byte[] salt = Base64.getDecoder().decode(partes[2]);
        byte[] hashEsperado = Base64.getDecoder().decode(partes[3]);
        byte[] hashCalculado = calcular(senhaDigitada.toCharArray(), salt, iteracoes);
        // Comparação em tempo constante (evita ataque de temporização).
        return MessageDigest.isEqual(hashEsperado, hashCalculado);
    }

    private static byte[] calcular(char[] senha, byte[] salt, int iteracoes) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha, salt, iteracoes, TAMANHO_HASH_BITS);
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Erro ao gerar hash da senha", e);
        }
    }
}
