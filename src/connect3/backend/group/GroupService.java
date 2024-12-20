package backend.group;

import backend.content.Post;
import backend.notifications.NotificationService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GroupService {
    private final GroupRepo groupRepo;

    public GroupService(GroupRepo groupRepo) {
        this.groupRepo = groupRepo;
    }

    // Create a new group
    public Group createGroup(String groupId, String name, String description, String groupPhotoPath, String creatorId) {
        Group group = new Group(groupId, name, description, groupPhotoPath, creatorId);
        groupRepo.addGroup(group);
        return group;
    }

    // Delete a group (only by Primary Admin)
    public boolean deleteGroup(String groupId, String userId) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        if (groupOpt.isPresent()) {
            Group group = groupOpt.get();

            // Only allow the Primary Admin to delete
            if (!group.getPrimaryAdminId().equals(userId)) {
                return false;
            }

            // Perform additional cleanup before deletion
            groupRepo.deleteGroup(groupId); // Removes the group from the repository
            return true;
        }
        return false;
    }

    // Send a join request
    public boolean sendJoinRequest(String groupId, String userId) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        if (groupOpt.isPresent()) {
            Group group = groupOpt.get();
            if (!group.getMemberIds().contains(userId) && !group.getJoinRequests().contains(userId)) {
                group.addJoinRequest(userId);
                groupRepo.saveGroups();
                return true; // Successfully added request
            }
        }
        return false; // Already requested or member
    }

    // Approve a join request
    public boolean approveMembership(String groupId, String memberId, String adminId) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        if (groupOpt.isPresent()) {
            Group group = groupOpt.get();
            if ((group.getAdminIds().contains(adminId) || group.getPrimaryAdminId().equals(adminId)) &&
                group.getJoinRequests().contains(memberId)) {
                group.addMember(memberId);
                group.removeJoinRequest(memberId); // Remove the request after approval
                groupRepo.saveGroups();
                return true;
            }
        }
        return false;
    }

    // Decline a join request
    public boolean declineMembership(String groupId, String memberId, String adminId) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        if (groupOpt.isPresent()) {
            Group group = groupOpt.get();
            if ((group.getAdminIds().contains(adminId) || group.getPrimaryAdminId().equals(adminId)) &&
                group.getJoinRequests().contains(memberId)) {
                group.removeJoinRequest(memberId); // Remove the request after declining
                groupRepo.saveGroups();
                return true;
            }
        }
        return false;
    }

    // Remove a member (Admins and Primary Admin)
    public boolean removeMember(String groupId, String memberId, String adminId) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        if (groupOpt.isPresent()) {
            Group group = groupOpt.get();
            if ((group.getAdminIds().contains(adminId) || group.getPrimaryAdminId().equals(adminId)) &&
                !group.getPrimaryAdminId().equals(memberId)) { // Cannot remove primary admin
                group.removeMember(memberId);
                groupRepo.saveGroups();
                return true;
            }
        }
        return false;
    }

    // Promote a user to admin (Primary Admin only)
    public boolean promoteToAdmin(String groupId, String userId, String primaryAdminId) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        if (groupOpt.isPresent()) {
            Group group = groupOpt.get();
            if (group.getPrimaryAdminId().equals(primaryAdminId) && !group.getAdminIds().contains(userId)) {
                group.addAdmin(userId);
                groupRepo.saveGroups();
                return true;
            }
        }
        return false;
    }

    // Demote an admin to a normal user (Primary Admin only)
    public boolean demoteFromAdmin(String groupId, String userId, String primaryAdminId) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        if (groupOpt.isPresent()) {
            Group group = groupOpt.get();
            if (group.getPrimaryAdminId().equals(primaryAdminId) && group.getAdminIds().contains(userId)) {
                group.removeAdmin(userId);
                groupRepo.saveGroups();
                return true;
            }
        }
        return false;
    }

    // Post content in the group (all members)
    public boolean postContent(String groupId, String userId, Post post, NotificationService notificationService) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        if (groupOpt.isPresent()) {
            Group group = groupOpt.get();
            if (group.getMemberIds().contains(userId)) { // Ensure user is a member
                boolean added = groupRepo.addPostToGroup(groupId, post); // Add post to the group

                if (added) {
                    // Notify all members about the new post
                    for (String memberId : group.getMemberIds()) {
                        if (!memberId.equals(userId)) { // Avoid notifying the author themselves
                            notificationService.notifyNewPost(memberId, groupId, post.getPostId()); // Pass postId
                        }
                    }
                    return true;
                }
            }
        }
        return false;
    }
    
    public List<Post> getPostsByGroup(String groupId) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        return groupOpt.map(Group::getPosts).orElse(new ArrayList<>());
    }


    // Leave the group (Normal Users and Normal Admins)
    public boolean leaveGroup(String groupId, String userId) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        if (groupOpt.isPresent()) {
            Group group = groupOpt.get();
            if (group.getPrimaryAdminId().equals(userId)) {
                // Primary admin cannot leave the group
                return false;
            }
            group.removeMember(userId);
            if (group.getAdminIds().contains(userId)) {
                group.removeAdmin(userId); // Remove from admin list if the user is an admin
            }
            groupRepo.saveGroups();
            return true;
        }
        return false;
    }

    // Suggest groups (all groups the user is not a member of and no pending requests)
    public List<Group> suggestGroups(String userId) {
        List<Group> suggestedGroups = new ArrayList<>();
        for (Group group : groupRepo.getAllGroups()) {
            if (!group.getMemberIds().contains(userId) && !group.getJoinRequests().contains(userId)) {
                suggestedGroups.add(group);
            }
        }
        return suggestedGroups;
    }
    
    public void removeFromSuggestions(String groupId, String userId) {
        Optional<Group> groupOptional = groupRepo.findById(groupId);
        if (groupOptional.isPresent()) {
            Group group = groupOptional.get();

            // Remove user from suggestions if applicable
            if (group.getMemberIds().contains(userId)) {
                group.getMemberIds().remove(userId);
            }

            groupRepo.saveGroups();
            System.out.println("Group " + groupId + " removed from suggestions for user " + userId);
        }
    }

    // Get all groups a user has joined
    public List<Group> getGroupsByUser(String userId) {
        List<Group> userGroups = new ArrayList<>();
        for (Group group : groupRepo.getAllGroups()) {
            if (group.getMemberIds().contains(userId)) {
                userGroups.add(group);
            }
        }
        return userGroups;
    }

    // Get all groups in the system
    public List<Group> getGroups() {
        return groupRepo.getAllGroups();
    }
}
