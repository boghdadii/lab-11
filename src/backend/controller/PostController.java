package backend.controller;

import com.example.entity.*;
import com.example.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/posts")
public class PostController {
    @Autowired
    private PostRepository postRepository;

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @PostMapping("/{postId}/like")
    public ResponseEntity<String> likePost(@PathVariable Long postId, @RequestParam Long userId) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));

        // Check if the user already liked the post
        if (likeRepository.existsByPostAndUser(postId, userId)) {
            return ResponseEntity.badRequest().body("Already liked!");
        }

        Like like = new Like();
        like.setPost(post);
        likeRepository.save(like);

        post.setLikeCount(post.getLikeCount() + 1);
        postRepository.save(post);

        Notification notification = new Notification();
        notification.setPost(post);
        notification.setType("like");
        notification.setUser(post.getUser());
        notificationRepository.save(notification);

        return ResponseEntity.ok("Post liked!");
    }

    @PostMapping("/{postId}/comment")
    public ResponseEntity<String> commentOnPost(@PathVariable Long postId, @RequestParam Long userId, @RequestBody String content) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setContent(content);
        commentRepository.save(comment);

        post.setCommentCount(post.getCommentCount() + 1);
        postRepository.save(post);

        Notification notification = new Notification();
        notification.setPost(post);
        notification.setType("comment");
        notification.setUser(post.getUser());
        notificationRepository.save(notification);

        return ResponseEntity.ok("Comment added!");
    }
}
