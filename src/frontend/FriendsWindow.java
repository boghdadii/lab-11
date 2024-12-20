/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package frontend;


import backend.content.PostRepo;
import backend.friend.FriendService;
import backend.group.GroupRepo;
import backend.notifications.NotificationRepo;
import backend.notifications.NotificationService;
import backend.user.Profile;
import backend.user.User;
import backend.user.UserRepo;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.util.List;

import javax.swing.*;

public class FriendsWindow extends JFrame {

    private final FriendService friendService;
    private final Profile profileManager;
    private final String loggedInUserId;
    private final UserRepo userRepo;

        public FriendsWindow(FriendService friendService, Profile profileManager, String loggedInUserId, UserRepo userRepo) {
        this.friendService = friendService;
        this.profileManager = profileManager;
        this.loggedInUserId = loggedInUserId;
        this.userRepo = userRepo;

        setTitle("Friends Management");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // Create Tabs for Friend Management
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Friend Requests", createFriendRequestsPanel());
        tabbedPane.addTab("Friend List", createFriendListPanel());
        tabbedPane.addTab("Friend Suggestions", createFriendSuggestionsPanel());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("Refresh");
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Refresh Button Action Listener
        refreshButton.addActionListener(e -> {
            dispose(); // Close the current FriendsWindow
            new FriendsWindow(friendService, profileManager, loggedInUserId, userRepo).setVisible(true); // Open a new instance
        });


        add(tabbedPane, BorderLayout.CENTER);
        
    }

    // Panel to handle friend requests
    private JPanel createFriendRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> requestsList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(requestsList);

        JButton acceptButton = new JButton("Accept");
        JButton declineButton = new JButton("Decline");

        List<String> pendingRequests = profileManager.getUserProfile(loggedInUserId).getPendingFriendRequests();
        for (String requesterId : pendingRequests) {
            User requester = profileManager.getUserProfile(requesterId);
            listModel.addElement(requester.getUsername() + " (" + requester.getEmail() + ")");
        }

