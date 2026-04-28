package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final Path CONFIG_PATH = Path.of("config.properties");
    private static final Path ACCOUNTS_PATH = Path.of("accounts.properties");
    private static final String DEFAULT_USERNAME = "admin";
    private static final String DEFAULT_PASSWORD_HASH = "8eb2961d9750214f76ff37133422ee3f48100588caa32566007a6d33bea8b5fc";
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final Duration LOCKOUT_DURATION = Duration.ofMinutes(1);
    private final Map<String, Integer> failedAttempts = new HashMap<>();
    private final Map<String, Instant> lockedUntil = new HashMap<>();

    public String authenticate(String username, String password) {
        String normalizedUsername = username == null ? "" : username.trim();
        if (normalizedUsername.isEmpty()) {
            return "Username is required.";
        }

        Instant lockExpiry = lockedUntil.get(normalizedUsername);
        if (lockExpiry != null && lockExpiry.isAfter(Instant.now())) {
            long secondsRemaining = Duration.between(Instant.now(), lockExpiry).getSeconds();
            return "Too many failed attempts. Try again in " + Math.max(secondsRemaining, 1) + " seconds.";
        }

        try {
            ensureAccountsFile();
            Properties accounts = loadAccounts();
            String expectedPasswordHash = accounts.getProperty(normalizedUsername);
            if (expectedPasswordHash != null && expectedPasswordHash.equals(hash(password))) {
                failedAttempts.remove(normalizedUsername);
                lockedUntil.remove(normalizedUsername);
                return null;
            }

            int attempts = failedAttempts.getOrDefault(normalizedUsername, 0) + 1;
            failedAttempts.put(normalizedUsername, attempts);
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                lockedUntil.put(normalizedUsername, Instant.now().plus(LOCKOUT_DURATION));
                failedAttempts.remove(normalizedUsername);
                return "Too many failed attempts. Account locked for 60 seconds.";
            }

            return "Invalid username or password. Attempts remaining: " + (MAX_FAILED_ATTEMPTS - attempts) + ".";
        } catch (IOException | NoSuchAlgorithmException e) {
            return "Authentication failed: " + e.getMessage();
        }
    }

    public String register(String username, String password) {
        String normalizedUsername = username == null ? "" : username.trim();
        if (normalizedUsername.isEmpty()) {
            return "Username is required.";
        }
        if (normalizedUsername.contains("=") || normalizedUsername.contains(":") || normalizedUsername.contains(" ")) {
            return "Username must not contain spaces, '=' or ':'.";
        }
        String passwordPolicyError = validatePassword(password);
        if (passwordPolicyError != null) {
            return passwordPolicyError;
        }

        try {
            ensureAccountsFile();
            Properties accounts = loadAccounts();
            if (accounts.containsKey(normalizedUsername)) {
                return "That username already exists.";
            }

            accounts.setProperty(normalizedUsername, hash(password));
            saveAccounts(accounts);
            return "Account created for " + normalizedUsername + ".";
        } catch (IOException | NoSuchAlgorithmException e) {
            return "Could not create account: " + e.getMessage();
        }
    }

    public String getAccountsFileLocation() {
        return ACCOUNTS_PATH.toAbsolutePath().toString();
    }

    public String getPasswordPolicyDescription() {
        return "Password must be at least 8 characters and include uppercase, lowercase, a number, and a special character.";
    }

    private void ensureAccountsFile() throws IOException {
        if (Files.exists(ACCOUNTS_PATH)) {
            return;
        }

        Properties properties = loadConfigProperties();
        String username = properties.getProperty("app.username", DEFAULT_USERNAME);
        String passwordHash = properties.getProperty("app.password.hash", DEFAULT_PASSWORD_HASH);

        Properties accounts = new Properties();
        accounts.setProperty(username, passwordHash);
        saveAccounts(accounts);
    }

    private Properties loadAccounts() throws IOException {
        Properties properties = new Properties();
        if (!Files.exists(ACCOUNTS_PATH)) {
            return properties;
        }

        try (InputStream inputStream = Files.newInputStream(ACCOUNTS_PATH)) {
            properties.load(inputStream);
        }
        return properties;
    }

    private void saveAccounts(Properties accounts) throws IOException {
        try (OutputStream outputStream = Files.newOutputStream(ACCOUNTS_PATH)) {
            accounts.store(outputStream, "Local app accounts");
        }
    }

    private Properties loadConfigProperties() throws IOException {
        Properties properties = new Properties();
        if (!Files.exists(CONFIG_PATH)) {
            return properties;
        }

        try (InputStream inputStream = Files.newInputStream(CONFIG_PATH)) {
            properties.load(inputStream);
        }
        return properties;
    }

    private String hash(String value) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] bytes = digest.digest(value.getBytes());
        StringBuilder hex = new StringBuilder();
        for (byte current : bytes) {
            hex.append(String.format("%02x", current));
        }
        return hex.toString();
    }

    private String validatePassword(String password) {
        if (password == null || password.length() < 8) {
            return getPasswordPolicyDescription();
        }

        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char current : password.toCharArray()) {
            if (Character.isUpperCase(current)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(current)) {
                hasLowercase = true;
            } else if (Character.isDigit(current)) {
                hasDigit = true;
            } else if (!Character.isWhitespace(current)) {
                hasSpecial = true;
            }
        }

        if (hasUppercase && hasLowercase && hasDigit && hasSpecial) {
            return null;
        }
        return getPasswordPolicyDescription();
    }
}
