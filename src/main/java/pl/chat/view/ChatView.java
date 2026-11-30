package pl.chat.view;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.event.Event;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import lombok.Getter;
import lombok.Setter;
import pl.chat.event.Broadcast;
import pl.chat.event.ChatMessage;
import pl.chat.event.DirectMessage;
import pl.user.domain.service.UserService;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class ChatView implements Serializable {

    private static final String ALL_RECIPIENTS = "ALL";

    @Inject
    private SecurityContext securityContext;

    @Inject
    private UserService userService;

    @Inject
    @Broadcast
    private Event<ChatMessage> broadcastEvent;

    @Inject
    @DirectMessage
    private Event<ChatMessage> directMessageEvent;

    @Getter
    @Setter
    private String messageText;

    @Getter
    @Setter
    private String selectedRecipient = ALL_RECIPIENTS;

    @Getter
    private List<String> availableUsers;

    @PostConstruct
    public void init() {
        this.availableUsers = userService.findAllUsernames();
    }

    public void sendMessage() {
        if (messageText == null || messageText.isBlank()) {
            return;
        }

        String sender = securityContext.getCallerPrincipal().getName();
        String trimmed = messageText.trim();

        if (ALL_RECIPIENTS.equals(selectedRecipient) || selectedRecipient == null || selectedRecipient.isBlank()) {
            broadcastEvent.fire(ChatMessage.of(sender, ALL_RECIPIENTS, trimmed, false));
        } else {
            directMessageEvent.fire(ChatMessage.of(sender, selectedRecipient, trimmed, true));
        }

        this.messageText = "";
    }
}