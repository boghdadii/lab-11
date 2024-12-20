package backend.content;

@Service
public class ChatService {
    @Autowired
    private MessageRepository messageRepository;

    public Message saveMessage(Message message) {
        return messageRepository.save(message);
    }

    public List<Message> getChatHistory(String sender, String receiver) {
        return messageRepository.findBySenderAndReceiver(sender, receiver);
    }
}

