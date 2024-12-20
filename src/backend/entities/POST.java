package backend.entities;

import jakarta.persistence.*;

@Entity
public class POST {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content;
    private int likeCount = 0;
    private int commentCount = 0;

    // Getters and Setters
}
