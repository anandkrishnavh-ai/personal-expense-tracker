package service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtil {

    private static final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    private PasswordUtil() {
        // Prevent object creation
    }

    public static String hashPassword(String password) {
        return encoder.encode(password);
    }

    public static boolean verifyPassword(String rawPassword, String storedPassword) {
        return encoder.matches(rawPassword, storedPassword);
    }

    public static boolean isHashed(String password) {
        return password != null && password.startsWith("$2");
    }
}