package ac.fidoteam.alkhalil.web.rest;

import ac.fidoteam.alkhalil.service.BahrCombineService;
import ac.fidoteam.alkhalil.service.dto.BahrBaitSearchCriteria;
import ac.fidoteam.alkhalil.service.impl.FiboTriEngineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur REST Hybride Metarab × FiboTri-Tachkil (MySQL Edition).
 *
 * Expose :
 *  - POST /api/fibotri/vocalize : Encodage modal tripolaire (N_max <= 200) et projection π ;
 *  - POST /api/fibotri/analyse-bayt : Scansion hybride de Bayt (Ṣadr + 'Ajuz) combinant
 *    l'encodeur FiboTri et la recherche MySQL `BahrCombineService.searchByKeyBahr(...)`.
 */
@RestController
@RequestMapping("/api/fibotri")
public class FiboTriResource {

    private final Logger log = LoggerFactory.getLogger(FiboTriResource.class);

    private final FiboTriEngineService fiboTriEngineService;
    private final BahrCombineService bahrCombineService;

    public FiboTriResource(FiboTriEngineService fiboTriEngineService, BahrCombineService bahrCombineService) {
        this.fiboTriEngineService = fiboTriEngineService;
        this.bahrCombineService = bahrCombineService;
    }

    @PostMapping("/vocalize")
    public ResponseEntity<Map<String, Object>> vocalizeAndProject(@RequestBody Map<String, Object> payload) {
        String text = payload.getOrDefault("text", "").toString();
        boolean ishbaa = Boolean.parseBoolean(payload.getOrDefault("ishbaaHemistichEnd", "false").toString());
        log.debug("REST request to FiboTri vocalize & project : {}", text);
        Map<String, Object> res = fiboTriEngineService.encodeAndProjectHemistich(text, ishbaa);
        return ResponseEntity.ok().body(res);
    }

    @PostMapping("/analyse-bayt")
    public ResponseEntity<Map<String, Object>> analyseBaytHybrid(@RequestBody Map<String, Object> payload) {
        String sadr = payload.getOrDefault("sadr", "").toString();
        String ajuz = payload.getOrDefault("ajuz", "").toString();
        log.debug("REST request to FiboTri Hybrid Bayt Analysis : {} / {}", sadr, ajuz);

        Map<String, Object> sadrRes = fiboTriEngineService.encodeAndProjectHemistich(sadr, true);
        Map<String, Object> ajuzRes = fiboTriEngineService.encodeAndProjectHemistich(ajuz, true);

        BahrBaitSearchCriteria criteria = new BahrBaitSearchCriteria();
        criteria.setPartie1(sadrRes.getOrDefault("valeurRhythmRtl", "").toString());
        criteria.setPartie2(ajuzRes.getOrDefault("valeurRhythmRtl", "").toString());

        List<String> matchedBahrs = bahrCombineService.searchByKeyBahr(criteria);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("sadr", sadrRes);
        out.put("ajuz", ajuzRes);
        out.put("matchedBahrs", matchedBahrs);
        out.put("bahrCombine", matchedBahrs.isEmpty() ? null : matchedBahrs.get(0));
        out.put("databaseEngine", "MySQL 8.0 (metarab)");
        return ResponseEntity.ok().body(out);
    }
}
