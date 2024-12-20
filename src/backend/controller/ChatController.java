package backend.controller;

@Controller
public class ChatController {

    @Autowired
    private ChatService chatService;

    @MessageMapping("/send") // Maps to "/app/send"
    @SendTo("/topic/messages") // Sends messages to "/topic/messages"
    public Message sendMessage(@Payload Message message) {
        // Save message to the database
        return chatService.saveMessage(message);
    }

    @GetMapping("/chat/history")
    @ResponseBody
    public List<Message> getChatHistory(@RequestParam String sender, @RequestParam String receiver) {
        return chatService.getChatHistory(sender, receiver);
    }
}

