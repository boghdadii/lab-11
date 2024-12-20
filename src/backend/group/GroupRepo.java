package backend.group;

import backend.content.Post;
import backend.objectMapper.ObjectMapperConfig;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GroupRepo {
    private final String FILE_PATH = "Groups.json";
    private List<Group> groups;
    private final ObjectMapper objectMapper;

    public GroupRepo() {
        objectMapper = ObjectMapperConfig.getConfiguredObjectMapper(); // Use the configured ObjectMapper
        loadGroups();
    }

    private void loadGroups() {
        try {
            File file = new File(FILE_PATH);
            if (file.exists()) {
                groups = objectMapper.readValue(file, new TypeReference<>() {});
            } else {
                groups = new ArrayList<>();
            }
        } catch (Exception e) {
            groups = new ArrayList<>();
            e.printStackTrace(); // Log any issues during loading
        }
    }

    public void saveGroups() {
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(FILE_PATH), groups); // Use the configured ObjectMapper
        } catch (IOException e) {
            e.printStackTrace(); // Log any issues during saving
        }
    }

    public List<Group> getAllGroups() {
        return groups;
    }

    public Optional<Group> findById(String groupId) {
        return groups.stream()
                     .filter(group -> group.getGroupId().equals(groupId))
                     .findFirst();
    }

    public Optional<Post> findPostInGroup(String groupId, String postId) {
        return findById(groupId)
                .flatMap(group -> group.getPosts().stream()
                        .filter(post -> post.getPostId().equals(postId))
                        .findFirst());
    }

    public Optional<Post> findPostById(String postId) {
        return groups.stream()
                .flatMap(group -> group.getPosts().stream())
                .filter(post -> post.getPostId().equals(postId))
                .findFirst();
    }

    public void addGroup(Group group) {
        groups.add(group);
        saveGroups();
    }

    public boolean deleteGroup(String groupId) {
        Optional<Group> optionalGroup = findById(groupId);
        if (optionalGroup.isPresent()) {
            groups.remove(optionalGroup.get());
            saveGroups();
            return true;
        }
        return false;
    }

    public boolean addPostToGroup(String groupId, Post post) {
        Optional<Group> optionalGroup = findById(groupId);
        if (optionalGroup.isPresent()) {
            Group group = optionalGroup.get();
            group.addPost(post);
            saveGroups();
            return true;
        }
        return false;
    }

    public boolean removePostFromGroup(String groupId, String postId) {
        Optional<Group> optionalGroup = findById(groupId);
        if (optionalGroup.isPresent()) {
            Group group = optionalGroup.get();
            group.removePost(postId);
            saveGroups();
            return true;
        }
        return false;
    }
}
