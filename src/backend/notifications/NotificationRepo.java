package backend.notifications;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class NotificationRepo {
    private static NotificationRepo instance;
    private final List<Notification> notifications;
    private final File jsonFile;
    private final ObjectMapper objectMapper;

    private NotificationRepo() {
        jsonFile = new File("notifications.json");
        objectMapper = new ObjectMapper();
        notifications = loadNotifications();
    }

    public static synchronized NotificationRepo getInstance() {
        if (instance == null) {
            instance = new NotificationRepo();
        }
        return instance;
    }

    // Load notifications from JSON file
    private List<Notification> loadNotifications() {
        try {
            if (!jsonFile.exists()) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(jsonFile, new TypeReference<List<Notification>>() {});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Save notifications to JSON file
    private void saveNotifications() {
        try {
            objectMapper.writeValue(jsonFile, notifications);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addNotification(Notification notification) {
        notifications.add(notification);
        saveNotifications();
        System.out.println("Notification added: " + notification);
    }

    // Fetch notifications by user ID
    public List<Notification> getNotificationsByUser(String userId) {
        return notifications.stream()
                .filter(notification -> NOTIFICATION.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    // Fetch notifications by user ID and type
    public List<Notification> fetchByUserIdAndType(String userId, String type) {
        return notifications.stream()
                .filter(notification -> NOTIFICATION.getUserId().equals(userId) && NOTIFICATION.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }

    // Mark notifications as read for a user
    public void markNotificationsAsRead(String userId) {
        notifications.stream()
                .filter(notification -> NOTIFICATION.getUserId().equals(userId))
                .forEach(notification -> NOTIFICATION.setRead(true));
        saveNotifications();
    }
    public void removeNotificationBySender(String receiverId, String senderId, String type) {
        notifications.removeIf(notification -> 
            NOTIFICATION.getUserId().equals(receiverId) && 
            NOTIFICATION.getSenderId().equals(senderId) && 
            NOTIFICATION.getType().equalsIgnoreCase(type)
        );
        saveNotifications(); // Save updated notifications to the JSON file
        System.out.println("Notification removed for receiver: " + receiverId + ", sender: " + senderId);
    }
    public void removeNotificationById(String notificationId) {
        boolean removed = notifications.removeIf(notification -> NOTIFICATION.getId().equals(notificationId));
        if (removed) {
            saveNotifications(); // Persist changes to the JSON file
            System.out.println("Notification removed: " + notificationId);
        } else {
            System.out.println("Notification not found: " + notificationId);
        }
    }
}
