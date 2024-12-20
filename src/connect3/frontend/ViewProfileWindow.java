/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package frontend;


import backend.Validations.AuthenticationServiceImp;
import backend.content.PostRepo;
import backend.friend.FriendService;


import backend.group.GroupRepo;
import backend.group.GroupService;
import backend.user.ControlUser;
import backend.user.Profile;
import backend.user.User;
import backend.user.UserRepo;
import backend.content.Post;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.List;
import java.util.Optional;
import javax.swing.*;

/**
 *
 * @author Hello
 */
public class ViewProfileWindow extends javax.swing.JFrame {

    private final FriendService friendService;
    private final Profile profileManager;
    private User loggedInUser;
    private User searchedUser;
    private final UserRepo userRepo;
    private NewsFeedWindow newsFeedWindow;

    /**
     * Creates new form NewJFrame
     */
    public ViewProfileWindow(Profile profileManager, FriendService friendService, User searchedUser, UserRepo userRepo,User loggedInUser,NewsFeedWindow newsFeedWindow) {
        this.profileManager = profileManager;
        this.friendService = friendService;
        this.userRepo = userRepo;
        this.loggedInUser=loggedInUser;
        this.searchedUser=searchedUser;
        this.newsFeedWindow=newsFeedWindow;
        initComponents();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        try {
            this.searchedUser= profileManager.getUserProfile(searchedUser.getUserId()); // Correctly use the loggedInUserId parameter
            // Load and display profile and cover photos
            loadProfilePhoto();
            loadCoverPhoto();
            loadBio();
            loadUsername();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading user profile: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        newsFeedButton.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> {
                this.dispose();
                newsFeedWindow.setVisible(true);
                newsFeedWindow.resetSearchBar();
//                try {
//                    ControlUser controlUser=new ControlUser(new AuthenticationServiceImp(new HashMap<>()),userRepo);
//                    GroupService groupService=new GroupService(new GroupRepo());
//                    new NewsFeedWindow(controlUser,groupService,loggedInUser.getUserId()).setVisible(true);
//                    this.dispose();
//                } catch (IOException ex) {
//                    throw new RuntimeException(ex);
//                }
            });
        });
        
        postsBtn.addActionListener(e -> showUserPosts());
    }
    
    

    // Load and display the profile photo
    private void loadProfilePhoto() {
        String profilePhotoPath = searchedUser.getProfilePhotoPath();
        if (profilePhotoPath != null && !profilePhotoPath.isEmpty()) {
            File profilePhotoFile = new File(profilePhotoPath);
            if (profilePhotoFile.exists()) {
                ImageIcon profileIcon = new ImageIcon(profilePhotoPath);
                Image profileImage = profileIcon.getImage();
                Image scaledProfileImage = profileImage.getScaledInstance(profilePhotoLabel.getWidth(), profilePhotoLabel.getHeight(), Image.SCALE_SMOOTH);
                profilePhotoLabel.setIcon(new ImageIcon(scaledProfileImage));
            } else {
                System.err.println("Profile photo file not found: " + profilePhotoPath);
            }
        }
    }

    // Load and display the cover photo
    private void loadCoverPhoto() {
        String coverPhotoPath = searchedUser.getCoverPhotoPath();
        if (coverPhotoPath != null && !coverPhotoPath.isEmpty()) {
            File coverPhotoFile = new File(coverPhotoPath);
            if (coverPhotoFile.exists()) {
                ImageIcon coverIcon = new ImageIcon(coverPhotoPath);
                Image coverImage = coverIcon.getImage();
                Image scaledCoverImage = coverImage.getScaledInstance(coverPhotoLabel.getWidth(), coverPhotoLabel.getHeight(), Image.SCALE_SMOOTH);
                coverPhotoLabel.setIcon(new ImageIcon(scaledCoverImage));
            } else {
                System.err.println("Cover photo file not found: " + coverPhotoPath);
            }
        }
    }
    
    private void loadBio() {
        String bio = searchedUser.getBio();
        if (bio != null && !bio.isEmpty()) {
            bioField.setText(bio);
        } else {
            bioField.setText("No bio available.");
        }
        bioField.setEditable(false);
    }

    public void loadUsername() {
        userLabel.setText(searchedUser.getUsername()); // Update username label
    }


    private void showUserPosts() {
        JFrame postsFrame = new JFrame("User Posts");
        postsFrame.setSize(600, 400);
        postsFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        postsFrame.setLocationRelativeTo(this);

        // Main panel to hold all posts
        JPanel postsPanel = new JPanel();
        postsPanel.setLayout(new BoxLayout(postsPanel, BoxLayout.Y_AXIS)); // Stack posts vertically

        List<Post> posts = profileManager.getUserPosts(searchedUser.getUserId());

        if (posts.isEmpty()) {
            postsPanel.add(new JLabel("No posts to display.")); // Message for empty posts
        } else {
            for (Post post : posts) {
                // Create a panel for each post
                JPanel postPanel = new JPanel(new BorderLayout());

                JLabel contentLabel = new JLabel("<html>" + post.getContent() + "</html>");
                contentLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                // Format and display timestamp
                String formattedTimestamp;
                if (post.getTimestamp() instanceof LocalDateTime) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
                    formattedTimestamp = ((LocalDateTime) post.getTimestamp()).format(formatter);
                } else {
                    formattedTimestamp = post.getTimestamp().toString(); // Fallback if not LocalDateTime
                }

                JLabel timestampLabel = new JLabel("Posted on: " + formattedTimestamp);
                timestampLabel.setFont(new Font("Arial", Font.ITALIC, 12));

                if (post.getImagePath() != null) {
                    ImageIcon imageIcon = new ImageIcon(post.getImagePath());
                    Image image = imageIcon.getImage();
                    int width = 500; // Max width for the image
                    int height = (image.getHeight(null) * width) / image.getWidth(null);

                    Image scaledImage = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));

                    postPanel.add(imageLabel, BorderLayout.CENTER); // Add scaled image
                }
                postPanel.add(contentLabel, BorderLayout.NORTH);
                postPanel.add(timestampLabel, BorderLayout.SOUTH);
                postPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                postsPanel.add(postPanel);
            }
        }
        JScrollPane scrollPane = new JScrollPane(postsPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        postsFrame.add(scrollPane);
        postsFrame.setVisible(true);
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        coverPhotoPanel = new javax.swing.JPanel();
        coverPhotoLabel = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        bioLabel = new javax.swing.JLabel();
        userLabel = new javax.swing.JLabel();
        bioField = new javax.swing.JTextField();
        postsBtn = new javax.swing.JButton();
        newsFeedButton = new javax.swing.JButton();
        profilePhotoPanel = new javax.swing.JPanel();
        profilePhotoLabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout coverPhotoPanelLayout = new javax.swing.GroupLayout(coverPhotoPanel);
        coverPhotoPanel.setLayout(coverPhotoPanelLayout);
        coverPhotoPanelLayout.setHorizontalGroup(
            coverPhotoPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(coverPhotoPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(coverPhotoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 1368, Short.MAX_VALUE))
        );
        coverPhotoPanelLayout.setVerticalGroup(
            coverPhotoPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(coverPhotoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
        );

        jLabel1.setText("Username");

        bioLabel.setText("Bio");

        postsBtn.setText("Posts");

        newsFeedButton.setText("News Feed");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(72, 72, 72)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(bioLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(userLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(bioField, javax.swing.GroupLayout.PREFERRED_SIZE, 397, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 417, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(newsFeedButton, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE)
                    .addComponent(postsBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(42, 42, 42)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(userLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(53, 53, 53)
                        .addComponent(postsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(bioLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(bioField, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 293, Short.MAX_VALUE)
                .addComponent(newsFeedButton, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout profilePhotoPanelLayout = new javax.swing.GroupLayout(profilePhotoPanel);
        profilePhotoPanel.setLayout(profilePhotoPanelLayout);
        profilePhotoPanelLayout.setHorizontalGroup(
            profilePhotoPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(profilePhotoLabel, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 169, Short.MAX_VALUE)
        );
        profilePhotoPanelLayout.setVerticalGroup(
            profilePhotoPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(profilePhotoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 137, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(coverPhotoPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(profilePhotoPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(coverPhotoPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 7, Short.MAX_VALUE)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(profilePhotoPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(26, 370, Short.MAX_VALUE))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
    try {
        // Initialize repositories and services
        UserRepo userRepo = new UserRepo();
        PostRepo postRepo = new PostRepo();
        FriendService friendService = new FriendService(userRepo);

        // Create the profile manager
        Profile profileManager = new Profile(userRepo, postRepo);

        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
//            new ViewProfileWindow(profileManager, friendService,, userRepo).setVisible(true);
        });
    } catch (IOException ex) {
        System.err.println("Error initializing application: " + ex.getMessage());
        ex.printStackTrace();
    }
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField bioField;
    private javax.swing.JLabel bioLabel;
    private javax.swing.JLabel coverPhotoLabel;
    private javax.swing.JPanel coverPhotoPanel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JButton newsFeedButton;
    private javax.swing.JButton postsBtn;
    private javax.swing.JLabel profilePhotoLabel;
    private javax.swing.JPanel profilePhotoPanel;
    private javax.swing.JLabel userLabel;
    // End of variables declaration//GEN-END:variables
}
