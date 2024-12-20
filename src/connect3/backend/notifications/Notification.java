package backend.notifications;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Notification {
    private String id;
    private String userId; // The recipient of the notification
    private String senderId; // The sender of the notification
    private String groupId;  // Group ID (optional)
    private String entityId; // The entity ID (e.g., Post ID)
    private String type;     // Type of notification
    private String message;  // Notification message
    private boolean isRead;  // Read status

    // Default constructor (needed for Jackson deserialization)
    public Notification() {
    }

    // All-Args Constructor (for creating new notifications)
    @JsonCreator
    public Notification(
            @JsonProperty("id") String id,
            @JsonProperty("userId") String userId,
            @JsonProperty("senderId") String senderId,
            @JsonProperty("groupId") String groupId,
            @JsonProperty("entityId") String entityId,
            @JsonProperty("type") String type,
            @JsonProperty("message") String message,
            @JsonProperty("isRead") boolean isRead) {
        this.id = id;
        this.userId = userId;
        this.senderId = senderId;
        this.groupId = groupId;
        this.entityId = entityId;
        this.type = type;
        this.message = message;
        this.isRead = isRead;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}
