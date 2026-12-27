package ac.fidoteam.alkhalil.web.rest;

import ac.fidoteam.alkhalil.service.impl.PoetryChatbotService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Contrôleur REST pour le Chatbot Conversationnel sur la Poésie Arabe ('Ilm al-'Arūḍ)
 * et le moteur neuro-symbolique FiboTri-Tachkil.
 */
@RestController
@RequestMapping("/api/chatbot")
public class PoetryChatbotResource {

    private final Logger log = LoggerFactory.getLogger(PoetryChatbotResource.class);

    private final PoetryChatbotService poetryChatbotService;

    public PoetryChatbotResource(PoetryChatbotService poetryChatbotService) {
        this.poetryChatbotService = poetryChatbotService;
    }

    @PostMapping("/ask")
    public ResponseEntity<Map<String, Object>> askChatbot(@RequestBody Map<String, Object> payload) {
        String message = payload != null && payload.get("message") != null ? payload.get("message").toString() : "";
        log.debug("REST request to Arabic Poetry Chatbot : {}", message);
        Map<String, Object> response = poetryChatbotService.processMessage(message);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/suggestions")
    public ResponseEntity<List<Map<String, String>>> getQuickSuggestions() {
        log.debug("REST request to get Arabic Poetry Chatbot suggestions");
        return ResponseEntity.ok().body(poetryChatbotService.getQuickSuggestions());
    }
}
