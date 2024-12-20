package backend.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class LIKE {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
     private Post post;

    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters and Setters
}

