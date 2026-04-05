package pe.edu.idat.examen_final.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Cipher;

import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import java.util.Base64;

@Service
public class CryptoService {
    
    private static final String AES = "AES/GCM/NoPadding";
    private static final byte[] IV = "123456789012".getBytes(); // 12 bytes para GCM

    private final SecretKeySpec secretKey;

    // Inyectamos directamente la variable de entorno
    public CryptoService(@Value("${crypto.aes.key}") String base64Key) {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        this.secretKey = new SecretKeySpec(keyBytes, "AES");
    }

    public String encrypt(String data) {
        try {
            Cipher cipher = Cipher.getInstance(AES);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(128, IV));
            byte[] encrypted = cipher.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(encrypted);
        } catch(Exception e) {
            throw new RuntimeException("Error al encriptar", e);
        }
    }

    public String decrypt(String data) {
        try {
            Cipher cipher = Cipher.getInstance(AES);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(128, IV));
            byte[] decoded = Base64.getDecoder().decode(data);
            return new String(cipher.doFinal(decoded));
        } catch(Exception e) {
            throw new RuntimeException("Error al desencriptar", e);
        }
    }
}