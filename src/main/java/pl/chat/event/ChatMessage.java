package pl.chat.event;

import java.io.Serializable;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public record ChatMessage(
    String sender,
    String recipient,
    String content,
    String timestamp,
    boolean direct
) implements Serializable {

    public static ChatMessage of(String sender, String recipient, String content, boolean direct) {
        String now = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        return new ChatMessage(sender, recipient, content, now, direct);
    }

    // Mapa serializuje się niezawodnie do JSON w PushContext (MyFaces / Mojarra)
    public Map<String, Object> toPayload() {
        return Map.of(
            "sender", sender,
            "recipient", recipient != null ? recipient : "ALL",
            "content", content,
            "timestamp", timestamp,
            "direct", direct
        );
    }
}