package backend.user;/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 *
 * @author Hello
 */
    public class UserRepo {

        private static final String USERS_FILE = "users.json";
        private final ObjectMapper mapper = new ObjectMapper();
        private List<User> users;

        public UserRepo() {
            try {
                loadUsers();
            } catch (IOException e) {
                e.printStackTrace(); // Log the error
                users = new ArrayList<>(); // Fallback to an empty user list
            }
        }
        
        public void loadUsers() throws IOException {
            File file = new File(USERS_FILE);
            if (file.exists()) {
                users = mapper.readValue(file, new TypeReference<List<User>>() {
                }); // read json to java object
            } else {
                users = new ArrayList<>(); // empty arraylist created 
                saveUsers(); // Create an empty file if it doesn't exist
            }
        }

        public void saveUsers() throws IOException {
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File(USERS_FILE), users);
        }

        // Find user by ID
        public Optional<User> findById(String userId) {
            System.out.println("Looking for user ID: " + userId); // Debugging
            return users.stream()
                    .filter(user -> user.getUserId().equals(userId)) // Find user by ID
                    .findFirst();
        }
        
        // Find user by username
        public Optional<User> findByUsername(String username) {
            return users.stream()
                    .filter(user -> user.getUsername().equalsIgnoreCase(username))
                    .findFirst();
        }

        
        public Optional<User> findByEmail(String email) {
            return users.stream()
                    .filter(user -> user.getEmail().equalsIgnoreCase(email))
                    .findFirst();
        }

        public void updateProfilePhoto(String userId, String profilePhotoPath) throws IOException {
            User user = findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
            user.setProfilePhotoPath(profilePhotoPath);
            saveUsers();
        }

        public void updateCoverPhoto(String userId, String coverPhotoPath) throws IOException {
            User user = findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
            user.setCoverPhotoPath(coverPhotoPath);
            saveUsers();
        }

        // Save or update user
        public void saveUser(User updatedUser) throws IOException {
            users.removeIf(user -> user.getUserId().equals(updatedUser.getUserId()));
            users.add(updatedUser);
            saveUsers();
        }

        // Update a specific field in a user record
        public void updateField(String userId, String field, String value) throws IOException {
            User user = findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
            switch (field.toLowerCase()) {
                case "bio" ->
                    user.setBio(value);
                case "profilephoto" ->
                    user.setProfilePhotoPath(value);
                case "coverphoto" ->
                    user.setCoverPhotoPath(value);
                case "status" ->
                    user.setStatus(value);
                default ->
                    throw new IllegalArgumentException("Invalid field: " + field);
            }
            saveUser(user);
        }

        // Update user password
        public void updatePassword(String userId, String hashedPassword) throws IOException {
            User user = findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
            user.setPassword(hashedPassword);
            saveUser(user);
        }

        // Check if a user exists
        public boolean userExists(String userId) {
            return findById(userId).isPresent();
        }

        // Retrieve all users
        public List<User> getAllUsers() {
            return new ArrayList<>(users);
        }

        // Add a friend to a user
        public void addFriend(String userId, String friendId) throws IOException {
            if (!userExists(friendId)) {
                throw new IllegalArgumentException("Friend ID not found: " + friendId);
            }
            User user = findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
            if (!user.getFriends().contains(friendId)) {
                user.getFriends().add(friendId);
                saveUser(user);
            }
        }

        // Remove a friend from a user
        public void removeFriend(String userId, String friendId) throws IOException {
            User user = findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
            if (user.getFriends().remove(friendId)) {
                saveUser(user);
            } else {
                throw new IllegalArgumentException("Friend ID not found in user's friend list: " + friendId);
            }
        }

        public List<User> getFriends(String userId) {
            Optional<User> userOptional = findById(userId);
            if (userOptional.isPresent()) {
                User user = userOptional.get(); // unwrap user object
                return user.getFriends().stream()
                        .map(friendId -> findById(friendId).orElse(null))
                        .filter(friend -> friend != null)
                        .collect(Collectors.toList());
            }
            return new ArrayList<>(); // empty arraylist not null to avoid null pointer exception
        }
        
        public void addPendingFriendRequest(String receiverId, String senderId) throws IOException {
            User receiver = findById(receiverId).orElseThrow(() -> new IllegalArgumentException("Receiver not found: " + receiverId));
            if (!receiver.getPendingFriendRequests().contains(senderId)) {
                receiver.getPendingFriendRequests().add(senderId);
                saveUser(receiver);
            } else {
                System.out.println("Pending friend request already exists from: " + senderId);
            }
        }

        // Remove a pending friend request from a user
        public void removePendingFriendRequest(String receiverId, String senderId) throws IOException {
            User receiver = findById(receiverId).orElseThrow(() -> new IllegalArgumentException("Receiver not found: " + receiverId));
            if (receiver.getPendingFriendRequests().remove(senderId)) {
                saveUser(receiver);
            } else {
                throw new IllegalArgumentException("Pending friend request not found from sender: " + senderId);
            }
        }

        // Add a sent friend request to a user
        public void addSentFriendRequest(String senderId, String receiverId) throws IOException {
            User sender = findById(senderId).orElseThrow(() -> new IllegalArgumentException("Sender not found: " + senderId));
            if (!sender.getSentFriendRequests().contains(receiverId)) {
                sender.getSentFriendRequests().add(receiverId);
                saveUser(sender);
            } else {
                System.out.println("Friend request already sent to: " + receiverId);
            }
        }

        // Remove a sent friend request from a user
        public void removeSentFriendRequest(String senderId, String receiverId) throws IOException {
            User sender = findById(senderId).orElseThrow(() -> new IllegalArgumentException("Sender not found: " + senderId));
            if (sender.getSentFriendRequests().remove(receiverId)) {
                saveUser(sender);
            } else {
                throw new IllegalArgumentException("Sent friend request not found to: " + receiverId);
            }
        }

        // Retrieve all pending friend requests for a user
        public List<User> getPendingFriendRequests(String userId) {
            User user = findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
            return user.getPendingFriendRequests().stream()
                    .map(requesterId -> findById(requesterId).orElse(null))
                    .filter(requester -> requester != null)
                    .collect(Collectors.toList());
        }

        // Retrieve all sent friend requests for a user
        public List<User> getSentFriendRequests(String userId) {
            User user = findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
            return user.getSentFriendRequests().stream()
                    .map(receiverId -> findById(receiverId).orElse(null))
                    .filter(receiver -> receiver != null)
                    .collect(Collectors.toList());
        }

        // Check if a user is a friend of another user
        public boolean isFriend(String userId, String friendId) {
            User user = findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
            return user.getFriends().contains(friendId);
        }
        
    }
