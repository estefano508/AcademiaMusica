package edu.org.usuario.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;

/** Protege claves con un pepper y el salt individual que genera BCrypt. */
@Component
public class PasswordHashing {
    private static final String PREFIX = "{pepper-v1}";
    private final PasswordEncoder bcrypt;
    private final byte[] pepper;
    private final byte[] previous;

    public PasswordHashing(PasswordEncoder bcrypt, @Value("${restaurante.password.pepper}") String pepper,
                           @Value("${restaurante.password.previous-pepper:}") String previous) {
        this.bcrypt = bcrypt;
        this.pepper = key(pepper);
        this.previous = previous.isBlank() ? null : key(previous);
    }

    public String encode(String password) {
        return PREFIX + bcrypt.encode(prepare(password, pepper));
    }

    public boolean matches(String password, String hash) {
        if (!hash.startsWith(PREFIX)) {
            return hash.startsWith("$2") && bcrypt.matches(password, hash);
        }
        String encoded = hash.substring(PREFIX.length());
        return bcrypt.matches(prepare(password, pepper), encoded)
                || (previous != null && bcrypt.matches(prepare(password, previous), encoded));
    }

    public boolean needsUpgrade(String password, String hash) {
        return !hash.startsWith(PREFIX) || bcrypt.upgradeEncoding(hash.substring(PREFIX.length()))
                || (previous != null && !bcrypt.matches(prepare(password, pepper), hash.substring(PREFIX.length())));
    }

    private static byte[] key(String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) throw new IllegalStateException("Configura un pepper de al menos 32 bytes");
        return bytes;
    }

    // HMAC entrega una entrada de longitud fija, por debajo del límite de BCrypt.
    private static String prepare(String password, byte[] key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(password.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("No se pudo inicializar la protección de contraseñas");
        }
    }
}
