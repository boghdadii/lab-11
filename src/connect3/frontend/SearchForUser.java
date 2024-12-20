/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package frontend;

import backend.Validations.AuthenticationService;
import backend.Validations.AuthenticationServiceImp;
import backend.content.PostRepo;
import backend.friend.FriendService;
import backend.user.ControlUser;
import backend.user.Profile;
import backend.user.User;
import backend.user.UserRepo;
import javax.swing.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Optional;

/**
 *
 * @author Kimo store
 */
public class SearchForUser extends javax.swing.JFrame {
    private ControlUser controlUser;
    private UserRepo userRepo;
    private String SearchedUserID;
    private String loggedInUserID;
    private FriendService friendService;
    private NewsFeedWindow newsFeedWindow;
    /**
     * Creates new form SearchForUser
     */
    public SearchForUser(String UserID,String SearchedUserID,NewsFeedWindow newsFeedWindow) throws IOException {
        this.SearchedUserID=SearchedUserID;
        this.loggedInUserID=UserID;
        this.newsFeedWindow=newsFeedWindow;
        AuthenticationService authenticationService = new AuthenticationServiceImp(new HashMap<>());
        this.userRepo = new UserRepo();
        this.controlUser=new ControlUser(authenticationService,userRepo);
        friendService=new FriendService(new UserRepo());
        initComponents();
        setLocationRelativeTo(null);
        setTitle("User Actions");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        ViewProfileButton.addActionListener(e -> ViewProfile(controlUser.getUserByID(SearchedUserID)));
        AddFriendButton.addActionListener(e -> {
            try {
                AddFriend();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        RemoveFriendButton.addActionListener(e -> {
            try {
                RemoveFriend();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        BlockUserButton.addActionListener(e -> {
            try {
                BlockUser();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
    }

    private void ViewProfile(User searchedUser){
            try {
                UserRepo userRepo = new UserRepo();
                FriendService friendService = new FriendService(userRepo);
                Profile profileManager = new Profile(userRepo, new PostRepo());
                ViewProfileWindow profileWindow = new ViewProfileWindow(profileManager, friendService, searchedUser, userRepo,controlUser.getUserByID(loggedInUserID),newsFeedWindow);
                this.dispose();
                newsFeedWindow.setVisible(false);
                profileWindow.setVisible(true);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening profile: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }

    }

    public void AddFriend() throws IOException {
        if (controlUser.getUserByID(loggedInUserID).getBlockedUsers().contains(SearchedUserID)) {
            JOptionPane.showMessageDialog(this, "This User is already blocked!");
            dispose();
            return;
        }
        if(friendService.isFriend(loggedInUserID,SearchedUserID)){
        JOptionPane.showMessageDialog(this, "This User is already a friend!");
            this.dispose();
        return;
        } else if (controlUser.getUserByID(loggedInUserID).getSentFriendRequests().contains(SearchedUserID)) {
            JOptionPane.showMessageDialog(this, "There is a friend request already sent!");
            this.dispose();
            return;
        }
        friendService.sendFriendRequest(loggedInUserID,SearchedUserID);
        JOptionPane.showMessageDialog(this, "Friend Request Sent Successfully!");
        this.dispose();
    }

    public void RemoveFriend() throws IOException {
        if (controlUser.getUserByID(loggedInUserID).getBlockedUsers().contains(SearchedUserID)) {
            JOptionPane.showMessageDialog(this, "This User is already blocked!");
            dispose();
            return;
        }
        if(!friendService.isFriend(loggedInUserID,SearchedUserID)){
            JOptionPane.showMessageDialog(this, "This User is not a friend!");
            this.dispose();
            return;
        }
        friendService.removeFriend(loggedInUserID,SearchedUserID);
        JOptionPane.showMessageDialog(this, "Friend Removed Successfully!");
        this.dispose();
    }

    public void BlockUser() throws IOException {
        if (controlUser.getUserByID(loggedInUserID).getBlockedUsers().contains(SearchedUserID)) {
            JOptionPane.showMessageDialog(this, "This User is already blocked!");
            dispose();
            return;
        }

        // Block the user, remove from search list, and handle friend-related operations if applicable
        friendService.blockUser(loggedInUserID, SearchedUserID);
        newsFeedWindow.removeFromModel(SearchedUserID); // Directly remove from search results list
        if (friendService.isFriend(loggedInUserID, SearchedUserID)) {
            friendService.removeFriend(loggedInUserID, SearchedUserID);
            friendService.removeFriend(SearchedUserID, loggedInUserID); // Remove from blocked friend's list
        }
        controlUser.getUserByID(loggedInUserID).getSentFriendRequests().remove(SearchedUserID);
        JOptionPane.showMessageDialog(this, "User Blocked Successfully!");
        dispose(); // Close the blocking window
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        ViewProfileButton = new javax.swing.JButton();
        AddFriendButton = new javax.swing.JButton();
        RemoveFriendButton = new javax.swing.JButton();
        BlockUserButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        ViewProfileButton.setText("view profile");
        ViewProfileButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ViewProfileButtonActionPerformed(evt);
            }
        });

        AddFriendButton.setText("Add Friend");
        AddFriendButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddFriendButtonActionPerformed(evt);
            }
        });

        RemoveFriendButton.setText("Remove Friend");
        RemoveFriendButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RemoveFriendButtonActionPerformed(evt);
            }
        });

        BlockUserButton.setText("Block User");
        BlockUserButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BlockUserButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(BlockUserButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(RemoveFriendButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(AddFriendButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(ViewProfileButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(11, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ViewProfileButton)
                .addGap(18, 18, 18)
                .addComponent(AddFriendButton)
                .addGap(18, 18, 18)
                .addComponent(RemoveFriendButton)
                .addGap(18, 18, 18)
                .addComponent(BlockUserButton)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void ViewProfileButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ViewProfileButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ViewProfileButtonActionPerformed

    private void AddFriendButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddFriendButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AddFriendButtonActionPerformed

    private void RemoveFriendButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RemoveFriendButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_RemoveFriendButtonActionPerformed

    private void BlockUserButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BlockUserButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_BlockUserButtonActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(SearchForUser.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SearchForUser.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SearchForUser.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SearchForUser.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
//                new SearchForUser().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AddFriendButton;
    private javax.swing.JButton BlockUserButton;
    private javax.swing.JButton RemoveFriendButton;
    private javax.swing.JButton ViewProfileButton;
    // End of variables declaration//GEN-END:variables
}
