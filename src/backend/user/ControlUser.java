package backend.user;/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import backend.Validations.AuthenticationService;
import backend.Validations.Validations;
import backend.Validations.PasswordUtil;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import javax.swing.JOptionPane;

public class ControlUser {

    private AuthenticationService authenticationService;
    private UserRepo userRepository;
    private List<User> users;
    private String loggedInUserId;

    public ControlUser(AuthenticationService authenticationService, UserRepo userRepository) throws IOException {
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
        this.users = userRepository.getAllUsers();
        this.loggedInUserId = null;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }

    public boolean signup(String email, String username, String password, String confirmPassword, String dateOfBirth, String gender) throws IOException, Exception {
        if (!Validations.validateEmailFormat(email)) {
            JOptionPane.showMessageDialog(null, "Invalid email format.");
            return false;
        }

        if (!Validations.validatePassword(password)) {
            JOptionPane.showMessageDialog(null, "Password must be at least 8 characters long, containing one alphabet and one special character.");
            return false;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(null, "Passwords do not match.");
            return false;
        }

        if (users.stream().anyMatch(user -> user.getEmail().equals(email))) {
            JOptionPane.showMessageDialog(null, "Email already exists.");
            return false;
        }

        String hashedPassword;
        try {
            hashedPassword = PasswordUtil.hashPassword(password);
        } catch (NoSuchAlgorithmException e) {
            JOptionPane.showMessageDialog(null, "Error hashing password.");
            return false;
        }

        User newUser = UserFactory.createUser(email, username, hashedPassword, dateOfBirth, gender);

        users.add(newUser);
        userRepository.saveUser(newUser);
        JOptionPane.showMessageDialog(null, "Signup successful!");
        return true;
    }

    public boolean login(String email, String password) throws IOException {
        if (!Validations.validateEmailFormat(email)) {
            JOptionPane.showMessageDialog(null, "Invalid email format.");
            return false;
        }
        if (!Validations.validatePassword(password)) {
            JOptionPane.showMessageDialog(null, "Invalid password format.");
            return false;
        }

        try {
            String hashedPassword = PasswordUtil.hashPassword(password);

            User user = users.stream().filter(u -> u.getEmail().equals(email)).findFirst().orElse(null);

            if (user != null && user.getPassword().equals(hashedPassword)) {
                JOptionPane.showMessageDialog(null, "Login successful!");
                user.setStatus("online");
                userRepository.saveUser(user);
                loggedInUserId = user.getUserId(); // Set the logged-in user ID
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "An error occurred during login.");
            return false;
        }

        JOptionPane.showMessageDialog(null, "Invalid credentials.");
        return false;
    }

    public void logout(String email) throws IOException {
        User user = users.stream().filter(u -> u.getEmail().equals(email)).findFirst().orElse(null);
        if (user != null) {
            user.setStatus("offline");
            userRepository.saveUser(user);
        }
    }

    public User getUserByEmail(String email) {
        return users.stream().filter(user -> user.getEmail().equals(email)).findFirst().orElse(null);
    }

    public User getUserByID(String ID) {
        return users.stream().filter(user -> user.getUserId().equals(ID)).findFirst().orElse(null);
    }

    public User getUserByUsername(String username) {
        return users.stream().filter(user -> user.getUsername().equals(username)).findFirst().orElse(null);
    }
    
    public String getLoggedInUserId() {
        if (loggedInUserId == null || loggedInUserId.isEmpty()) {
            System.err.println("Error: No user is logged in.");
            throw new IllegalStateException("No user is currently logged in.");
        }
        return loggedInUserId;
    }
}

