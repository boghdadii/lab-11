package backend.friend;

import backend.user.User;
import backend.user.UserRepo;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class FriendService {

    private final UserRepo userRepo;

    public FriendService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public void sendFriendRequest(String senderId, String receiverId) throws IOException {
        User sender = userRepo.findById(senderId).orElseThrow(() -> new IllegalArgumentException("Sender not found"));
        User receiver = userRepo.findById(receiverId).orElseThrow(() -> new IllegalArgumentException("Receiver not found"));

        // Ensure no duplicate requests or existing friendships
        if (sender.getFriends().contains(receiverId)) {
            throw new IllegalArgumentException("You are already friends with this user.");
        }
        if (sender.getSentFriendRequests().contains(receiverId)) {
            throw new IllegalArgumentException("Friend request already sent.");
        }

        // Add the friend request to sender and receiver
        sender.addSentFriendRequest(receiverId);
        receiver.addPendingRequest(senderId);

        System.out.println("Added to sentFriendRequests for sender: " + sender.getSentFriendRequests());
        System.out.println("Added to pendingFriendRequests for receiver: " + receiver.getPendingFriendRequests());

        // Remove receiver from sender's friend suggestions
        removeFromSuggestions(senderId, receiverId);

        // Save updates
        userRepo.saveUser(sender);
        userRepo.saveUser(receiver);
    }

    public void acceptFriendRequest(String receiverId, String senderId) throws IOException {
        User receiver = userRepo.findById(receiverId).orElseThrow(() -> new IllegalArgumentException("Receiver not found"));
        User sender = userRepo.findById(senderId).orElseThrow(() -> new IllegalArgumentException("Sender not found"));

        if (!receiver.getPendingFriendRequests().remove(senderId)) {
            throw new IllegalArgumentException("No pending friend request from this user.");
        }

        sender.getFriends().add(receiverId);
        receiver.getFriends().add(senderId);

        System.out.println("Added to friends list for receiver: " + receiver.getFriends());
        System.out.println("Added to friends list for sender: " + sender.getFriends());

        userRepo.saveUser(receiver);
        userRepo.saveUser(sender);
    }

    public void declineFriendRequest(String receiverId, String senderId) throws IOException {
        User receiver = userRepo.findById(receiverId).orElseThrow(() -> new IllegalArgumentException("Receiver not found"));

        if (!receiver.getPendingFriendRequests().remove(senderId)) {
            throw new IllegalArgumentException("No pending friend request from this user.");
        }

        System.out.println("Removed from pendingFriendRequests for receiver: " + receiver.getPendingFriendRequests());

        userRepo.saveUser(receiver);
    }

    public List<User> suggestFriends(String userId) {
        User user = userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<String> blockedUsers = user.getBlockedUsers();
        List<User> allUsers = userRepo.getAllUsers();

        // Exclude blocked users and already friends
        return allUsers.stream()
                .filter(u -> !blockedUsers.contains(u.getUserId())) // Exclude blocked users
                .filter(u -> !user.getFriends().contains(u.getUserId())) // Exclude friends
                .filter(u -> !u.getUserId().equals(userId)) // Exclude the user themselves
                .collect(Collectors.toList());
    }

    public void blockUser(String userId, String friendId) throws IOException {
        User user = userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        User friend = userRepo.findById(friendId).orElseThrow(() -> new IllegalArgumentException("Friend not found"));

        user.getBlockedUsers().add(friendId);
        user.getFriends().remove(friendId);
        friend.getFriends().remove(userId);

        System.out.println("Blocked user: " + friendId + " by " + userId);

        userRepo.saveUser(user);
        userRepo.saveUser(friend);
    }

    public void removeFriend(String userId, String friendId) throws IOException {
        User user = userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        User friend = userRepo.findById(friendId).orElseThrow(() -> new IllegalArgumentException("Friend not found"));

        user.getFriends().remove(friendId);
        friend.getFriends().remove(userId);

        System.out.println("Removed friend relationship between: " + userId + " and " + friendId);

        userRepo.saveUser(user);
        userRepo.saveUser(friend);
    }

    public List<User> getFriends(String userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        return user.getFriends().stream()
                .map(friendId -> userRepo.findById(friendId).orElse(null))
                .filter(friend -> friend != null)
                .collect(Collectors.toList());
    }

    public boolean isFriend(String userId, String friendId) {
        User user = userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return user.getFriends().contains(friendId);
    }

    public void removeFromSuggestions(String userId, String friendId) {
        try {
            User user = userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));

            // Ensure only suggestions are updated
            user.getSentFriendRequests().remove(friendId);
            System.out.println("Updated suggestions for user: " + userId);

            userRepo.saveUser(user);
        } catch (IOException ex) {
            System.err.println("Error updating user suggestions: " + ex.getMessage());
        }
    }

    public String getFriendStatus(String friendId) {
        User friend = userRepo.findById(friendId).orElseThrow(() -> new IllegalArgumentException("Friend not found"));
        return friend.getStatus();
    }
}
