package backend.entities;

@Entity
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sender;
    private String receiver;
    private String content;

    private LocalDateTime timestamp = LocalDateTime.now();

    // Getters and Setters
}

