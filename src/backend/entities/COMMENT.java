package backend.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class COMMENT {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private Post post;

    private String content;
    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters and Setters
}

