package ac.fidoteam.alkhalil.websocket;

import java.security.Principal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import ac.fidoteam.alkhalil.service.dto.MessageDTO;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class WebSocketEventListenerTest {

    private SimpMessagingTemplate messagingTemplate;
    private WebSocketEventListener listener;

    @BeforeEach
    public void setup() {
        messagingTemplate = mock(SimpMessagingTemplate.class);
        listener = new WebSocketEventListener(messagingTemplate);
    }

    @Test
    public void firstConnectBroadcastsJoinedAndTracksSession() {
        listener.handleWebSocketConnectListener(connectEvent("s1", "alice"));

        assertThat(listener.getSessions()).containsExactly("alice");
        ArgumentCaptor<MessageDTO> captor = ArgumentCaptor.forClass(MessageDTO.class);
        verify(messagingTemplate, times(1)).convertAndSend(eq(WebSocketEventListener.CHAT_TOPIC), captor.capture());
        assertThat(captor.getValue().getType()).isEqualTo(WebSocketEventListener.TYPE_JOINED);
        assertThat(captor.getValue().getFromUserName()).isEqualTo("alice");
    }

    @Test
    public void secondTabDoesNotThrowOrDuplicateJoinedBroadcast() {
        listener.handleWebSocketConnectListener(connectEvent("s1", "alice"));
        listener.handleWebSocketConnectListener(connectEvent("s2", "alice"));

        assertThat(listener.getSessions()).containsExactly("alice");
        verify(messagingTemplate, times(1)).convertAndSend(eq(WebSocketEventListener.CHAT_TOPIC), org.mockito.ArgumentMatchers.any(MessageDTO.class));

        listener.handleWebSocketDisconnectListener(disconnectEvent("s1", "alice"));
        assertThat(listener.getSessions()).containsExactly("alice");
        verifyNoMoreInteractions(messagingTemplate);
    }

    @Test
    public void lastDisconnectRemovesUserEvenWhenPrincipalIsNullAndAllowsReconnect() {
        listener.handleWebSocketConnectListener(connectEvent("s1", "alice"));
        listener.handleWebSocketDisconnectListener(disconnectEvent("s1", null));

        assertThat(listener.getSessions()).isEmpty();
        ArgumentCaptor<MessageDTO> captor = ArgumentCaptor.forClass(MessageDTO.class);
        verify(messagingTemplate, times(2)).convertAndSend(eq(WebSocketEventListener.CHAT_TOPIC), captor.capture());
        assertThat(captor.getAllValues().get(0).getType()).isEqualTo(WebSocketEventListener.TYPE_JOINED);
        assertThat(captor.getAllValues().get(1).getType()).isEqualTo(WebSocketEventListener.TYPE_LEFT);
        assertThat(captor.getAllValues().get(1).getFromUserName()).isEqualTo("alice");

        listener.handleWebSocketConnectListener(connectEvent("s2", "alice"));
        assertThat(listener.getSessions()).containsExactly("alice");
        verify(messagingTemplate, times(3)).convertAndSend(eq(WebSocketEventListener.CHAT_TOPIC), org.mockito.ArgumentMatchers.any(MessageDTO.class));
    }

    private SessionConnectedEvent connectEvent(String sessionId, String username) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.CONNECTED);
        accessor.setSessionId(sessionId);
        Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
        Principal principal = username != null ? () -> username : null;
        return new SessionConnectedEvent(this, message, principal);
    }

    private SessionDisconnectEvent disconnectEvent(String sessionId, String username) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.DISCONNECT);
        accessor.setSessionId(sessionId);
        Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
        Principal principal = username != null ? () -> username : null;
        return new SessionDisconnectEvent(this, message, sessionId, CloseStatus.NORMAL, principal);
    }
}
