package backend.notifications;

import backend.content.PostRepo;
import backend.group.Group;
import backend.group.GroupRepo;
import backend.user.UserRepo;

import java.util.List;

public class NotificationService {
    private final NotificationRepo notificationRepo;
    private final UserRepo userRepo;
    private final GroupRepo groupRepo;
    private final PostRepo postRepo;

    public NotificationService(NotificationRepo notificationRepo, UserRepo userRepo, GroupRepo groupRepo, PostRepo postRepo) {
        this.notificationRepo = notificationRepo;
        this.userRepo = userRepo;
        this.groupRepo = groupRepo;
        this.postRepo = postRepo;
    }

    // Fetch all notifications for a specific user
    public List<Notification> fetchNotifications(String userId) {
        List<Notification> notifications = notificationRepo.getNotificationsByUser(userId);
        System.out.println("Fetched notifications for userId: " + userId + " -> " + notifications);
        return notifications;
    }

    // Notify user of a friend request
    public void notifyFriendRequest(String senderId, String receiverId) {
        System.out.println("Creating friend request notification from: " + senderId + " to: " + receiverId);

        String message = userRepo.findById(senderId)
                .map(user -> user.getUsername() + " sent you a friend request.")
                .orElse("You have a new friend request.");

        Notification notification = new Notification(
                java.util.UUID.randomUUID().toString(), // Notification ID
                receiverId,                            // Recipient user ID
                senderId,                              // Sender ID
                null,                                  // Group ID (not applicable)
                null,                                  // Entity ID (not applicable)
                "FriendRequest",                       // Notification type
                message,                               // Notification message
                false                                  // Unread by default
        );

        notificationRepo.addNotification(notification);
        System.out.println("Notification created: " + notification);
    }

    // Notify group members about an activity
    public void notifyGroupActivity(String groupId, String senderId, String message, String type, String entityId) {
        Group group = groupRepo.findById(groupId).orElse(null);
        if (group == null) {
            System.out.println("Group not found. Notification skipped.");
            return;
        }

        // Use memberIds to include all members
        List<String> memberIds = group.getMemberIds(); 

        System.out.println("All group members: " + memberIds); // Debug log

        for (String memberId : memberIds) {
            if (!memberId.equals(senderId)) { // Exclude the sender
                System.out.println("Notifying member: " + memberId); // Debug log for recipients
                Notification notification = new Notification(
                        java.util.UUID.randomUUID().toString(), // Notification ID
                        memberId,                               // Recipient user ID
                        senderId,                               // Sender ID
                        groupId,                                // Group ID
                        entityId,                               // Entity ID (e.g., postId)
                        type,                                   // Notification type
                        message,                                // Notification message
                        false                                   // Unread by default
                );
                notificationRepo.addNotification(notification);
            }
        }

        System.out.println("Notifications sent to group members (excluding sender) for group: " + groupId);
    }

    // Notify users of a new post
    public void notifyNewPost(String userId, String groupId, String postId) {
        String message = "A new post has been added to the group.";

        Notification notification = new Notification(
                java.util.UUID.randomUUID().toString(), // Unique notification ID
                userId,                                 // Recipient user ID
                null,                                   // No specific sender for this notification
                groupId,                                // Group ID
                postId,                                 // Post ID as the entity reference
                "NewPost",                              // Notification type
                message,                                // Notification message
                false                                   // Unread by default
        );

        notificationRepo.addNotification(notification);
    }

    // Mark notifications as read
    public void markNotificationsAsRead(String userId) {
        notificationRepo.markNotificationsAsRead(userId);
        System.out.println("Marked notifications as read for userId: " + userId);
    }
    
    // Remove a notification by its ID
    public boolean removeNotification(String notificationId) {
        try {
            NotificationRepo notificationRepo = NotificationRepo.getInstance();
            notificationRepo.removeNotificationById(notificationId);
            return true;
        } catch (Exception e) {
            System.out.println("Failed to remove notification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
