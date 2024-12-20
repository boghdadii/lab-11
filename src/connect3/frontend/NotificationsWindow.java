/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package frontend;

import backend.content.Post;
import backend.content.PostRepo;
import backend.notifications.Notification;
import backend.notifications.NotificationService;
import backend.friend.FriendService;
import backend.group.Group;
import backend.group.GroupRepo;
import backend.notifications.NotificationRepo;
import backend.user.UserRepo;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class NotificationsWindow extends JFrame {
    private final NotificationService notificationService;
    private final FriendService friendService;
    private final PostRepo postRepo; // Added PostRepo
    private final String loggedInUserId;
    private final GroupRepo groupRepo; // Added GroupRepo

    public NotificationsWindow(NotificationService notificationService, FriendService friendService, PostRepo postRepo, GroupRepo groupRepo, String loggedInUserId) {
        this.notificationService = notificationService;
        this.friendService = friendService;
        this.postRepo = postRepo;
        this.groupRepo = groupRepo; // Initialize GroupRepo
        this.loggedInUserId = loggedInUserId;

        setTitle("Notifications");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        populateNotificationPanel();

        // Add Refresh Button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> {
            getContentPane().removeAll(); // Clear existing content
            populateNotificationPanel(); // Repopulate notifications
            revalidate();
            repaint();
        });
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void populateNotificationPanel() {
        try {
            List<Notification> notifications = notificationService.fetchNotifications(loggedInUserId);
            System.out.println("Notifications fetched: " + notifications);

            JPanel notificationPanel = new JPanel();
            notificationPanel.setLayout(new BoxLayout(notificationPanel, BoxLayout.Y_AXIS));

            if (notifications.isEmpty()) {
                notificationPanel.add(new JLabel("No notifications to display."));
            } else {
                for (Notification notification : notifications) {
                    JPanel singleNotificationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    singleNotificationPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

                    JLabel messageLabel = new JLabel(notification.getMessage());
                    singleNotificationPanel.add(messageLabel);

                    JButton actionButton;
                    if ("FriendRequest".equals(notification.getType())) {
                        actionButton = new JButton("Respond");
                        actionButton.addActionListener(e -> handleFriendRequest(notification));
                    } else {
                        actionButton = new JButton("View");
                        actionButton.addActionListener(e -> handleGroupOrPostNotification(notification));
                    }

                    singleNotificationPanel.add(actionButton);
                    notificationPanel.add(singleNotificationPanel);
                }
            }

            JScrollPane scrollPane = new JScrollPane(notificationPanel);
            add(scrollPane, BorderLayout.CENTER);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error fetching notifications: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleFriendRequest(Notification notification) {
        String[] options = {"Accept", "Decline"};
        int response = JOptionPane.showOptionDialog(
            this,
            "Friend request from: " + notification.getMessage(),
            "Friend Request",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]
        );

        try {
            if (response == 0) { // Accept
                // Accept the friend request
                friendService.acceptFriendRequest(loggedInUserId, notification.getSenderId());
                JOptionPane.showMessageDialog(this, "Friend request accepted.");

                // Remove the notification from the repository
                NotificationRepo.getInstance().removeNotificationBySender(loggedInUserId, notification.getSenderId(), "FriendRequest");
            } else if (response == 1) { // Decline
                // Decline the friend request
                friendService.declineFriendRequest(loggedInUserId, notification.getSenderId());
                JOptionPane.showMessageDialog(this, "Friend request declined.");

                // Remove the notification from the repository
                NotificationRepo.getInstance().removeNotificationBySender(loggedInUserId, notification.getSenderId(), "FriendRequest");
            }

            // Refresh the notifications panel
            getContentPane().removeAll();
            populateNotificationPanel();
            revalidate();
            repaint();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error handling friend request: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleGroupOrPostNotification(Notification notification) {
        try {
            System.out.println("Notification Type: " + notification.getType());
            System.out.println("Notification Group ID: " + notification.getGroupId());
            System.out.println("Notification Entity ID: " + notification.getEntityId());

            if ("Post".equals(notification.getType()) || "NewPost".equals(notification.getType())) {
                String groupId = notification.getGroupId();
                String postId = notification.getEntityId();

                // Fetch the group using GroupRepo
                Group group = groupRepo.findById(groupId).orElse(null);
                if (group == null) {
                    JOptionPane.showMessageDialog(this, "The group for this post could not be found.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Find the post within the group's posts
                Post post = group.getPosts().stream()
                    .filter(p -> p.getPostId().trim().equals(postId.trim()))
                    .findFirst()
                    .orElse(null);

                if (post != null) {
                    // Display the post details in a dialog
                    JPanel postDetailsPanel = new JPanel();
                    postDetailsPanel.setLayout(new BoxLayout(postDetailsPanel, BoxLayout.Y_AXIS));

                    JLabel contentLabel = new JLabel("<html>Content: " + post.getContent().replace("\n", "<br>") + "</html>");
                    postDetailsPanel.add(contentLabel);

                    JLabel timestampLabel = new JLabel("Posted at: " + post.getTimestamp());
                    postDetailsPanel.add(timestampLabel);

                    // Display the image if available
                    if (post.getImagePath() != null && !post.getImagePath().isEmpty()) {
                        ImageIcon postImage = new ImageIcon(new ImageIcon(post.getImagePath())
                                .getImage()
                                .getScaledInstance(200, 200, Image.SCALE_SMOOTH));
                        JLabel imageLabel = new JLabel(postImage);
                        postDetailsPanel.add(imageLabel);
                    }

                    JScrollPane scrollPane = new JScrollPane(postDetailsPanel);
                    JOptionPane.showMessageDialog(this, scrollPane, "Post Details", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "The post could not be found in the group.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Notification type not supported for viewing: " + notification.getType(), "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error fetching post details: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }




    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 563, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 441, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try {
            // Initialize repositories
            NotificationRepo notificationRepo = NotificationRepo.getInstance();
            UserRepo userRepo = new UserRepo();
            GroupRepo groupRepo = new GroupRepo(); // Initialize GroupRepo
            PostRepo postRepo = new PostRepo();

            // Initialize services
            NotificationService notificationService = new NotificationService(notificationRepo, userRepo, groupRepo, postRepo);
            FriendService friendService = new FriendService(userRepo);

            // Simulated logged-in user ID
            String loggedInUserId = "b6309c5b-49a0-4dd9-89ed-b2b79c904783";

            // Launch the Notifications Window
            SwingUtilities.invokeLater(() -> {
                NotificationsWindow window = new NotificationsWindow(notificationService, friendService, postRepo, groupRepo, loggedInUserId);
                window.setVisible(true);
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
