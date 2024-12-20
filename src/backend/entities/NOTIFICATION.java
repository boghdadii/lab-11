package backend.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class NOTIFICATION {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    private String type; // 'like', 'comment'

    @ManyToOne
    private Post post;

    private boolean seen = false;
    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters and Setters
}

