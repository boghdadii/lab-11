/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package frontend;

import backend.content.Post;
import backend.content.PostRepo;
import backend.group.Group;
import backend.group.GroupRepo;
import backend.group.GroupService;
import backend.notifications.NotificationRepo;
import backend.notifications.NotificationService;
import backend.user.User;
import backend.user.UserRepo;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AdminGroupWindow extends JFrame {

    private final Group group;
    private final GroupRepo groupRepo;
    private final GroupService groupService;
    private final NotificationService notificationService;
    private final UserRepo userRepo;
    private final String loggedInUserId;
    private Post selectedPost; // Tracks the currently selected post
    private String selectedMemberId; // Tracks the selected member ID
// Tracks the selected member ID
    
    public AdminGroupWindow(Group group, GroupRepo groupRepo, UserRepo userRepo, NotificationService notificationService, GroupService groupService, String loggedInUserId) {
            this.group = group;
            this.groupRepo = groupRepo;
            this.userRepo = userRepo;
            this.notificationService = notificationService;
            this.groupService = groupService; // Initialize groupService here
            this.loggedInUserId = loggedInUserId;

        initComponents(); // Auto-generated components
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initializeUIBasedOnRole();
        populateGroupDetails();
        loadGroupPosts();
        loadGroupMembers();

        populateJoinRequestsPanel();
        // Event listeners
        postButton.addActionListener(evt -> createPost());
        editButton.addActionListener(evt -> editPost());
        deleteButton.addActionListener(evt -> deletePost());
        leaveGroupButton.addActionListener(evt -> leaveGroup());
        promoteButton.addActionListener(evt -> promoteMember());
        demoteButton.addActionListener(evt -> demoteMember());
        removeButton.addActionListener(evt -> removeMember());
        deleteGroupButton.addActionListener(evt -> deleteGroup());
    }

    private String getMemberRole(String memberId) {
        if (group.getPrimaryAdminId().equals(memberId)) return "Primary Admin";
        if (group.getAdminIds().contains(memberId)) return "Normal Admin";
        return "Normal User";
    }


    private void leaveGroup() {
        if (group.getPrimaryAdminId().equals(loggedInUserId)) {
            JOptionPane.showMessageDialog(this, "Primary Admin cannot leave the group!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        group.removeMember(loggedInUserId);
        group.removeAdmin(loggedInUserId); // Remove from admin list if applicable
        groupRepo.saveGroups();

        JOptionPane.showMessageDialog(this, "You have left the group.", "Success", JOptionPane.INFORMATION_MESSAGE);
        this.dispose();
    }

    private void promoteMember() {
        if (selectedMemberId == null || group.getAdminIds().contains(selectedMemberId)) {
            JOptionPane.showMessageDialog(this, "Invalid selection. Cannot promote.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        group.addAdmin(selectedMemberId);
        groupRepo.saveGroups();
        loadGroupMembers();

        // Notify members about the promotion
        String message = fetchUsername(selectedMemberId) + " has been promoted to admin in " + group.getName();
        notificationService.notifyGroupActivity(group.getGroupId(), loggedInUserId, message, "Promotion", null);
    }

    private void demoteMember() {
        if (selectedMemberId == null || !group.getAdminIds().contains(selectedMemberId)) {
            JOptionPane.showMessageDialog(this, "Cannot demote. Either no user is selected, or the user is not an admin.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (group.getPrimaryAdminId().equals(selectedMemberId)) {
            JOptionPane.showMessageDialog(this, "Cannot demote the primary admin.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        group.removeAdmin(selectedMemberId);
        groupRepo.saveGroups();
        loadGroupMembers();

        // Notify members about the demotion
        String message = fetchUsername(selectedMemberId) + " has been demoted in " + group.getName();
        notificationService.notifyGroupActivity(group.getGroupId(), loggedInUserId, message, "Demotion", null);
    }

    private void removeMember() {
        if (selectedMemberId == null || group.getPrimaryAdminId().equals(selectedMemberId)) {
            JOptionPane.showMessageDialog(this, "Cannot remove this member.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        group.removeMember(selectedMemberId);
        group.removeAdmin(selectedMemberId);
        groupRepo.saveGroups();

        loadGroupMembers();
    }

    private void populateGroupDetails() {
        groupNameField.setText(group.getName());
        groupDescriptionField.setText(group.getDescription());

        if (group.getGroupPhotoPath() != null && !group.getGroupPhotoPath().isEmpty()) {
            ImageIcon icon = new ImageIcon(new ImageIcon(group.getGroupPhotoPath()).getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH));
            groupPhotoLabel.setIcon(icon);
        } else {
            groupPhotoLabel.setText("No Photo Available");
        }
    }
    
    private void populateJoinRequestsPanel() {
        requestsPanel.removeAll();
        requestsPanel.setLayout(new BoxLayout(requestsPanel, BoxLayout.Y_AXIS));

        List<String> joinRequests = group.getJoinRequests();
        for (String userId : joinRequests) {
            JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            userPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

            // Fetch user details
            Optional<User> userOptional = userRepo.findById(userId);
            String username = userOptional.map(User::getUsername).orElse("Unknown User");

            JLabel userLabel = new JLabel(username);
            JButton approveButton = new JButton("Approve");
            JButton declineButton = new JButton("Decline");

            // Approve button logic
            approveButton.addActionListener(e -> {
                boolean success = groupService.approveMembership(group.getGroupId(), userId, loggedInUserId);
                if (success) {
                    JOptionPane.showMessageDialog(this, username + " has been approved to join the group.");
                    populateJoinRequestsPanel(); // Refresh panel
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to approve request for " + username);
                }
            });

            // Decline button logic
            declineButton.addActionListener(e -> {
                boolean success = groupService.declineMembership(group.getGroupId(), userId, loggedInUserId);
                if (success) {
                    JOptionPane.showMessageDialog(this, username + "'s request has been declined.");
                    populateJoinRequestsPanel(); // Refresh panel
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to decline request for " + username);
                }
            });

            userPanel.add(userLabel);
            userPanel.add(approveButton);
            userPanel.add(declineButton);

            requestsPanel.add(userPanel);
        }

        requestsPanel.revalidate();
        requestsPanel.repaint();
    }


    private void initializeUIBasedOnRole() {
        boolean isPrimaryAdmin = group.getPrimaryAdminId().equals(loggedInUserId);
        boolean isAdmin = group.getAdminIds().contains(loggedInUserId);

        promoteButton.setEnabled(isPrimaryAdmin);
        demoteButton.setEnabled(isPrimaryAdmin);
        removeButton.setEnabled(isPrimaryAdmin || isAdmin);
        deleteGroupButton.setEnabled(isPrimaryAdmin);
        if (isPrimaryAdmin || isAdmin) {
            populateJoinRequestsPanel();
        }
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private void loadGroupPosts() {
        groupPosts.getViewport().removeAll(); // Clear previous posts
        JPanel postsPanel = new JPanel();
        postsPanel.setLayout(new BoxLayout(postsPanel, BoxLayout.Y_AXIS));

        List<Post> posts = group.getPosts();
        for (Post post : posts) {
            addPostToPanel(post, postsPanel);
        }

        groupPosts.setViewportView(postsPanel);
        groupPosts.revalidate();
        groupPosts.repaint();
    }
    
    private String fetchUsername(String userId) {
        return userRepo.findById(userId)
                .map(User::getUsername)
                .orElse("Unknown User");
    }

    private void loadGroupMembers() {
        membersPanel.removeAll();
        membersPanel.setLayout(new BoxLayout(membersPanel, BoxLayout.Y_AXIS));

        for (String memberId : group.getMemberIds()) {
            JPanel memberPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            String username = fetchUsername(memberId);
            String role = getMemberRole(memberId);

            JLabel memberLabel = new JLabel(username + " - " + role);
            memberPanel.add(memberLabel);

            memberPanel.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    selectedMemberId = memberId;
                    JOptionPane.showMessageDialog(null, "Selected Member: " + username, "Member Selected", JOptionPane.INFORMATION_MESSAGE);
                }
            });

            membersPanel.add(memberPanel);
        }

        membersPanel.revalidate();
        membersPanel.repaint();
    }


    private void addPostToPanel(Post post, JPanel postsPanel) {
        JPanel postPanel = new JPanel();
        postPanel.setLayout(new BoxLayout(postPanel, BoxLayout.Y_AXIS));
        postPanel.setBorder(BorderFactory.createTitledBorder("Post"));
        postPanel.setName(post.getPostId()); // Unique identifier for the post

        JLabel contentLabel = new JLabel("<html>" + post.getContent().replace("\n", "<br>") + "</html>");
        postPanel.add(contentLabel);

        if (post.getImagePath() != null && !post.getImagePath().isEmpty()) {
            ImageIcon icon = new ImageIcon(new ImageIcon(post.getImagePath()).getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH));
            JLabel photoLabel = new JLabel(icon);
            postPanel.add(photoLabel);
        }

        JLabel timestampLabel = new JLabel("Posted at: " + post.getTimestamp());
        postPanel.add(timestampLabel);

        // Add mouse listener to allow selection of the post
        postPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectedPost = post; // Set the selected post
                highlightSelectedPost(postPanel, postsPanel); // Highlight the selected post
                validatePostManagementPermissions(); // Enable/disable buttons based on role
            }
        });

        postsPanel.add(postPanel);
    }

    private void highlightSelectedPost(JPanel selectedPanel, JPanel postsPanel) {
        // Reset borders for all panels
        for (Component component : postsPanel.getComponents()) {
            if (component instanceof JPanel panel) {
                panel.setBorder(BorderFactory.createTitledBorder("Post"));
            }
        }
        // Highlight the selected post
        selectedPanel.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
    }

    private void validatePostManagementPermissions() {
        boolean isAdmin = group.getAdminIds().contains(loggedInUserId);
        boolean isPrimaryAdmin = group.getPrimaryAdminId().equals(loggedInUserId);

        editButton.setEnabled(selectedPost != null && (isAdmin || isPrimaryAdmin));
        deleteButton.setEnabled(selectedPost != null && (isAdmin || isPrimaryAdmin));
    }

    private void createPost() {
        String content = postTextField.getText().trim();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Post content cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String imagePath = null;
        int confirm = JOptionPane.showConfirmDialog(this, "Would you like to add an image?", "Add Image", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                imagePath = fileChooser.getSelectedFile().getAbsolutePath();
            }
        }

        Post post = Post.create(java.util.UUID.randomUUID().toString(), loggedInUserId, content, imagePath);
        group.addPost(post);
        groupRepo.saveGroups();

        // Notify members about the new post with the post ID as the entity ID
        String message = userRepo.findById(loggedInUserId).map(User::getUsername).orElse("Someone") +
                         " added a new post in " + group.getName();
        notificationService.notifyGroupActivity(group.getGroupId(), loggedInUserId, message, "NewPost", post.getPostId());

        loadGroupPosts(); // Refresh UI
        postTextField.setText(""); // Clear input
    }
    
    private void editPost() {
        if (selectedPost == null) {
            JOptionPane.showMessageDialog(this, "Please select a post to edit.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String newContent = JOptionPane.showInputDialog(this, "Edit Post Content", selectedPost.getContent());
        if (newContent != null && !newContent.trim().isEmpty()) {
            selectedPost.setContent(newContent.trim());
            groupRepo.saveGroups(); // Save changes to the repository
            loadGroupPosts(); // Refresh the UI
        }
    }

    private void deletePost() {
        if (selectedPost == null) {
            JOptionPane.showMessageDialog(this, "Please select a post to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this post?", "Delete Post", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            group.removePost(selectedPost.getPostId());
            groupRepo.saveGroups(); // Save changes to the repository
            loadGroupPosts(); // Refresh the UI
            selectedPost = null; // Clear the selection
            validatePostManagementPermissions(); // Disable buttons
        }
    }
    
    private void deleteGroup() {
        // Confirm deletion
        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this group? This action cannot be undone.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {
            // Delete the group
            groupRepo.deleteGroup(group.getGroupId());
            groupRepo.saveGroups();

            JOptionPane.showMessageDialog(this, "Group deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);

            // Close the current window
            this.dispose();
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

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        groupPosts = new javax.swing.JScrollPane();
        groupPhotoLabel = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        groupDescriptionField = new javax.swing.JTextArea();
        groupNameField = new javax.swing.JTextField();
        postTextField = new javax.swing.JTextField();
        promoteButton = new javax.swing.JButton();
        demoteButton = new javax.swing.JButton();
        removeButton = new javax.swing.JButton();
        postButton = new javax.swing.JButton();
        editButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();
        deleteGroupButton = new javax.swing.JButton();
        leaveGroupButton = new javax.swing.JButton();
        membersPanel = new javax.swing.JPanel();
        requestsPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Group Description");

        jLabel2.setText("Group Name");

        groupDescriptionField.setColumns(20);
        groupDescriptionField.setRows(5);
        jScrollPane1.setViewportView(groupDescriptionField);

        postTextField.setText("What's on your mind..?");
        postTextField.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                postTextFieldMouseClicked(evt);
            }
        });
        postTextField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                postTextFieldActionPerformed(evt);
            }
        });

        promoteButton.setText("Promote");

        demoteButton.setText("Demote");

        removeButton.setText("Remove");

        postButton.setText("Post");

        editButton.setText("Edit");

        deleteButton.setText("Delete");

        deleteGroupButton.setText("Delete Group");

        leaveGroupButton.setText("Leave Group");

        javax.swing.GroupLayout membersPanelLayout = new javax.swing.GroupLayout(membersPanel);
        membersPanel.setLayout(membersPanelLayout);
        membersPanelLayout.setHorizontalGroup(
            membersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        membersPanelLayout.setVerticalGroup(
            membersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 184, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout requestsPanelLayout = new javax.swing.GroupLayout(requestsPanel);
        requestsPanel.setLayout(requestsPanelLayout);
        requestsPanelLayout.setHorizontalGroup(
            requestsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 254, Short.MAX_VALUE)
        );
        requestsPanelLayout.setVerticalGroup(
            requestsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 184, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(groupPhotoLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 283, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(groupNameField, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 283, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(requestsPanel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(membersPanel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 155, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(groupPosts, javax.swing.GroupLayout.PREFERRED_SIZE, 468, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(39, 39, 39))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(deleteGroupButton, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(leaveGroupButton, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(removeButton, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(307, 307, 307)
                                    .addComponent(deleteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addComponent(demoteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(editButton, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addComponent(promoteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(postButton, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(postTextField, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 505, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(16, 16, 16))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(groupPosts, javax.swing.GroupLayout.PREFERRED_SIZE, 354, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(postTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(37, 37, 37)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(promoteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(postButton, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(editButton, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(demoteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(deleteButton, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(removeButton, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(129, 129, 129)
                .addComponent(leaveGroupButton, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(deleteGroupButton, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(groupPhotoLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 217, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(groupNameField, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(membersPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(requestsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void postTextFieldMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_postTextFieldMouseClicked
        if(postTextField.getText().equals("What's on your mind..?")){
            postTextField.setText("");
        }
    }//GEN-LAST:event_postTextFieldMouseClicked

    private void postTextFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_postTextFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_postTextFieldActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Initialize repositories
                GroupRepo groupRepo = new GroupRepo();
                GroupService groupService = new GroupService(groupRepo);
                UserRepo userRepo = new UserRepo();
                PostRepo postRepo = new PostRepo(); // Initialize PostRepo safely
                NotificationRepo notificationRepo = NotificationRepo.getInstance();

                // Initialize NotificationService with all required dependencies
                NotificationService notificationService = new NotificationService(notificationRepo, userRepo, groupRepo, postRepo);

                // Load or create a group
                Group group = groupRepo.findById("some-group-id")
                    .orElse(new Group("some-group-id", "Default Group", "Group description", null, "admin"));

                // Simulate a logged-in user
                String loggedInUserId = "user123";

                // Open the AdminGroupWindow
                AdminGroupWindow window = new AdminGroupWindow(group, groupRepo, userRepo, notificationService, groupService, loggedInUserId);

            } catch (Exception ex) {
                ex.printStackTrace(); // Print error details for debugging
                JOptionPane.showMessageDialog(null, "An error occurred while initializing the application.", 
                    "Initialization Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }




    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton deleteButton;
    private javax.swing.JButton deleteGroupButton;
    private javax.swing.JButton demoteButton;
    private javax.swing.JButton editButton;
    private javax.swing.JTextArea groupDescriptionField;
    private javax.swing.JTextField groupNameField;
    private javax.swing.JLabel groupPhotoLabel;
    private javax.swing.JScrollPane groupPosts;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton leaveGroupButton;
    private javax.swing.JPanel membersPanel;
    private javax.swing.JButton postButton;
    private javax.swing.JTextField postTextField;
    private javax.swing.JButton promoteButton;
    private javax.swing.JButton removeButton;
    private javax.swing.JPanel requestsPanel;
    // End of variables declaration//GEN-END:variables
}
