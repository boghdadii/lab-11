package backend.user;/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.util.ArrayList;
import java.util.UUID;

/**
 * Factory class for creating User instances
 */
public class UserFactory {

    // Factory method to create a new User instance
    public static User createUser(String email, String username, String password, String dateOfBirth, String gender) {
        return new User(
            UUID.randomUUID().toString(), // Generate unique user ID
            email,
            username,
            password,
            dateOfBirth,
            gender,
            "offline",
            "",
            "",
            "",
            new ArrayList<>(),
            new ArrayList<>(),
            new ArrayList<>(),
            new ArrayList<>() 
        );
    }
}

