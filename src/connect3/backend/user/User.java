package backend.user;/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class User {
    private String userId;
    private String email;
    private String username;
    private String password;
    private String dateOfBirth;
    private String gender;
    private String status;
    private String profilePhotoPath;
    private String coverPhotoPath;
    private String bio;
    private List<String> friends;
    private List<String> pendingFriendRequests;
    private List<String> blockedUsers;
    private List<String> sentFriendRequests; // NEW: Track sent friend requests

    // Constructor with parameters
    public User(String userId, String email, String username, String password, String dateOfBirth, String gender,
                String status, String profilePhotoPath, String coverPhotoPath, String bio, List<String> friends,
                List<String> pendingFriendRequests, List<String> blockedUsers, List<String> sentFriendRequests) {
        this.userId = UUID.randomUUID().toString();
        this.email = email;
        this.username = username;
        this.password = password;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.status = status;
        this.profilePhotoPath = profilePhotoPath;
        this.coverPhotoPath = coverPhotoPath;
        this.bio = bio;
        this.friends = friends;
        this.pendingFriendRequests = pendingFriendRequests;
        this.blockedUsers = blockedUsers;
        this.sentFriendRequests = sentFriendRequests;
    }

    public User() {
        this.friends = new ArrayList<>();
        this.pendingFriendRequests = new ArrayList<>();
        this.blockedUsers = new ArrayList<>();
        this.sentFriendRequests = new ArrayList<>();
    }

    public List<String> getSentFriendRequests() {
        return sentFriendRequests;
    }

    public void setSentFriendRequests(List<String> sentFriendRequests) {
        this.sentFriendRequests = sentFriendRequests;
    }

    public void addSentFriendRequest(String receiverId) {
        if (!sentFriendRequests.contains(receiverId)) {
            sentFriendRequests.add(receiverId);
        }
    }

    public void removeSentFriendRequest(String receiverId) {
        sentFriendRequests.remove(receiverId);
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getProfilePhotoPath() {
        return profilePhotoPath;
    }

    public void setProfilePhotoPath(String profilePhotoPath) {
        this.profilePhotoPath = profilePhotoPath;
    }

    public String getCoverPhotoPath() {
        return coverPhotoPath;
    }

    public void setCoverPhotoPath(String coverPhotoPath) {
        this.coverPhotoPath = coverPhotoPath;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getFriends() {
        return friends;
    }

    public void setFriends(List<String> friends) {
        this.friends = friends;
    }

    public List<String> getPendingFriendRequests() {
        return pendingFriendRequests;
    }

    public void setPendingFriendRequests(List<String> pendingFriendRequests) {
        this.pendingFriendRequests = pendingFriendRequests;
    }

    public List<String> getBlockedUsers() {
        return blockedUsers;
    }

    public void setBlockedUsers(List<String> blockedUsers) {
        this.blockedUsers = blockedUsers;
    }

    public void addFriend(String friendId) {
        if (!friends.contains(friendId)) {
            friends.add(friendId);
        }
    }

    public void removeFriend(String friendId) {
        friends.remove(friendId);
    }

    public void addPendingRequest(String senderId) {
        if (!pendingFriendRequests.contains(senderId)) {
            pendingFriendRequests.add(senderId);
        }
    }

    public void removePendingRequest(String senderId) {
        pendingFriendRequests.remove(senderId);
    }

    public void blockUser(String userId) {
        if (!blockedUsers.contains(userId)) {
            blockedUsers.add(userId);
        }
    }

    public User findUserByID(String userID) {
        if (this.userId.equals(userID)) {
            return this; // Return the current user object if IDs match
        } else {
            return null; // Return null if user ID doesn't match
        }
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", email='" + email + '\'' +
                ", username='" + username + '\'' +
                ", status='" + status + '\'' +
                ", friends=" + friends +
                ", pendingFriendRequests=" + pendingFriendRequests +
                ", blockedUsers=" + blockedUsers +
                ", sentFriendRequests=" + sentFriendRequests +
                '}';
    }
}

