package org.example;

import org.example.dao.UserDAO;
import org.example.model.User;
import org.example.service.AuthService;

public class TestConnection {
    public static void main(String[] args) {
        try {
            UserDAO userDAO = new UserDAO();

            String username = "Zaid";
            String plainPassword = "Zaid123"; // change this to whatever you want
            String hashed = AuthService.hashPassword(plainPassword);

            User user = new User(username, hashed, User.Role.ADMIN);
            int id = userDAO.save(user);

            System.out.println("Created user with id: " + id);
            System.out.println("Username: " + username);
            System.out.println("Password: " + plainPassword);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}