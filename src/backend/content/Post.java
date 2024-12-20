package backend.content;

import java.time.LocalDateTime;

public class Post extends Content {
    private String postId;

    public Post() {}

    public Post(String postId, String authorId, String content, LocalDateTime timestamp, String imagePath) {
        this.postId = postId;
        this.AuthorID = authorId;
        this.Content = content;
        this.Timestamp = timestamp;
        this.Imagepath = imagePath;
    }

    public static Post create(String postId, String authorId, String content, String imagePath) {
        LocalDateTime timestamp = LocalDateTime.now(); // Generate current timestamp
        return new Post(postId, authorId, content, timestamp, imagePath);
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getAuthorId() {
        return AuthorID;
    }

    public void setAuthorId(String authorId) {
        this.AuthorID = authorId;
    }

    @Override
    public LocalDateTime getTimestamp() {
        return super.getTimestamp();
    }

    @Override
    public void setTimestamp(LocalDateTime timestamp) {
        super.setTimestamp(timestamp);
    }

    @Override
    public String toString() {
        return "Post{" +
                "postId='" + postId + '\'' +
                ", authorId='" + AuthorID + '\'' +
                ", content='" + Content + '\'' +
                ", timestamp=" + Timestamp +
                ", imagePath='" + Imagepath + '\'' +
                '}';
    }
}
