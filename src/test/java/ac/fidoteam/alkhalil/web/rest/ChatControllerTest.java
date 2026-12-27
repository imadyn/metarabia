package ac.fidoteam.alkhalil.web.rest;

import java.security.Principal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ac.fidoteam.alkhalil.service.dto.MessageDTO;

import static org.assertj.core.api.Assertions.assertThat;

public class ChatControllerTest {

    private ChatController chatController;

    @BeforeEach
    public void setup() {
        chatController = new ChatController();
    }

    @Test
    public void sendMessageShouldTrimTextAndEnforcePrincipalUsername() {
        MessageDTO dto = new MessageDTO();
        dto.setType(ChatController.TYPE_MESSAGE);
        dto.setFrom(1L);
        dto.setFromUserName("spoofed-user");
        dto.setMessage("  Bonjour tout le monde  ");
        Principal principal = () -> "alice";

        MessageDTO result = chatController.sendMsg(dto, principal);

        assertThat(result).isNotNull();
        assertThat(result.getType()).isEqualTo(ChatController.TYPE_MESSAGE);
        assertThat(result.getFromUserName()).isEqualTo("alice");
        assertThat(result.getMessage()).isEqualTo("Bonjour tout le monde");
    }

    @Test
    public void sendMessageShouldRejectBlankMessage() {
        MessageDTO dto = new MessageDTO();
        dto.setType(ChatController.TYPE_MESSAGE);
        dto.setFrom(1L);
        dto.setMessage("   ");

        MessageDTO result = chatController.sendMsg(dto, () -> "alice");

        assertThat(result).isNull();
    }

    @Test
    public void sendTypingShouldPropagatePrincipalUsername() {
        MessageDTO dto = new MessageDTO();
        dto.setType(ChatController.TYPE_TYPING);
        dto.setFrom(2L);
        dto.setFromUserName("wrong");

        MessageDTO result = chatController.sendMsg(dto, () -> "bob");

        assertThat(result).isNotNull();
        assertThat(result.getType()).isEqualTo(ChatController.TYPE_TYPING);
        assertThat(result.getFromUserName()).isEqualTo("bob");
    }

    @Test
    public void sendPresenceEventFromClientShouldBeRejected() {
        MessageDTO joined = new MessageDTO();
        joined.setType("JOINED");
        joined.setFrom(1L);

        MessageDTO left = new MessageDTO();
        left.setType("LEFT");
        left.setFrom(1L);

        assertThat(chatController.sendMsg(joined, () -> "alice")).isNull();
        assertThat(chatController.sendMsg(left, () -> "alice")).isNull();
    }
}
