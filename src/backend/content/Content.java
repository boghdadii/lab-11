package backend.content;

import java.time.LocalDateTime;

public abstract class Content {

    protected String AuthorID;
    protected String Content;
    protected LocalDateTime Timestamp;
    protected String Imagepath;

    public Content() {}

    public String getImagePath() {
        return Imagepath;
    }

    public void setImagePath(String imagepath) {
        Imagepath = imagepath;
    }

    public String getContent() {
        return Content;
    }

    public void setContent(String content) {
        this.Content = content;
    }

    public String getAuthorID() {
        return AuthorID;
    }

    public void setAuthorID(String AuthorID) {
        this.AuthorID = AuthorID;
    }

    public LocalDateTime getTimestamp() {
        return Timestamp;
    }

    public void setTimestamp(LocalDateTime Timestamp) {
        this.Timestamp = Timestamp;
    }
}
