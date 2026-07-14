package org.example.service;

import org.example.dao.UserDAO;
import org.example.model.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.HexFormat;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Checks username + password against the database.
     * Returns the User if correct, or null if username doesn't exist or password is wrong.
     */
    public User login(String username, String plainPassword) throws SQLException {
        User user = userDAO.findByUsername(username);
        if (user == null) {
            return null; // no such username
        }

        String hashedInput = hashPassword(plainPassword);
        if (hashedInput.equals(user.getPasswordHash())) {
            return user; // correct password
        }
        return null; // wrong password
    }

    /**
     * Hashes a plain password using SHA-256. We never store or compare plain text passwords.
     */
    public static String hashPassword(String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(plainPassword.getBytes());
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hashing algorithm not available", e);
        }
    }
}