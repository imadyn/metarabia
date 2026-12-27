package ac.fidoteam.alkhalil.web.rest;

import java.security.Principal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

import ac.fidoteam.alkhalil.service.dto.MessageDTO;

@Controller
public class ChatController {

    public static final String TYPE_MESSAGE = "MESSAGE";
    public static final String TYPE_TYPING = "TYPING";

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    @MessageMapping("/chat")
    @SendTo("/topic/chat")
    public MessageDTO sendMsg(@Payload MessageDTO messageDTO, Principal principal) {
        if (messageDTO == null || !StringUtils.hasText(messageDTO.getType())) {
            return null;
        }

        String type = messageDTO.getType();
        if (TYPE_MESSAGE.equals(type)) {
            if (!StringUtils.hasText(messageDTO.getMessage())) {
                return null;
            }
            messageDTO.setMessage(messageDTO.getMessage().trim());
        } else if (!TYPE_TYPING.equals(type)) {
            return null;
        }

        if (principal != null) {
            messageDTO.setFromUserName(principal.getName());
        }

        log.debug("Broadcasting chat event {}", messageDTO);
        return messageDTO;
    }
}
