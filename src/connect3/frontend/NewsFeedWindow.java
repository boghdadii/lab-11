/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package frontend;

import backend.Validations.AuthenticationService;
import backend.Validations.AuthenticationServiceImp;
import backend.group.Group;
import backend.group.GroupRepo;
import backend.group.GroupService;
import backend.newsfeed.NewsFeed;
import backend.content.Post;
import backend.content.Story;
import backend.friend.FriendService;
import backend.content.PostRepo;
import backend.notifications.Notification;
import backend.notifications.NotificationRepo;
import backend.notifications.NotificationService;
import backend.search.SearchService;
import backend.user.ControlUser;
import backend.user.Profile;
import backend.user.User;
import backend.user.UserRepo;
import frontend.ProfileWindow;
import frontend.SearchForGroups;
import frontend.SearchForUser;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class NewsFeedWindow extends javax.swing.JFrame {
    private DefaultListModel<String> model;
    private final ControlUser controller;
    private final GroupService groupService;
    private final SearchService searchService;
    private final String loggedInUserId;
    private final NewsFeed newsFeed;
    private List<Object>results;

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public NewsFeedWindow(ControlUser controller, GroupService groupService, String loggedInUserId) {
        if (loggedInUserId == null || loggedInUserId.isEmpty()) {
            throw new IllegalStateException("No user is logged in.");
        }
        this.model = new DefaultListModel<>();
        this.controller = controller;
        this.groupService = groupService;
        this.loggedInUserId = loggedInUserId; // Correctly assign the string ID
        this.newsFeed = new NewsFeed();
        this.searchService = new SearchService(controller, groupService);
        
        initComponents();
        setTitle("NewsFeed");
        setLocationRelativeTo(null);
        menu.add(SearchList);
        list.setModel(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selectedItem = list.getSelectedValue();
                if (selectedItem != null) {
                    SearchField.setText(selectedItem);
                }
            }
        });

        // Populate sections
        refreshPosts();
        refreshStories();
        populateFriendsSection();
        populateFriendSuggestionsSection();
        populateGroupsPanel();
        populateGroupSuggestionsPanel();
        populateNotificationsPanel();


        // Event handlers
        profileButton.addActionListener(e -> openProfileWindow());
        PostButton.addActionListener(e -> handlePost());
        StoryButton.addActionListener(e -> handleStory());
        RefreshButton.addActionListener(e -> {
            refreshPosts();
            refreshStories();
            populateFriendsSection();
            populateFriendSuggestionsSection();
        });
        ActionsButton.addActionListener(e -> {
            try {
                Actions();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        pack();
    }
    
    public void removeFromModel(String removed){
        model.removeElement(removed);
    }

    private void Actions() throws IOException {
        String searchKey = SearchField.getText().trim(); // Trim whitespace
        if (searchKey.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid search term.");
            return;
        }

        // Pass loggedInUserId directly to SearchService
        List<Object> results = searchService.searchUsersAndGroupsByName(searchKey, loggedInUserId);

        for (Object object : results) {
            if (object instanceof User) {
                User user = (User) object;

                // Check if the user is not blocked
                if (!controller.getUserByID(loggedInUserId).getBlockedUsers().contains(user.getUserId())) {
                    SearchForUser searchForUser = new SearchForUser(loggedInUserId, user.getUserId(), this);
                    searchForUser.setVisible(true);
                    return;
                }
            } else if (object instanceof Group) {
                Group group = (Group) object;
                SearchForGroups searchForGroups = new SearchForGroups(group.getGroupId(), this);
                searchForGroups.setVisible(true);
                return;
            }
        }

        // Display message if no matching results are found
        JOptionPane.showMessageDialog(this, "No users or groups found matching your search.");
    }

    private void refreshPosts() {
        List<Post> postList = newsFeed.fetchPosts();
        JPanel postPanelContainer = new JPanel();
        postPanelContainer.setLayout(new BoxLayout(postPanelContainer, BoxLayout.Y_AXIS));

        try {
            UserRepo userRepo = new UserRepo();
            User loggedInUser = userRepo.findById(loggedInUserId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            List<String> blockedUsers = loggedInUser.getBlockedUsers();

            // Filter posts from blocked users
            postList = postList.stream()
                    .filter(post -> !blockedUsers.contains(post.getAuthorID()))
                    .toList();

            for (Post post : postList) {
                JPanel postPanel = createPostPanel(post);
                postPanelContainer.add(postPanel);
            }

            Feed.setViewportView(postPanelContainer);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load posts: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createPostPanel(Post post) {
        JPanel postPanel = new JPanel();
        postPanel.setLayout(new BoxLayout(postPanel, BoxLayout.Y_AXIS));
        postPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));

        String username = fetchUsername(post.getAuthorID());
        String formattedTimestamp = post.getTimestamp().format(TIMESTAMP_FORMATTER);

        JLabel postContent = new JLabel("<html><b>" + username + "</b> - " + formattedTimestamp + "<br>" + post.getContent() + "</html>");
        postPanel.add(postContent);

        if (post.getImagePath() != null && !post.getImagePath().isEmpty()) {
            JLabel imageLabel = createImageLabel(post.getImagePath());
            postPanel.add(imageLabel);
        }

        return postPanel;
    }

    private void refreshStories() {
        try {
            List<Story> activeStories = newsFeed.fetchActiveStories();
            JPanel storyPanelContainer = new JPanel();
            storyPanelContainer.setLayout(new BoxLayout(storyPanelContainer, BoxLayout.Y_AXIS));

            UserRepo userRepo = new UserRepo();
            User loggedInUser = userRepo.findById(loggedInUserId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            List<String> blockedUsers = loggedInUser.getBlockedUsers();

            activeStories = activeStories.stream()
                    .filter(story -> !blockedUsers.contains(story.getAuthorID()))
                    .toList();

            for (Story story : activeStories) {
                JPanel storyPanel = createStoryPanel(story);
                storyPanelContainer.add(storyPanel);
            }

            Stories.setViewportView(storyPanelContainer);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load stories: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createStoryPanel(Story story) {
        JPanel storyPanel = new JPanel();
        storyPanel.setLayout(new BoxLayout(storyPanel, BoxLayout.Y_AXIS));
        storyPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));

        String username = fetchUsername(story.getAuthorID());
        String formattedTimestamp = story.getTimestamp().format(TIMESTAMP_FORMATTER);

        JLabel storyContent = new JLabel("<html><b>" + username + "</b> - " + formattedTimestamp + "<br>" + story.getContent() + "</html>");
        storyPanel.add(storyContent);

        if (story.getImagePath() != null && !story.getImagePath().isEmpty()) {
            JLabel imageLabel = createImageLabel(story.getImagePath());
            storyPanel.add(imageLabel);
        }

        return storyPanel;
    }

    private void populateFriendsSection() {
        try {
            FriendService friendService = new FriendService(new UserRepo());
            List<User> friends = friendService.getFriends(loggedInUserId);

            JPanel friendsPanel = new JPanel();
            friendsPanel.setLayout(new BoxLayout(friendsPanel, BoxLayout.Y_AXIS));

            for (User friend : friends) {
                JLabel friendLabel = new JLabel(friend.getUsername() + " (" + (friend.getStatus().equalsIgnoreCase("online") ? "online" : "offline") + ")");
                friendsPanel.add(friendLabel);
            }

            Friends.setViewportView(friendsPanel);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load friends: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateFriendSuggestionsSection() {
        try {
            FriendService friendService = new FriendService(new UserRepo());
            List<User> suggestions = friendService.suggestFriends(loggedInUserId);

            JPanel suggestionsPanel = new JPanel();
            suggestionsPanel.setLayout(new BoxLayout(suggestionsPanel, BoxLayout.Y_AXIS));

            for (User suggestion : suggestions) {
                JLabel suggestionLabel = new JLabel(suggestion.getUsername());
                suggestionsPanel.add(suggestionLabel);
            }

            FriendSuggestions.setViewportView(suggestionsPanel);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load friend suggestions: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void populateGroupsPanel() {
        Groups.removeAll();
        Groups.setLayout(new BoxLayout(Groups, BoxLayout.Y_AXIS));

        List<Group> userGroups = groupService.getGroupsByUser(loggedInUserId);
        for (Group group : userGroups) {
            JButton groupButton = new JButton(group.getName());
            groupButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Selected Group: " + group.getName()));
            Groups.add(groupButton);
        }
        Groups.revalidate();
        Groups.repaint();
    }
    
    private void populateGroupSuggestionsPanel() {
        GroupSuggestions.removeAll();
        GroupSuggestions.setLayout(new BoxLayout(GroupSuggestions, BoxLayout.Y_AXIS));

        List<Group> suggestedGroups = groupService.suggestGroups(loggedInUserId);
        for (Group group : suggestedGroups) {
            JPanel suggestionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JLabel groupNameLabel = new JLabel(group.getName());
            JButton joinButton = new JButton("Join");

            joinButton.addActionListener(e -> {
                groupService.sendJoinRequest(group.getGroupId(), loggedInUserId);
                JOptionPane.showMessageDialog(this, "Join request sent to: " + group.getName());
                populateGroupSuggestionsPanel(); // Refresh panel
            });

            suggestionPanel.add(groupNameLabel);
            suggestionPanel.add(joinButton);
            GroupSuggestions.add(suggestionPanel);
        }
        GroupSuggestions.revalidate();
        GroupSuggestions.repaint();
    }
    
    private void populateNotificationsPanel() {
        notificationsPanel.removeAll();
        notificationsPanel.setLayout(new BoxLayout(notificationsPanel, BoxLayout.Y_AXIS));

        try {
            // Initialize required services
            NotificationRepo notificationRepo = NotificationRepo.getInstance();
            NotificationService notificationService = new NotificationService(notificationRepo, new UserRepo(), new GroupRepo(), new PostRepo());
            FriendService friendService = new FriendService(new UserRepo());

            // Fetch notifications for the logged-in user
            List<Notification> notifications = notificationService.fetchNotifications(loggedInUserId);

            if (notifications.isEmpty()) {
                notificationsPanel.add(new JLabel("No notifications to display."));
            } else {
                for (Notification notification : notifications) {
                    JPanel notificationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    notificationPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

                    JLabel messageLabel = new JLabel(notification.getMessage());
                    notificationPanel.add(messageLabel);

                    if ("FriendRequest".equals(notification.getType())) {
                        // Accept Button
                        JButton acceptButton = new JButton("Accept");
                        acceptButton.addActionListener(e -> {
                            try {
                                friendService.acceptFriendRequest(loggedInUserId, notification.getSenderId());
                            } catch (IOException ex) {
                                Logger.getLogger(NewsFeedWindow.class.getName()).log(Level.SEVERE, null, ex);
                            }
                            notificationService.removeNotification(notification.getId());
                            JOptionPane.showMessageDialog(this, "Friend request accepted.");
                            refreshNotificationsPanel();
                        });

                        // Decline Button
                        JButton declineButton = new JButton("Decline");
                        declineButton.addActionListener(e -> {
                            try {
                                friendService.declineFriendRequest(loggedInUserId, notification.getSenderId());
                            } catch (IOException ex) {
                                Logger.getLogger(NewsFeedWindow.class.getName()).log(Level.SEVERE, null, ex);
                            }
                            notificationService.removeNotification(notification.getId());
                            JOptionPane.showMessageDialog(this, "Friend request declined.");
                            refreshNotificationsPanel();
                        });

                        notificationPanel.add(acceptButton);
                        notificationPanel.add(declineButton);
                    } else if ("NewPost".equals(notification.getType())) {
                        // View Button
                        JButton viewButton = new JButton("View");
                        viewButton.addActionListener(e -> handleViewPost(notification));
                        notificationPanel.add(viewButton);
                    }

                    notificationsPanel.add(notificationPanel);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading notifications: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }

        notificationsPanel.revalidate();
        notificationsPanel.repaint();
    }
    
    public String getLoggedInUserId() {
        return loggedInUserId;
    }


    // Helper method to refresh the notifications panel
    private void refreshNotificationsPanel() {
        notificationsPanel.removeAll();
        populateNotificationsPanel();
        notificationsPanel.revalidate();
        notificationsPanel.repaint();
    }

    private void handleViewPost(Notification notification) {
        GroupRepo groupRepo = new GroupRepo();
        Group group = groupRepo.findById(notification.getGroupId()).orElse(null);

        if (group != null) {
            Post post = group.getPosts().stream()
                    .filter(p -> p.getPostId().equals(notification.getEntityId()))
                    .findFirst()
                    .orElse(null);

            if (post != null) {
                JPanel postDetailsPanel = new JPanel();
                postDetailsPanel.setLayout(new BoxLayout(postDetailsPanel, BoxLayout.Y_AXIS));

                JLabel contentLabel = new JLabel("<html>Content: " + post.getContent() + "</html>");
                postDetailsPanel.add(contentLabel);

                JLabel timestampLabel = new JLabel("Posted at: " + post.getTimestamp());
                postDetailsPanel.add(timestampLabel);

                if (post.getImagePath() != null && !post.getImagePath().isEmpty()) {
                    ImageIcon postImage = new ImageIcon(new ImageIcon(post.getImagePath())
                            .getImage()
                            .getScaledInstance(200, 200, Image.SCALE_SMOOTH));
                    JLabel imageLabel = new JLabel(postImage);
                    postDetailsPanel.add(imageLabel);
                }

                JOptionPane.showMessageDialog(this, postDetailsPanel, "Post Details", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Post not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JLabel createImageLabel(String imagePath) {
        ImageIcon icon = new ImageIcon(imagePath);
        Image image = icon.getImage().getScaledInstance(300, 300, Image.SCALE_SMOOTH); // Set fixed size
        icon = new ImageIcon(image);

        return new JLabel(icon);
    }

    private String fetchUsername(String authorID) {
        try {
            UserRepo userRepo = new UserRepo();
            return userRepo.findById(authorID)
                           .map(User::getUsername)
                           .orElse("Unknown User");
        } catch (Exception e) {
            e.printStackTrace();
            return "Unknown User";
        }
    }

    private void handlePost() {
        String content = PostTextField.getText().trim();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter some text to post.");
            return;
        }

        String imagePath = selectImage();
        Post newPost = Post.create("post-" + System.currentTimeMillis(), loggedInUserId, content, imagePath);

        if (newsFeed.savePost(newPost)) {
            JOptionPane.showMessageDialog(this, "Post created successfully!");
            refreshPosts();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to create post. Please try again.");
        }

        PostTextField.setText("What's on your mind..?");
    }

    private void handleStory() {
        String content = PostTextField.getText().trim();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter some text to add as a story.");
            return;
        }

        String imagePath = selectImage();
        Story newStory = Story.create("story-" + System.currentTimeMillis(), loggedInUserId, content, imagePath);

        if (newsFeed.saveStory(newStory)) {
            JOptionPane.showMessageDialog(this, "Story added successfully!");
            refreshStories();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add story. Please try again.");
        }

        PostTextField.setText("What's on your mind..?");
    }

    private String selectImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select an Image");
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile().getAbsolutePath();
        }
        return null;
    }

    private void openProfileWindow() {
        try {
            UserRepo userRepo = new UserRepo();
            FriendService friendService = new FriendService(userRepo);
            Profile profileManager = new Profile(userRepo, new PostRepo());
            ProfileWindow profileWindow = new ProfileWindow(profileManager, friendService, loggedInUserId, userRepo);
            profileWindow.setVisible(true);
            this.setVisible(false);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error opening profile: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void resetSearchBar(){
        SearchField.setText("");
        KeyEvent keyEvent = new KeyEvent(SearchField, KeyEvent.KEY_RELEASED, System.currentTimeMillis(), 0, KeyEvent.VK_UNDEFINED, KeyEvent.CHAR_UNDEFINED);
        SearchField.dispatchEvent(keyEvent);
    }
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        SearchList = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        list = new javax.swing.JList<>();
        menu = new javax.swing.JPopupMenu();
        Stories = new javax.swing.JScrollPane();
        Sidebar = new javax.swing.JPanel();
        Friends = new javax.swing.JScrollPane();
        FriendSuggestions = new javax.swing.JScrollPane();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        profileButton = new javax.swing.JButton();
        CreateContent = new javax.swing.JPanel();
        PostButton = new javax.swing.JButton();
        StoryButton = new javax.swing.JButton();
        RefreshButton = new javax.swing.JButton();
        PostTextField = new javax.swing.JTextField();
        Feed1 = new javax.swing.JScrollPane();
        Feed = new javax.swing.JScrollPane();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        Groups = new javax.swing.JPanel();
        GroupSuggestions = new javax.swing.JPanel();
        SearchBar = new javax.swing.JPanel();
        SearchField = new javax.swing.JTextField();
        ActionsButton = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        notificationsPanel = new javax.swing.JPanel();

        list.setFont(new java.awt.Font("sansserif", 0, 14)); // NOI18N
        jScrollPane1.setViewportView(list);

        javax.swing.GroupLayout SearchListLayout = new javax.swing.GroupLayout(SearchList);
        SearchList.setLayout(SearchListLayout);
        SearchListLayout.setHorizontalGroup(
            SearchListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 361, Short.MAX_VALUE)
        );
        SearchListLayout.setVerticalGroup(
            SearchListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 265, Short.MAX_VALUE)
        );

        menu.setFocusable(false);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Friends");

        jLabel2.setText("Friend Suggestions");

        profileButton.setText("Profile");
        profileButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                profileButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout SidebarLayout = new javax.swing.GroupLayout(Sidebar);
        Sidebar.setLayout(SidebarLayout);
        SidebarLayout.setHorizontalGroup(
            SidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(profileButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(SidebarLayout.createSequentialGroup()
                .addGroup(SidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, SidebarLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(FriendSuggestions, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addComponent(Friends, javax.swing.GroupLayout.Alignment.TRAILING)
        );
        SidebarLayout.setVerticalGroup(
            SidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(SidebarLayout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Friends)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(FriendSuggestions, javax.swing.GroupLayout.PREFERRED_SIZE, 311, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(profileButton))
        );

        PostButton.setText("Post");

        StoryButton.setText("Add Story");
        StoryButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                StoryButtonActionPerformed(evt);
            }
        });

        RefreshButton.setText("Refresh");
        RefreshButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RefreshButtonButtonActionPerformed(evt);
            }
        });

        PostTextField.setText("What's on your mind..?");
        PostTextField.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                PostTextFieldMouseClicked(evt);
            }
        });
        PostTextField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                PostTextFieldActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout CreateContentLayout = new javax.swing.GroupLayout(CreateContent);
        CreateContent.setLayout(CreateContentLayout);
        CreateContentLayout.setHorizontalGroup(
            CreateContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(CreateContentLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(PostTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 505, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(CreateContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(PostButton, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(StoryButton))
                .addGap(18, 18, 18)
                .addComponent(RefreshButton)
                .addContainerGap(150, Short.MAX_VALUE))
        );
        CreateContentLayout.setVerticalGroup(
            CreateContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, CreateContentLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(CreateContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(PostTextField)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, CreateContentLayout.createSequentialGroup()
                        .addComponent(PostButton)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 15, Short.MAX_VALUE)
                        .addComponent(StoryButton))
                    .addComponent(RefreshButton, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        Feed1.setViewportView(Feed);

        jLabel3.setText("Posts");

        jLabel4.setText("Stories");

        jLabel5.setText("Groups");

        jLabel6.setText("Group Suggestions");

        javax.swing.GroupLayout GroupsLayout = new javax.swing.GroupLayout(Groups);
        Groups.setLayout(GroupsLayout);
        GroupsLayout.setHorizontalGroup(
            GroupsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 202, Short.MAX_VALUE)
        );
        GroupsLayout.setVerticalGroup(
            GroupsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 168, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout GroupSuggestionsLayout = new javax.swing.GroupLayout(GroupSuggestions);
        GroupSuggestions.setLayout(GroupSuggestionsLayout);
        GroupSuggestionsLayout.setHorizontalGroup(
            GroupSuggestionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 202, Short.MAX_VALUE)
        );
        GroupSuggestionsLayout.setVerticalGroup(
            GroupSuggestionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 181, Short.MAX_VALUE)
        );

        SearchField.setFont(new java.awt.Font("sansserif", 0, 14)); // NOI18N
        SearchField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SearchFieldActionPerformed(evt);
            }
        });
        SearchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                SearchFieldKeyReleased(evt);
            }
        });

        ActionsButton.setText("Actions");
        ActionsButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ActionsButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout SearchBarLayout = new javax.swing.GroupLayout(SearchBar);
        SearchBar.setLayout(SearchBarLayout);
        SearchBarLayout.setHorizontalGroup(
            SearchBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, SearchBarLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(SearchField, javax.swing.GroupLayout.DEFAULT_SIZE, 356, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(ActionsButton)
                .addGap(24, 24, 24))
        );
        SearchBarLayout.setVerticalGroup(
            SearchBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(SearchBarLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(SearchBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(SearchField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(ActionsButton))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel7.setText("Notifications");

        javax.swing.GroupLayout notificationsPanelLayout = new javax.swing.GroupLayout(notificationsPanel);
        notificationsPanel.setLayout(notificationsPanelLayout);
        notificationsPanelLayout.setHorizontalGroup(
            notificationsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 190, Short.MAX_VALUE)
        );
        notificationsPanelLayout.setVerticalGroup(
            notificationsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 169, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(CreateContent, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(GroupSuggestions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Groups, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7)
                            .addComponent(notificationsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(Stories)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(SearchBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(Feed1))
                        .addGap(18, 18, 18)
                        .addComponent(Sidebar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(Sidebar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(SearchBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(Stories, javax.swing.GroupLayout.DEFAULT_SIZE, 287, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(Feed1, javax.swing.GroupLayout.PREFERRED_SIZE, 356, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(Groups, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel6)
                        .addGap(18, 18, 18)
                        .addComponent(GroupSuggestions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel7)
                        .addGap(18, 18, 18)
                        .addComponent(notificationsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addComponent(CreateContent, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents



    private void StoryButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_StoryButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_StoryButtonActionPerformed

    private void RefreshButtonButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RefreshButtonButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_RefreshButtonButtonActionPerformed

    private void PostTextFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_PostTextFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_PostTextFieldActionPerformed

    private void PostTextFieldMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_PostTextFieldMouseClicked
        if(PostTextField.getText().equals("What's on your mind..?")){
            PostTextField.setText("");
        }
    }//GEN-LAST:event_PostTextFieldMouseClicked

    private void profileButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_profileButtonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_profileButtonActionPerformed

    private void SearchFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SearchFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SearchFieldActionPerformed

    private void SearchFieldKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SearchFieldKeyReleased
        String search = SearchField.getText().trim();
        if (!search.equals("")) {
            model.removeAllElements();
            // Pass the logged-in user ID directly to the search method
            for (Object object : searchService.searchUsersAndGroupsByName(search, loggedInUserId)) {
                if (object instanceof User) {
                    model.addElement(((User) object).getUsername());
                } else if (object instanceof Group) {
                    model.addElement(((Group) object).getName());
                }
            }
        }
        menu.show(SearchField, 0, SearchField.getHeight());
    }//GEN-LAST:event_SearchFieldKeyReleased

    private void ActionsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ActionsButtonActionPerformed
    }//GEN-LAST:event_ActionsButtonActionPerformed




    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws IOException {
        AuthenticationService authenticationService = new AuthenticationServiceImp(new HashMap<>());
        UserRepo userRepo = new UserRepo();
        GroupRepo groupRepo = new GroupRepo();
        ControlUser controller = new ControlUser(authenticationService, userRepo);
        GroupService groupService = new GroupService(groupRepo);
        SwingUtilities.invokeLater(() -> new NewsFeedWindow(controller,groupService, controller.getLoggedInUserId()).setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton ActionsButton;
    private javax.swing.JPanel CreateContent;
    private javax.swing.JScrollPane Feed;
    private javax.swing.JScrollPane Feed1;
    private javax.swing.JScrollPane FriendSuggestions;
    private javax.swing.JScrollPane Friends;
    private javax.swing.JPanel GroupSuggestions;
    private javax.swing.JPanel Groups;
    private javax.swing.JButton PostButton;
    private javax.swing.JTextField PostTextField;
    private javax.swing.JButton RefreshButton;
    private javax.swing.JPanel SearchBar;
    private javax.swing.JTextField SearchField;
    private javax.swing.JPanel SearchList;
    private javax.swing.JPanel Sidebar;
    private javax.swing.JScrollPane Stories;
    private javax.swing.JButton StoryButton;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JList<String> list;
    private javax.swing.JPopupMenu menu;
    private javax.swing.JPanel notificationsPanel;
    private javax.swing.JButton profileButton;
    // End of variables declaration//GEN-END:variables
}
