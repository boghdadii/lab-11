package backend.content;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Story extends Content {

    private String storyID;
    private static List<Story> storyList = new ArrayList<>();

    public Story() {}

    public Story(String storyID, String authorID, String content, LocalDateTime timestamp, String imagePath) {
        this.storyID = storyID;
        this.AuthorID = authorID;
        this.Content = content;
        this.Timestamp = timestamp;
        this.Imagepath = imagePath;
    }

    public static Story create(String storyID, String authorID, String content, String imagePath) {
        return new Story(
            storyID,
            authorID,
            content,
            LocalDateTime.now(),
            imagePath
        );
    }

    public String getStoryID() {
        return storyID;
    }

    public void setStoryID(String storyID) {
        this.storyID = storyID;
    }

    public static void addStory(Story story) {
        storyList.add(story);
    }

    public static List<Story> getActiveStories() {
        return storyList.stream()
                .filter(story -> story.getTimestamp().plusHours(24).isAfter(LocalDateTime.now()))
                .collect(Collectors.toList());
    }

    public static void resetStoryList() {
        storyList.clear();
    }

    public static List<Story> getAllStories() {
        return new ArrayList<>(storyList);
    }

    @Override
    public LocalDateTime getTimestamp() {
        return super.getTimestamp();
    }

    @Override
    public void setTimestamp(LocalDateTime timestamp) {
        super.setTimestamp(timestamp);
    }
}
