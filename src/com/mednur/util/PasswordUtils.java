package com.mednur.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * PasswordUtils — Utilidad para hash seguro de contraseñas.
 * Implementa SHA-256 con salt aleatorio para autenticación de usuarios.
 */
public class PasswordUtils {

    private static final SecureRandom RANDOM = new SecureRandom();

    /** Genera un salt aleatorio de 16 bytes en hex */
    public static String generarSalt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return bytesToHex(salt);
    }

    /**
     * Hashea una contraseña con SHA-256 + salt.
     * @param password  Contraseña en texto plano
     * @param salt      Salt generado por generarSalt()
     * @return          Hash SHA-256 en hexadecimal
     */
    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String input = password + salt;
            byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 no disponible", e);
        }
    }

    /**
     * Verifica si una contraseña en texto plano coincide con el hash almacenado.
     * @param password      Contraseña ingresada por el usuario
     * @param salt          Salt almacenado en la BD
     * @param hashAlmacenado Hash almacenado en la BD
     * @return true si la contraseña es correcta
     */
    public static boolean verificarPassword(String password, String salt, String hashAlmacenado) {
        String hashCalculado = hashPassword(password, salt);
        return hashCalculado.equalsIgnoreCase(hashAlmacenado);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /** Método de utilidad para generar un hash listo para insertar en BD */
    public static String[] generarHashConSalt(String password) {
        String salt = generarSalt();
        String hash = hashPassword(password, salt);
        return new String[]{hash, salt};
    }
}
