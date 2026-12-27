package ac.fidoteam.alkhalil.websocket;

import java.security.Principal;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import ac.fidoteam.alkhalil.service.dto.MessageDTO;

@Component
public class WebSocketEventListener {

    public static final String CHAT_TOPIC = "/topic/chat";
    public static final String TYPE_JOINED = "JOINED";
    public static final String TYPE_LEFT = "LEFT";

    private static final Logger logger = LoggerFactory.getLogger(WebSocketEventListener.class);

    private final Map<String, Set<String>> userSessions = new ConcurrentHashMap<>();
    private final Map<String, String> sessionUsers = new ConcurrentHashMap<>();
    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketEventListener(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        Principal user = event.getUser();
        String sessionId = StompHeaderAccessor.wrap(event.getMessage()).getSessionId();
        if (user == null || user.getName() == null || sessionId == null) {
            return;
        }

        String username = user.getName();
        sessionUsers.put(sessionId, username);

        final boolean[] becameOnline = { false };
        userSessions.compute(username, (key, existingSessions) -> {
            Set<String> sessions = existingSessions != null ? existingSessions : ConcurrentHashMap.newKeySet();
            if (sessions.isEmpty()) {
                becameOnline[0] = true;
            }
            sessions.add(sessionId);
            return sessions;
        });

        logger.debug("WebSocket connected: user={}, sessionId={}, becameOnline={}", username, sessionId, becameOnline[0]);
        if (becameOnline[0]) {
            broadcastPresence(TYPE_JOINED, username);
        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        String sessionId = StompHeaderAccessor.wrap(event.getMessage()).getSessionId();
        if (sessionId == null) {
            return;
        }

        String username = sessionUsers.remove(sessionId);
        if (username == null && event.getUser() != null) {
            username = event.getUser().getName();
        }
        if (username == null) {
            return;
        }

        final boolean[] becameOffline = { false };
        userSessions.computeIfPresent(username, (key, sessions) -> {
            sessions.remove(sessionId);
            if (sessions.isEmpty()) {
                becameOffline[0] = true;
                return null;
            }
            return sessions;
        });

        logger.debug("WebSocket disconnected: user={}, sessionId={}, becameOffline={}", username, sessionId, becameOffline[0]);
        if (becameOffline[0]) {
            broadcastPresence(TYPE_LEFT, username);
        }
    }

    /**
     * @return unmodifiable set of online usernames
     */
    public Set<String> getSessions() {
        return Collections.unmodifiableSet(userSessions.keySet());
    }

    private void broadcastPresence(String type, String username) {
        MessageDTO presenceMessage = new MessageDTO();
        presenceMessage.setType(type);
        presenceMessage.setFromUserName(username);
        messagingTemplate.convertAndSend(CHAT_TOPIC, presenceMessage);
    }
}
