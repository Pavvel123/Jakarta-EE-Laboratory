package pl.chat.websocket;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.faces.push.Push;
import jakarta.faces.push.PushContext;
import jakarta.inject.Inject;
import pl.chat.event.Broadcast;
import pl.chat.event.ChatMessage;
import pl.chat.event.DirectMessage;

import java.util.Map;

@ApplicationScoped
public class ChatPushObserver {

    @Inject
    @Push(channel = "broadcastChannel")
    private PushContext broadcastChannel;

    @Inject
    @Push(channel = "privateChannel")
    private PushContext privateChannel;

    public void onBroadcastMessage(@Observes @Broadcast ChatMessage message) {
        broadcastChannel.send(message.toPayload());
    }

    public void onDirectMessage(@Observes @DirectMessage ChatMessage message) {
        Map<String, Object> payload = message.toPayload();
        privateChannel.send(payload, message.recipient());
        // Wyślij potwierdzenie także do nadawcy, jeśli nie pisze sam do siebie
        if (!message.sender().equals(message.recipient())) {
            privateChannel.send(payload, message.sender());
        }
    }
}