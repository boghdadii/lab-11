/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.Validations;

import backend.user.User;

import java.util.Map;

/**
 *
 * @author Hello
 */
public class AuthenticationServiceImp implements AuthenticationService {
    private Map<String, User> users;

    public AuthenticationServiceImp(Map<String, User> users) {
        this.users = users;
    }

    @Override
    public boolean authenticate(String email, String password) {
        for(User user:users.values()){
            if(user.getEmail().equals(email)&&user.getPassword().equals(password)){
                return true;
            }
        }
        return false;
    }
}
