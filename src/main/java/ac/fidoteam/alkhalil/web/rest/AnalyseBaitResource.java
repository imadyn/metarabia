package ac.fidoteam.alkhalil.web.rest;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ac.fidoteam.alkhalil.service.impl.FiboTriEngineService;

/**
 * REST controller for morphological and prosodic word analysis.
 */
@RestController
@RequestMapping("/api")
public class AnalyseBaitResource {

    private final Logger log = LoggerFactory.getLogger(AnalyseBaitResource.class);

    private final FiboTriEngineService fiboTriEngineService;

    public AnalyseBaitResource(FiboTriEngineService fiboTriEngineService) {
        this.fiboTriEngineService = fiboTriEngineService;
    }

    /**
     * {@code GET  /analyser-mot} : get all the words with possible vowels.
     *
     * @param mot the Arabic word to analyze.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of vocalized suggestions in body.
     */
    @GetMapping("/analyser-mot")
    public ResponseEntity<List<String>> analyserMot(
        @RequestParam(value = "mot", required = false) String mot,
        @RequestParam(value = "word", required = false) String word
    ) {
        String target = (mot != null && !mot.trim().isEmpty()) ? mot : word;
        log.debug("REST request to get suggestion mots bait by mot : {}", target);
        List<String> suggestions = fiboTriEngineService.analyzeWordSuggestions(target);
        return ResponseEntity.ok().body(suggestions);
    }
}
