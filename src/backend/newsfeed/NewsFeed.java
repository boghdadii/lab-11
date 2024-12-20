package backend.newsfeed;

import backend.objectMapper.ObjectMapperConfig;
import backend.content.Post;
import backend.content.Story;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class NewsFeed {

    private static final String POSTS_JSON_FILE = "Posts.json";
    private static final String STORIES_JSON_FILE = "Stories.json";
    private final ObjectMapper mapper;

    private List<Post> postList = new ArrayList<>();
    private List<Story> storyList = new ArrayList<>();

    public NewsFeed() {
        this.mapper = ObjectMapperConfig.getConfiguredObjectMapper();
        loadPostsFromFile();
        loadStoriesFromFile();
    }

    public List<Post> fetchPosts() {
        return new ArrayList<>(postList);
    }

    public boolean savePost(Post post) {
        try {
            postList.add(post);
            savePostsToFile();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void loadPostsFromFile() {
        try {
            File file = new File(POSTS_JSON_FILE);
            if (!file.exists()) {
                file.createNewFile();
                mapper.writeValue(file, new ArrayList<>());
            }
            postList = mapper.readValue(file, mapper.getTypeFactory().constructCollectionType(List.class, Post.class));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void savePostsToFile() {
        try {
            mapper.writeValue(new File(POSTS_JSON_FILE), postList);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Story> fetchActiveStories() {
        return new ArrayList<>(storyList.stream()
                .filter(story -> story.getTimestamp().plusHours(24).isAfter(java.time.LocalDateTime.now()))
                .toList());
    }

    public boolean saveStory(Story story) {
        try {
            storyList.add(story);
            saveStoriesToFile();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void loadStoriesFromFile() {
        try {
            File file = new File(STORIES_JSON_FILE);
            if (!file.exists()) {
                file.createNewFile();
                mapper.writeValue(file, new ArrayList<>());
            }
            storyList = mapper.readValue(file, mapper.getTypeFactory().constructCollectionType(List.class, Story.class));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveStoriesToFile() {
        try {
            mapper.writeValue(new File(STORIES_JSON_FILE), storyList);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void resetStories() {
        try {
            mapper.writeValue(new File(STORIES_JSON_FILE), new ArrayList<>()); // Write an empty list
            storyList = new ArrayList<>(); // Reset the in-memory list
            System.out.println("Stories.json file has been reset.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
