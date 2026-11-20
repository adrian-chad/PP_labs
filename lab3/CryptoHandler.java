package org.busfactory;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;

public class CryptoHandler {

    // 1. Хэширование пароля алгоритмом MD5
    public static String hashPasswordMD5(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка MD5 хэширования: " + e.getMessage(), e);
        }
    }

    // Проверка пароля по его MD5-хэшу
    public static boolean verifyPassword(String inputPassword, String storedMd5Hash) {
        return hashPasswordMD5(inputPassword).equalsIgnoreCase(storedMd5Hash);
    }

    // Генерация 128-битного AES-ключа из произвольной строковой парольной фразы
    private static SecretKeySpec getAesKey(String secretKey) throws Exception {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        keyBytes = sha.digest(keyBytes);
        keyBytes = Arrays.copyOf(keyBytes, 16); // 16 байт = 128 бит для AES
        return new SecretKeySpec(keyBytes, "AES");
    }

    // 2. Шифрование строки данных алгоритмом AES с ключом
    public static String encryptText(String plainText, String secretKey) {
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, getAesKey(secretKey));
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка шифрования данных: " + e.getMessage(), e);
        }
    }

    // 3. Расшифровка строки данных алгоритмом AES с ключом
    public static String decryptText(String encryptedBase64, String secretKey) {
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, getAesKey(secretKey));
            byte[] decoded = Base64.getDecoder().decode(encryptedBase64);
            byte[] decrypted = cipher.doFinal(decoded);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка расшифровки (неверный ключ или повреждённые данные): " + e.getMessage(), e);
        }
    }

    // Шифрование файла целиком (например, buses.txt -> buses.enc)
    public static void encryptFile(String sourcePath, String destPath, String secretKey) throws Exception {
        String content = Files.readString(Path.of(sourcePath), StandardCharsets.UTF_8);
        String encrypted = encryptText(content, secretKey);
        Files.writeString(Path.of(destPath), encrypted, StandardCharsets.UTF_8);
    }

    // Расшифровка файла целиком (например, buses.enc -> buses_decrypted.txt)
    public static void decryptFile(String encryptedPath, String destPath, String secretKey) throws Exception {
        String encryptedContent = Files.readString(Path.of(encryptedPath), StandardCharsets.UTF_8);
        String decrypted = decryptText(encryptedContent, secretKey);
        Files.writeString(Path.of(destPath), decrypted, StandardCharsets.UTF_8);
    }
}
