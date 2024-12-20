package backend.search;

import backend.group.Group;
import backend.group.GroupService;
import backend.user.ControlUser;
import backend.user.User;

import java.util.List;
import java.util.ArrayList;

public class SearchService {

    private final ControlUser controlUser;
    private final GroupService groupService;

    public SearchService(ControlUser controlUser, GroupService groupService) {
        this.controlUser = controlUser;
        this.groupService = groupService;
    }

    // Updated method to accept loggedInUserId directly
    public List<Object> searchUsersAndGroupsByName(String query, String loggedInUserId) {
        List<Object> results = new ArrayList<>();
        
        // Retrieve blocked users of the logged-in user
        List<String> blockedUsers = controlUser.getUserByID(loggedInUserId).getBlockedUsers();

        // Search for users, ensuring they're not blocked or the current user
        for (User user : controlUser.getUsers()) {
            if (!blockedUsers.contains(user.getUserId()) &&
                user.getUsername().contains(query) &&
                !user.getUserId().equals(loggedInUserId)) {
                results.add(user);
            }
        }

        // Search for groups
        for (Group group : groupService.getGroups()) {
            if (group.getName().contains(query)) {
                results.add(group);
            }
        }

        return results;
    }
}