        acceptButton.addActionListener(e -> {
            int selectedIndex = requestsList.getSelectedIndex();
            if (selectedIndex != -1) {
                String requesterDetails = listModel.get(selectedIndex); // e.g., "username (email)"
                try {
                    String senderId = extractUserIdFromDisplay(requesterDetails); // Get user ID
                    friendService.acceptFriendRequest(loggedInUserId, senderId);
                    listModel.remove(selectedIndex);
                    JOptionPane.showMessageDialog(this, "Friend request accepted.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        });

        declineButton.addActionListener(e -> {
            int selectedIndex = requestsList.getSelectedIndex();
            if (selectedIndex != -1) {
                String requesterDetails = listModel.get(selectedIndex); // e.g., "username (email)"
                try {
                    String senderId = extractUserIdFromDisplay(requesterDetails); // Get user ID
                    friendService.declineFriendRequest(loggedInUserId, senderId);
                    listModel.remove(selectedIndex);
                    JOptionPane.showMessageDialog(this, "Friend request declined.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        });

        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(acceptButton);
        buttonPanel.add(declineButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Panel to handle friend list
    private JPanel createFriendListPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    DefaultListModel<String> listModel = new DefaultListModel<>();
    JList<String> friendsList = new JList<>(listModel);
    JScrollPane scrollPane = new JScrollPane(friendsList);

    JButton blockButton = new JButton("Block");
    JButton removeButton = new JButton("Remove");

    // Load friend list
    List<User> friends = profileManager.getFriends(loggedInUserId);
    for (User friend : friends) {
        listModel.addElement(friend.getUsername() + " (" + friend.getEmail() + ")");
    }

    // Block Friend Button Logic
    blockButton.addActionListener(e -> {
        int selectedIndex = friendsList.getSelectedIndex();
        if (selectedIndex != -1) {
            String friendDetails = listModel.get(selectedIndex); // e.g., "username (email)"
            try {
                String friendId = extractUserIdFromDisplay(friendDetails); // Extract user ID from displayed text

                // Block the friend and remove from friends list
                friendService.blockUser(loggedInUserId, friendId);
                friendService.removeFriend(loggedInUserId, friendId); // Remove the friend
                friendService.removeFriend(friendId, loggedInUserId); // Remove the blocker from the friend's list

                listModel.removeElementAt(selectedIndex); // Update the UI
                JOptionPane.showMessageDialog(this, "Friend blocked and removed successfully.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a friend to block.");
        }
    });

    // Remove Friend Button Logic
    removeButton.addActionListener(e -> {
        int selectedIndex = friendsList.getSelectedIndex();
        if (selectedIndex != -1) {
            String friendDetails = listModel.get(selectedIndex); // e.g., "username (email)"
            try {
                String friendId = extractUserIdFromDisplay(friendDetails); // Extract user ID from displayed text

                // Remove the friend from the friend list only
                friendService.removeFriend(loggedInUserId, friendId); // Remove the friend
                friendService.removeFriend(friendId, loggedInUserId); // Remove the user from the friend's list

                listModel.removeElementAt(selectedIndex); // Update the UI
                JOptionPane.showMessageDialog(this, "Friend removed successfully.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a friend to remove.");
        }
    });

    panel.add(scrollPane, BorderLayout.CENTER);

    JPanel buttonPanel = new JPanel(new FlowLayout());
    buttonPanel.add(blockButton);
    buttonPanel.add(removeButton);
    panel.add(buttonPanel, BorderLayout.SOUTH);

    return panel;
}


    // Panel to handle friend suggestions
    private JPanel createFriendSuggestionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> suggestionsList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(suggestionsList);

        JButton sendRequestButton = new JButton("Send Friend Request");

        try {
            // Get friend suggestions
            List<User> suggestions = friendService.suggestFriends(loggedInUserId);
            User loggedInUser = userRepo.findById(loggedInUserId)
                    .orElseThrow(() -> new IllegalArgumentException("Logged-in user not found"));

            List<String> sentRequests = loggedInUser.getSentFriendRequests(); // Get the list of already sent friend requests

            // Add suggestions excluding already sent friend requests
            for (User suggestion : suggestions) {
                if (!sentRequests.contains(suggestion.getUserId())) {
                    listModel.addElement(suggestion.getUsername() + " (" + suggestion.getEmail() + ")");
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading friend suggestions: " + ex.getMessage());
        }

        sendRequestButton.addActionListener(e -> {
            int selectedIndex = suggestionsList.getSelectedIndex();
            if (selectedIndex != -1) {
                String suggestedUserDetails = listModel.get(selectedIndex); // e.g., "username (email)"
                try {
                    String receiverId = extractUserIdFromDisplay(suggestedUserDetails); // Extract the userId
                    friendService.sendFriendRequest(loggedInUserId, receiverId); // Pass sender and receiver IDs

                    // Trigger a notification for the receiver
                    NotificationService notificationService = new NotificationService(
                    NotificationRepo.getInstance(), userRepo, new GroupRepo(), new PostRepo());
                    notificationService.notifyFriendRequest(loggedInUserId, receiverId);

                    listModel.remove(selectedIndex); // Remove from the suggestions list
                    JOptionPane.showMessageDialog(this, "Friend request sent successfully, and a notification has been sent to the receiver.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a user to send a friend request.");
            }
        });


        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(sendRequestButton, BorderLayout.SOUTH);

        return panel;
    }


    private String extractUserIdFromDisplay(String displayText) {
    // Assuming displayText is in the format "username (email)"
    String email = displayText.substring(displayText.indexOf('(') + 1, displayText.indexOf(')')).trim();

    // Use UserRepo to find the user by email and return their user ID
    return userRepo.findByEmail(email)
            .map(User::getUserId)
            .orElseThrow(() -> new IllegalArgumentException("User not found for email: " + email));
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabbedPane = new javax.swing.JTabbedPane();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabbedPane, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabbedPane, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
    try {
        UserRepo userRepo = new UserRepo(); // Initialize UserRepo
        FriendService friendService = new FriendService(userRepo);
        Profile profileManager = new Profile(userRepo, new PostRepo());

        java.awt.EventQueue.invokeLater(() -> {
            new FriendsWindow(friendService, profileManager, "loggedInUserId", userRepo).setVisible(true);
        });
    } catch (IOException ex) {
        System.err.println("Error initializing application: " + ex.getMessage());
        ex.printStackTrace();
    }
}
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane tabbedPane;
    // End of variables declaration//GEN-END:variables
}
