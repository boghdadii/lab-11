package backend.content;

import backend.objectMapper.ObjectMapperConfig;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class PostRepo {
    private static final String POSTS_FILE = "posts.json";
    private final ObjectMapper objectMapper;
    private List<Post> posts;

    public PostRepo() throws IOException {
        this.objectMapper = ObjectMapperConfig.getConfiguredObjectMapper(); // Use the configured ObjectMapper
        loadPosts();
    }

    // Load posts from JSON file
    private void loadPosts() throws IOException {
        File file = new File(POSTS_FILE);
        if (file.exists()) {
            posts = objectMapper.readValue(file, new TypeReference<List<Post>>() {});
        } else {
            posts = new ArrayList<>();
        }
    }

    // Find posts by Author ID
    public List<Post> findPostsByUserId(String userId) {
        return posts.stream()
                    .filter(post -> post.getAuthorID().equals(userId))
                    .collect(Collectors.toList());
    }

    // Find a post by its ID
    public Optional<Post> findById(String postId) {
        return posts.stream()
                    .filter(post -> post.getPostId().equals(postId))
                    .findFirst();
    }

    // Save a new post to the repository
    public void savePost(Post post) throws IOException {
        posts.add(post);
        savePostsToFile();
    }

    // Save the updated posts list to the JSON file
    private void savePostsToFile() throws IOException {
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(POSTS_FILE), posts);
    }

    // Delete a post by its ID
    public boolean deletePostById(String postId) throws IOException {
        boolean removed = posts.removeIf(post -> post.getPostId().equals(postId));
        if (removed) {
            savePostsToFile(); // Update the file
        }
        return removed;
    }

    // Retrieve all posts
    public List<Post> getAllPosts() {
        return new ArrayList<>(posts);
    }
}
