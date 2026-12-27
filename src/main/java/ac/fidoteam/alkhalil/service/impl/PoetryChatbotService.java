package ac.fidoteam.alkhalil.service.impl;

import ac.fidoteam.alkhalil.service.BahrCombineService;
import ac.fidoteam.alkhalil.service.dto.BahrBaitSearchCriteria;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service conversationnel hybride dédié à la Poésie Arabe ('Ilm al-'Arūḍ),
 * aux 16 Mers poétiques d'Al-Khalīl (Buḥūr B1..B16), aux 8 Tafā'īl fondamentales
 * et au moteur neuro-symbolique FiboTri-Tachkil (Automate de Fibonacci & logique tripolaire).
 */
@Service
public class PoetryChatbotService {

    private final FiboTriEngineService fiboTriEngineService;
    private final BahrCombineService bahrCombineService;

    public static class BahrInfo {
        public final String code;
        public final String nameAr;
        public final String nameFr;
        public final String tafailAr;
        public final String miftahAr;
        public final String signatureRef;
        public final String exampleSadr;
        public final String exampleAjuz;
        public final String poet;

        public BahrInfo(String code, String nameAr, String nameFr, String tafailAr,
                        String miftahAr, String signatureRef,
                        String exampleSadr, String exampleAjuz, String poet) {
            this.code = code;
            this.nameAr = nameAr;
            this.nameFr = nameFr;
            this.tafailAr = tafailAr;
            this.miftahAr = miftahAr;
            this.signatureRef = signatureRef;
            this.exampleSadr = exampleSadr;
            this.exampleAjuz = exampleAjuz;
            this.poet = poet;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("code", code);
            m.put("nameAr", nameAr);
            m.put("nameFr", nameFr);
            m.put("tafailAr", tafailAr);
            m.put("miftahAr", miftahAr);
            m.put("signatureRef", signatureRef);
            m.put("exampleSadr", exampleSadr);
            m.put("exampleAjuz", exampleAjuz);
            m.put("poet", poet);
            return m;
        }
    }

    private final Map<String, BahrInfo> bahrCatalog = new LinkedHashMap<>();

    public PoetryChatbotService(FiboTriEngineService fiboTriEngineService, BahrCombineService bahrCombineService) {
        this.fiboTriEngineService = fiboTriEngineService;
        this.bahrCombineService = bahrCombineService;
        initBahrCatalog();
    }

    private void initBahrCatalog() {
        registerBahr(new BahrInfo(
            "B1", "بحر الطويل", "At-Tawīl (Le Long)",
            "فَعُولُنْ مَفَاعِيلُنْ فَعُولُنْ مَفَاعِيلُنْ",
            "طَوِيلٌ لَهُ دُونَ البُحُورِ فَضَائِلُ / فَعُولُنْ مَفَاعِيلُنْ فَعُولُنْ مَفَاعِلُ",
            "0101011 / 0101011",
            "قِفَا نَبْكِ مِنْ ذِكْرَى حَبِيبٍ وَمَنْزِلِ",
            "بِسِقْطِ اللِّوَى بَيْنَ الدَّخُولِ فَحَوْمَلِ",
            "امرؤ القيس (Imru' al-Qais)"
        ));
        registerBahr(new BahrInfo(
            "B2", "بحر المديد", "Al-Madīd (L'Étendu)",
            "فَاعِلَاتُنْ فَاعِلُنْ فَاعِلَاتُنْ",
            "لِمَدِيدِ الشِّعْرِ عِنْدِي صِفَاتُ / فَاعِلَاتُنْ فَاعِلُنْ فَاعِلَاتُ",
            "01101 / 01101",
            "يَا لَبَكْرٍ أَنْشِرُوا لِي كُلَيْبًا",
            "يَا لَبَكْرٍ أَيْنَ أَيْنَ الفِرَارُ",
            "المهلهل بن ربيعة (Al-Muhalhil)"
        ));
        registerBahr(new BahrInfo(
            "B3", "بحر البسيط", "Al-Basīṭ (L'Étalé)",
            "مُسْتَفْعِلُنْ فَاعِلُنْ مُسْتَفْعِلُنْ فَاعِلُنْ",
            "إِنَّ البَسِيطَ لَدَيْهِ يُبْسَطُ الأَمَلُ / مُسْتَفْعِلُنْ فَاعِلُنْ مُسْتَفْعِلُنْ فَعِلُ",
            "01101 / 01101",
            "الخَيْلُ وَاللَّيْلُ وَالبَيْدَاءُ تَعْرِفُنِي",
            "وَالسَّيْفُ وَالرُّمْحُ وَالقِرْطَاسُ وَالقَلَمُ",
            "أبو الطيب المتنبي (Al-Mutanabbī)"
        ));
        registerBahr(new BahrInfo(
            "B4", "بحر الوافر", "Al-Wāfir (L'Abondant)",
            "مُفَاعَلَتُنْ مُفَاعَلَتُنْ فَعُولُنْ",
            "بُحُورُ الشِّعْرِ وَافِرُهَا جَمِيلُ / مُفَاعَلَتُنْ مُفَاعَلَتُنْ فَعُولُ",
            "0111011 / 0111011",
            "سَلِي إِنْ جَهِلْتِ النَّاسَ عَنَّا وَعَنْهُمُ",
            "فَلَيْسَ سَوَاءً عَالِمٌ وَجَهُولُ",
            "السموأل (As-Samaw'al)"
        ));
        registerBahr(new BahrInfo(
            "B5", "بحر الكامل", "Al-Kāmil (Le Parfait)",
            "مُتَفَاعِلُنْ مُتَفَاعِلُنْ مُتَفَاعِلُنْ",
            "كَمُلَ الجَمَالُ مِنَ البُحُورِ الكَامِلُ / مُتَفَاعِلُنْ مُتَفَاعِلُنْ مُتَفَاعِلُ",
            "0110111 / 0110111",
            "وَإِذَا صَحَوْتُ فَمَا أُقَصِّرُ عَنْ نَدًى",
            "وَكَمَا عَلِمْتِ شَمَائِلِي وَتَكَرُّمِي",
            "عنترة بن شداد ('Antara ibn Shaddād)"
        ));
        registerBahr(new BahrInfo(
            "B6", "بحر الهزج", "Al-Hazaj (Le Trille)",
            "مَفَاعِيلُنْ مَفَاعِيلُنْ",
            "عَلَى الأَهْزَاجِ تَسْهِيلُ / مَفَاعِيلُنْ مَفَاعِيلُ",
            "0101011 / 0101011",
            "صَفَحْنَا عَنْ بَنِي ذُهْلٍ",
            "وَقُلْنَا القَوْمُ إِخْوَانُ",
            "الفند الزماني (Al-Find az-Zimmānī)"
        ));
        registerBahr(new BahrInfo(
            "B7", "بحر الرجز", "Ar-Rajaz (Le Tremblant / Cadencé)",
            "مُسْتَفْعِلُنْ مُسْتَفْعِلُنْ مُسْتَفْعِلُنْ",
            "فِي أَبْحُرِ الأَرْجَازِ بَحْرٌ يَسْهُلُ / مُسْتَفْعِلُنْ مُسْتَفْعِلُنْ مُسْتَفْعِلُ",
            "0110101 / 0110101",
            "قَلْبٌ يُذِيبُهُ الصَّبَابَةُ وَالجَوَى",
            "وَغِلَالَةٌ رَثَّتْ مِنَ الأَدْوَاءِ",
            "أبو العلاء المعري (Al-Ma'arrī)"
        ));
        registerBahr(new BahrInfo(
            "B8", "بحر الرمل", "Ar-Ramal (Le Tressé / Courant)",
            "فَاعِلَاتُنْ فَاعِلَاتُنْ فَاعِلَاتُنْ",
            "رَمَلُ الأَبْحُرِ تَرْوِيهِ الثِّقَاتُ / فَاعِلَاتُنْ فَاعِلَاتُنْ فَاعِلَاتُ",
            "0101101 / 0101101",
            "جَادَكَ الغَيْثُ إِذَا الغَيْثُ هَمَى",
            "يَا زَمَانَ الوَصْلِ بِالأَنْدَلُسِ",
            "لسان الدين بن الخطيب (Ibn al-Khaṭīb)"
        ));
        registerBahr(new BahrInfo(
            "B9", "بحر السريع", "As-Sarī' (Le Rapide)",
            "مُسْتَفْعِلُنْ مُسْتَفْعِلُنْ فَاعِلُنْ",
            "بَحْرٌ سَرِيعٌ مَا لَهُ سَاحِلُ / مُسْتَفْعِلُنْ مُسْتَفْعِلُنْ فَاعِلُ",
            "1010101 / 1010101",
            "نَاعِمَةُ الأَطْرَافِ مَمْكُورَةٌ",
            "تَسْحَرُ عَيْنَيْ كُلِّ مَنْ يَنْظُرُ",
            "شاهد عروضي كلاسيكي"
        ));
        registerBahr(new BahrInfo(
            "B10", "بحر المنسرح", "Al-Munsariḥ (Le Fluide)",
            "مُسْتَفْعِلُنْ مَفْعُولَاتُ مُسْتَفْعِلُنْ",
            "مُنْسَرِحٌ فِيهِ يُضْرَبُ المَثَلُ / مُسْتَفْعِلُنْ مَفْعُولَاتُ مُفْتَعِلُ",
            "0110101 / 0110101",
            "إِنَّ ابْنَ زَيْدٍ لَازَالَ مُسْتَعْمِلًا",
            "لِلْخَيْرِ يُفْشِي فِي مِصْرِهِ العُرُفَا",
            "الأعشى (Al-A'shā)"
        ));
        registerBahr(new BahrInfo(
            "B11", "بحر الخفيف", "Al-Khafīf (Le Léger)",
            "فَاعِلَاتُنْ مُسْتَفْعِلُنْ فَاعِلَاتُنْ",
            "يَا خَفِيفًا خَفَّتْ بِهِ الحَرَكَاتُ / فَاعِلَاتُنْ مُسْتَفْعِلُنْ فَاعِلَاتُ",
            "0101101 / 0101101",
            "يَا لَيْلَ الصَّبُّ مَتَى غَدُهُ",
            "أَقِيَامُ السَّاعَةِ مَوْعِدُهُ",
            "الحصري القيرواني (Al-Ḥuṣrī al-Qayrawānī)"
        ));
        registerBahr(new BahrInfo(
            "B12", "بحر المضارع", "Al-Muḍāri' (Le Similaire)",
            "مَفَاعِيلُنْ فَاعِلَاتُنْ",
            "تُعَدُّ المُضَارِعَاتُ / مَفَاعِيلُ فَاعِلَاتُ",
            "0101011 / 0101011",
            "دَعَانِي إِلَى سُعَادَا",
            "دَوَاعِي هَوَى سُعَادَا",
            "شاهد عروضي"
        ));
        registerBahr(new BahrInfo(
            "B13", "بحر المقتضب", "Al-Muqtaḍab (Le Concis)",
            "مَفْعُولَاتُ مُسْتَفْعِلُنْ",
            "اقْتَضِبْ كَمَا سَأَلُوا / مَفْعُولَاتُ مُفْتَعِلُ",
            "0110101 / 0110101",
            "أَقْبَلَتْ فَلَاحَ لَهَا",
            "عَارِضٌ كَبَرْقِ دُجَى",
            "شاهد عروضي"
        ));
        registerBahr(new BahrInfo(
            "B14", "بحر المجتث", "Al-Mujtathth (L'Écourté)",
            "مُسْتَفْعِلُنْ فَاعِلَاتُنْ",
            "إِنْ جُثَّتِ الحَرَكَاتُ / مُسْتَفْعِلُنْ فَاعِلَاتُ",
            "0101101 / 0101101",
            "البَطْنُ مِنْهَا خَمِيصٌ",
            "وَالوَجْهُ مِثْلُ الهِلَالِ",
            "شاهد عروضي"
        ));
        registerBahr(new BahrInfo(
            "B15", "بحر المتقارب", "Al-Mutaqārib (Le Rapproché)",
            "فَعُولُنْ فَعُولُنْ فَعُولُنْ فَعُولُنْ",
            "عَنِ المُتَقَارَبِ قَالَ الخَلِيلُ / فَعُولُنْ فَعُولُنْ فَعُولُنْ فَعُولُ",
            "01011 / 01011",
            "إِذَا الشَّعْبُ يَوْمًا أَرَادَ الحَيَاةَ",
            "فَلَا بُدَّ أَنْ يَسْتَجِيبَ القَدَرْ",
            "أبو القاسم الشابي (Abū al-Qāsim ash-Shābbī)"
        ));
        registerBahr(new BahrInfo(
            "B16", "بحر المتدارك", "Al-Mutadārak / Al-Khabab (Le Rattrapé par Al-Akhfash)",
            "فَاعِلُنْ فَاعِلُنْ فَاعِلُنْ فَاعِلُنْ",
            "حَرَكَاتُ المُحْدَثِ تَنْتَقِلُ / فَعِلُنْ فَعِلُنْ فَعِلُنْ فَعِلُ",
            "01101 / 01101",
            "جَاءَنَا عَامِرٌ سَالِمًا صَالِحًا",
            "بَعْدَمَا كَانَ مَا كَانَ مِنْ عَامِرِ",
            "الأخفش الأوسط (Al-Akhfash)"
        ));
    }

    private void registerBahr(BahrInfo info) {
        bahrCatalog.put(info.code, info);
    }

    public List<Map<String, String>> getQuickSuggestions() {
        List<Map<String, String>> suggestions = new ArrayList<>();
        suggestions.add(createSuggestion("📜 Les 16 Mers (البحور الـ 16)", "Quels sont les 16 بحور de la poésie arabe d'Al-Khalil ?"));
        suggestions.add(createSuggestion("🔍 Scander Imru' al-Qais (الطويل)", "قِفَا نَبْكِ مِنْ ذِكْرَى حَبِيبٍ وَمَنْزِلِ / بِسِقْطِ اللِّوَى بَيْنَ الدَّخُولِ فَحَوْمَلِ"));
        suggestions.add(createSuggestion("⚔️ Scander Al-Mutanabbī (البسيط)", "Explique le Bahr Al-Basit et analyse le vers d'Al-Mutanabbi"));
        suggestions.add(createSuggestion("🧮 Fibonacci & Logique Tripolaire", "Quel est le lien entre la suite de Fibonacci, l'interdiction de 00 et le codage tripolaire FiboTri ?"));
        suggestions.add(createSuggestion("⚖️ Les 8 Tafā'īl (التفاعيل الثمانية)", "Quelles sont les 8 Tafā'īl fondamentales, le Sabab et le Watid ?"));
        suggestions.add(createSuggestion("✨ Démo Sandhi (ال الشمسية والقمرية)", "Analyse : كَتَبَ الشَّاعِرُ قَصِيدَةً جَمِيلَةً"));
        return suggestions;
    }

    private Map<String, String> createSuggestion(String label, String prompt) {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("label", label);
        map.put("prompt", prompt);
        return map;
    }

    public Map<String, Object> processMessage(String rawMessage) {
        Map<String, Object> response = new LinkedHashMap<>();
        String msg = rawMessage == null ? "" : rawMessage.trim();

        if (msg.isEmpty()) {
            return buildWelcomeResponse();
        }

        String lower = msg.toLowerCase(Locale.ROOT);

        // 1. Check if the user wants to scan an explicit verse separated by '/', '|', '*', or '—'
        String verseCandidate = extractExplicitVerse(msg);
        if (verseCandidate != null) {
            return buildVerseAnalysisResponse(verseCandidate);
        }

        // 2. Check if the message is predominantly vocalized Arabic text (>= 5 Arabic letters with diacritics)
        int arabicLetters = fiboTriEngineService.countArabicLetters(msg);
        if (arabicLetters >= 4 && containsArabicDiacritics(msg) && !isArabicQuestionKeyword(msg)) {
            return buildVerseAnalysisResponse(msg);
        }

        // 3. Check if user asks about a specific Bahr (B1..B16 or Arabic/French name)
        BahrInfo matchedBahr = matchSpecificBahr(msg, lower);
        if (matchedBahr != null) {
            return buildSpecificBahrResponse(matchedBahr);
        }

        // 4. Check if user asks about Fibonacci / FiboTri / Tripolar / 00 / Sandhi
        if (containsAny(lower, "fibonacci", "fibotri", "tripolaire", "tripolar", "00", "sakinayn",
            "الساكنين", "فيبوناتشي", "ثلاثي", "sandhi", "solaire", "lunaire", "الشمسية", "القمرية")) {
            return buildFiboTriTheoryResponse();
        }

        // 5. Check if user asks about Tafā'īl, Sabab, Watid, Ziḥāfāt, 'Ilal
        if (containsAny(lower, "tafail", "tafa'il", "taf'ila", "تفاعيل", "تفعيلة", "sabab", "watid",
            "سبب", "وتد", "zihaf", "زحاف", "علة", "علل")) {
            return buildTafailTheoryResponse();
        }

        // 6. Check if user asks about the 16 Buhur / Al-Khalil / Overview of meters
        if (containsAny(lower, "16", "seize", "mers", "buhur", "bahrs", "بحور", "بحر", "al-khalil",
            "الخليل", "عروض", "arud", "aroud", "métrique", "metrique")) {
            return buildAllBuhurResponse();
        }

        // 7. Check if user asks about famous poets or poems (Mutanabbi, Imru al-Qais, Antara, Shabi)
        if (containsAny(lower, "mutanabbi", "متنبي", "المتنبي", "imru", "امرؤ القيس", "antara", "عنترة",
            "shabi", "الشابي", "poète", "poete", "شاعر", "قصيدة", "exemple", "شعر")) {
            return buildFamousPoetsResponse(lower);
        }

        // 8. Check if user wants to vocalize a single Arabic word
        if (arabicLetters >= 2 && arabicLetters <= 10) {
            String arabicWord = extractFirstArabicWord(msg);
            if (arabicWord != null && !arabicWord.isEmpty()) {
                return buildWordVocalizationResponse(arabicWord);
            }
        }

        // 9. Default conversational help & overview
        return buildWelcomeResponse();
    }

    private String extractExplicitVerse(String msg) {
        // Strip prefix like "Analyse :" or "Scande :"
        String cleaned = msg.replaceFirst("^(?i)(analyse|scande|scan|تقطيع|حلل)\\s*[:\\-]?\\s*", "").trim();
        if (cleaned.contains("/") || cleaned.contains("|") || cleaned.contains(" * ")) {
            if (fiboTriEngineService.countArabicLetters(cleaned) >= 6) {
                return cleaned;
            }
        }
        return null;
    }

    private boolean containsArabicDiacritics(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '\u064B' && c <= '\u0652') {
                return true;
            }
        }
        return false;
    }

    private boolean isArabicQuestionKeyword(String text) {
        return containsAny(text, "ما هو", "ما هي", "اشرح", "حدثني", "كم عدد", "من هو", "كيف");
    }

    private BahrInfo matchSpecificBahr(String msg, String lower) {
        for (int idx = 16; idx >= 1; idx--) {
            String code = "b" + idx;
            if (lower.matches(".*\\b" + code + "\\b.*")) {
                return bahrCatalog.get("B" + idx);
            }
        }
        if (containsAny(lower, "tawil", "طويل", "الطويل")) return bahrCatalog.get("B1");
        if (containsAny(lower, "madid", "مديد", "المديد")) return bahrCatalog.get("B2");
        if (containsAny(lower, "basit", "بسيط", "البسيط")) return bahrCatalog.get("B3");
        if (containsAny(lower, "wafir", "وافر", "الوافر")) return bahrCatalog.get("B4");
        if (containsAny(lower, "kamil", "كامل", "الكامل")) return bahrCatalog.get("B5");
        if (containsAny(lower, "hazaj", "هزج", "الهزج")) return bahrCatalog.get("B6");
        if (containsAny(lower, "rajaz", "رجز", "الرجز")) return bahrCatalog.get("B7");
        if (containsAny(lower, "ramal", "رمل", "الرمل")) return bahrCatalog.get("B8");
        if (containsAny(lower, "sari", "سريع", "السريع")) return bahrCatalog.get("B9");
        if (containsAny(lower, "munsarih", "منسرح", "المنسرح")) return bahrCatalog.get("B10");
        if (containsAny(lower, "khafif", "خفيف", "الخفيف")) return bahrCatalog.get("B11");
        if (containsAny(lower, "mudari", "مضارع", "المضارع")) return bahrCatalog.get("B12");
        if (containsAny(lower, "muqtadab", "مقتضب", "المقتضب")) return bahrCatalog.get("B13");
        if (containsAny(lower, "mujtathth", "مجتث", "المجتث")) return bahrCatalog.get("B14");
        if (containsAny(lower, "mutaqarib", "متقارب", "المتقارب")) return bahrCatalog.get("B15");
        if (containsAny(lower, "mutadarak", "khabab", "متدارك", "المتدارك", "الخبب")) return bahrCatalog.get("B16");
        return null;
    }

    private Map<String, Object> buildVerseAnalysisResponse(String text) {
        Map<String, Object> res = new LinkedHashMap<>();
        String cleaned = text.replaceFirst("^(?i)(analyse|scande|scan|تقطيع|حلل)\\s*[:\\-]?\\s*", "").trim();
        String[] parts = cleaned.split("\\s*[/|*—]\\s*", 2);

        String sadr = parts[0].trim();
        String ajuz = parts.length > 1 ? parts[1].trim() : "";

        Map<String, Object> sadrRes = fiboTriEngineService.encodeAndProjectHemistich(sadr, true);
        String sadrRhythm = String.valueOf(sadrRes.getOrDefault("valeurRhythmRtl", ""));
        boolean sadrValid = Boolean.TRUE.equals(sadrRes.get("isFibonacciValid"));

        Map<String, Object> analysisCard = new LinkedHashMap<>();
        analysisCard.put("sadrText", sadr);
        analysisCard.put("sadrRhythmRtl", sadrRhythm);
        analysisCard.put("sadrTripolar", sadrRes.get("tripolarCodes"));
        analysisCard.put("sadrValid", sadrValid);

        List<String> matchedCodes;
        if (!ajuz.isEmpty()) {
            Map<String, Object> ajuzRes = fiboTriEngineService.encodeAndProjectHemistich(ajuz, true);
            String ajuzRhythm = String.valueOf(ajuzRes.getOrDefault("valeurRhythmRtl", ""));
            boolean ajuzValid = Boolean.TRUE.equals(ajuzRes.get("isFibonacciValid"));

            analysisCard.put("type", "bayt");
            analysisCard.put("ajuzText", ajuz);
            analysisCard.put("ajuzRhythmRtl", ajuzRhythm);
            analysisCard.put("ajuzTripolar", ajuzRes.get("tripolarCodes"));
            analysisCard.put("ajuzValid", ajuzValid);
            analysisCard.put("fibonacciValid", sadrValid && ajuzValid);

            BahrBaitSearchCriteria criteria = new BahrBaitSearchCriteria();
            criteria.setPartie1(sadrRhythm);
            criteria.setPartie2(ajuzRhythm);
            matchedCodes = bahrCombineService.searchByKeyBahr(criteria);
        } else {
            analysisCard.put("type", "hemistich");
            analysisCard.put("fibonacciValid", sadrValid);
            matchedCodes = bahrCombineService.searchByBait(sadrRhythm);
        }

        List<Map<String, Object>> matchedBahrDetails = new ArrayList<>();
        List<String> bahrLabels = new ArrayList<>();
        for (String code : matchedCodes) {
            BahrInfo info = bahrCatalog.get(code);
            if (info != null) {
                matchedBahrDetails.add(info.toMap());
                bahrLabels.add(info.code + " — " + info.nameAr + " (" + info.nameFr + ")");
            } else {
                bahrLabels.add(code);
            }
        }
        analysisCard.put("matchedCodes", matchedCodes);
        analysisCard.put("matchedBahrDetails", matchedBahrDetails);

        StringBuilder reply = new StringBuilder();
        reply.append("🔎 **Analyse Prosodique & Neuro-Symbolique FiboTri-Tachkil**\n\n");
        reply.append("• **Ṣadr (الصدر)** : `").append(sadr).append("`\n");
        reply.append("  ↳ Signature binaire RTL : `").append(sadrRhythm).append("`\n");
        reply.append("  ↳ Codes tripolaires $\\mathcal{V}$ : `").append(sadrRes.get("tripolarCodes")).append("`\n");

        if (!ajuz.isEmpty()) {
            reply.append("• **'Ajuz (العجز)** : `").append(ajuz).append("`\n");
            reply.append("  ↳ Signature binaire RTL : `").append(analysisCard.get("ajuzRhythmRtl")).append("`\n");
            reply.append("  ↳ Codes tripolaires $\\mathcal{V}$ : `").append(analysisCard.get("ajuzTripolar")).append("`\n");
        }

        boolean allValid = Boolean.TRUE.equals(analysisCard.get("fibonacciValid"));
        reply.append("• **Automate de Fibonacci (absence de `00`)** : ")
             .append(allValid ? "✅ **Valide** (aucune rencontre de deux quiescentes *iltiqā' al-sākinayn*)" : "⚠️ **Motif `00` détecté** (vérifiez la vocalisation *Tachkîl* des lettres)")
             .append("\n");

        if (!bahrLabels.isEmpty()) {
            reply.append("• **Mer poétique identifiée (البحر الشعري)** : 🎯 **")
                 .append(String.join(" | ", bahrLabels)).append("**\n");
            BahrInfo primary = bahrCatalog.get(matchedCodes.get(0));
            if (primary != null) {
                reply.append("  ↳ *Tafā'īl* de référence : `").append(primary.tafailAr).append("`\n");
                reply.append("  ↳ *Miftāḥ al-Baḥr* : « ").append(primary.miftahAr).append(" »");
            }
        } else {
            reply.append("• **Recherche Metarab** : Signature prosodique encodée avec succès (pour identifier le *Baḥr* exact dans `bahr_combine_bis`, assurez-vous de saisir un vers complet entièrement vocalisé *Ṣadr / 'Ajuz*).");
        }

        res.put("intent", "VERSE_ANALYSIS");
        res.put("reply", reply.toString());
        res.put("analysis", analysisCard);
        res.put("suggestions", Arrays.asList(
            "Explique le Bahr At-Tawil (B1)",
            "Explique le Bahr Al-Kamil (B5)",
            "Quels sont les 16 بحور de la poésie arabe ?"
        ));
        return res;
    }

    private Map<String, Object> buildSpecificBahrResponse(BahrInfo info) {
        Map<String, Object> res = new LinkedHashMap<>();
        StringBuilder sb = new StringBuilder();
        sb.append("🌊 **").append(info.code).append(" — ").append(info.nameAr).append(" (").append(info.nameFr).append(")**\n\n");
        sb.append("• **Pieds métriques (*Tafā'īl*)** :\n  `").append(info.tafailAr).append("`\n");
        sb.append("• **Clé mnémotechnique (*Miftāḥ al-Baḥr* de Ṣafī ad-Dīn al-Ḥillī)** :\n  « ").append(info.miftahAr).append(" »\n");
        sb.append("• **Signature binaire de référence** : `").append(info.signatureRef).append("`\n");
        sb.append("• **Chef-d'œuvre classique (**").append(info.poet).append("**)** :\n");
        sb.append("  « ").append(info.exampleSadr).append("  /  ").append(info.exampleAjuz).append(" »\n\n");
        sb.append("💡 *Cliquez sur le bouton ci-dessous pour analyser ce vers en direct avec FiboTri-Tachkil !*");

        Map<String, Object> bahrCard = info.toMap();
        res.put("intent", "BAHR_DETAIL");
        res.put("reply", sb.toString());
        res.put("bahrDetail", bahrCard);
        res.put("suggestions", Arrays.asList(
            info.exampleSadr + " / " + info.exampleAjuz,
            "Quels sont les 16 بحور de la poésie arabe ?",
            "Quelles sont les 8 Tafā'īl fondamentales ?"
        ));
        return res;
    }

    private Map<String, Object> buildAllBuhurResponse() {
        Map<String, Object> res = new LinkedHashMap<>();
        StringBuilder sb = new StringBuilder();
        sb.append("📜 **Les 16 Mers Poétiques Arabes (*Al-Buḥūr ash-Shi'riyya* — بحور الشعر الستة عشر)**\n\n");
        sb.append("Codifiées au VIIIe siècle par **Al-Khalīl ibn Aḥmad al-Farāhīdī** (15 mers) et complétées par **Al-Akhfash al-Awsaṭ** (16e mer, *Al-Mutadārak*), la base **Metarabia** en répertorie **93 déclinaisons** et **590 410 combinaisons rythmiques** :\n\n");
        for (BahrInfo b : bahrCatalog.values()) {
            sb.append("• **").append(b.code).append(" — ").append(b.nameAr).append("** (*").append(b.nameFr).append("*) : `").append(b.tafailAr).append("`\n");
        }
        sb.append("\n💬 *Demandez-moi les détails d'une mer (ex: « Explique le Bahr Al-Kamil » ou « بحر الطويل ») pour voir sa clé et un vers célèbre !*");

        res.put("intent", "LIST_BUHUR");
        res.put("reply", sb.toString());
        res.put("suggestions", Arrays.asList(
            "Explique le Bahr At-Tawil (B1)",
            "Explique le Bahr Al-Basit (B3)",
            "Explique le Bahr Al-Kamil (B5)",
            "Explique le Bahr Al-Wafir (B4)",
            "Explique le Bahr Al-Mutaqarib (B15)"
        ));
        return res;
    }

    private Map<String, Object> buildTafailTheoryResponse() {
        Map<String, Object> res = new LinkedHashMap<>();
        String reply = "⚖️ **Les Unités Prosodiques (*Al-Asbāb wa-l-Awtād*) et les 8 *Tafā'īl* Fondamentales**\n\n"
            + "Dans la science d'*Al-'Arūḍ* (علم العروض), chaque pied métrique (*Taf'īla*) est construit à partir de briques élémentaires codées en binaire de droite à gauche (RTL, `1` = *mutaḥarrik* vocalisé, `0` = *sākin* quiescent) :\n"
            + "1. **Sabab Khafīf (سبب خفيف)** : 1 lettre vocalisée suivie d'1 quiescente (`01`, ex: `لَمْ`).\n"
            + "2. **Sabab Thaqīl (سبب ثقيل)** : 2 lettres vocalisées consécutives (`11`, ex: `لَكَ`).\n"
            + "3. **Watid Majmū' (وتد مجموع)** : 2 lettres vocalisées suivies d'1 quiescente (`011`, ex: `عَلَى`).\n"
            + "4. **Watid Mafrūq (وتد مفروق)** : 2 vocalisées séparées par 1 quiescente (`101`, ex: `قَالَ`).\n\n"
            + "**Les 8 *Tafā'īl* mères (*Al-Uṣūl ath-Thamāniya*)** :\n"
            + "• **T1 — `فَعُولُنْ` (*Fa'ūlun*)** : `01011` (Watid Majmū' + Sabab Khafīf)\n"
            + "• **T2 — `مَفَاعِيلُنْ` (*Mafā'īlun*)** : `0101011` (Watid Majmū' + 2 Asbāb Khafīfa)\n"
            + "• **T3 — `مُفَاعَلَتُنْ` (*Mufā'alatun*)** : `0111011` (Watid Majmū' + Sabab Thaqīl + Sabab Khafīf)\n"
            + "• **T4 — `فَاعِلُنْ` (*Fā'ilun*)** : `01101` (Sabab Khafīf + Watid Majmū')\n"
            + "• **T5 — `فَاعِلَاتُنْ` (*Fā'ilātun*)** : `0101101` (Sabab Khafīf + Watid Majmū' + Sabab Khafīf)\n"
            + "• **T6 — `مُسْتَفْعِلُنْ` (*Mustaf'ilun*)** : `0110101` (2 Asbāb Khafīfa + Watid Majmū')\n"
            + "• **T7 — `مُتَفَاعِلُنْ` (*Mutafā'ilun*)** : `0110111` (Sabab Thaqīl + Sabab Khafīf + Watid Majmū')\n"
            + "• **T8 — `مَفْعُولَاتُ` (*Maf'ūlātu*)** : `1010101` (2 Asbāb Khafīfa + Watid Mafrūq)\n\n"
            + "La base **Metarabia** stocke **47 variantes** issues des **28 transformations (*Ziḥāfāt* et *'Ilal*)**.";

        res.put("intent", "TAFAIL_THEORY");
        res.put("reply", reply);
        res.put("suggestions", Arrays.asList(
            "Quel est le lien entre la suite de Fibonacci et la poésie arabe ?",
            "Quels sont les 16 بحور de la poésie arabe ?",
            "قِفَا نَبْكِ مِنْ ذِكْرَى حَبِيبٍ وَمَنْزِلِ / بِسِقْطِ اللِّوَى بَيْنَ الدَّخُولِ فَحَوْمَلِ"
        ));
        return res;
    }

    private Map<String, Object> buildFiboTriTheoryResponse() {
        Map<String, Object> res = new LinkedHashMap<>();
        String reply = "🧮 **Architecture Neuro-Symbolique *FiboTri-Tachkil* : Mots de Fibonacci & Logique Tripolaire**\n\n"
            + "La plateforme **Metarabia** unifie deux théorèmes fondamentaux :\n\n"
            + "1. **Isomorphisme de Fibonacci (Article 1 — *Benkoudad, Azizi & El Amrani, 2021*)** :\n"
            + "   • En phonotactique arabe, tout mot commence par une consonne vocalisée (`1`) et interdit la rencontre de deux consonnes quiescentes consécutives (*iltiqā' al-sākinayn* : motif `00` interdit).\n"
            + "   • Par conséquent, le nombre de rythmes prosodiques valides de longueur binaire $l$ suit exactement la **suite de Fibonacci** $F_{l+1}$ (décomposables sur les 4 briques élémentaires `b='1'`, `c='01'`, `d='10'`, `e='010'`).\n\n"
            + "2. **Logique Modale Tripolaire & Morphisme $\\pi$ (Article 2 — *Kharbach, Benkoudad & Kaddari, 2026*)** :\n"
            + "   • Chaque état vocalisé `1` est raffiné selon ses 3 pôles vocaliques arabes sur $\\mathcal{V} = \\{0, 1, 2, 3, \\varphi\\}$ :\n"
            + "     - `0` : *Sukūn / Madd* (`ْ`)\n"
            + "     - `1` : *Fatḥa* (`َ`), `2` : *Kasra* (`ِ`), `3` : *Ḍamma* (`ُ`)\n"
            + "     - `$\\varphi$` : Lettre élidée ou assimilée en liaison (*Sandhi* : *Hamzat al-Waṣl* et *Lām Shamsiyya*).\n"
            + "   • La projection surjective $\\pi(0)=0,\\; \\pi(1)=\\pi(2)=\\pi(3)=1$ projette la séquence modale tripolaire directement vers la signature `valeur_rhythm` de **Metarab** !";

        res.put("intent", "FIBOTRI_THEORY");
        res.put("reply", reply);
        res.put("suggestions", Arrays.asList(
            "Analyse : كَتَبَ الشَّاعِرُ قَصِيدَةً جَمِيلَةً",
            "قِفَا نَبْكِ مِنْ ذِكْرَى حَبِيبٍ وَمَنْزِلِ / بِسِقْطِ اللِّوَى بَيْنَ الدَّخُولِ فَحَوْمَلِ",
            "Quelles sont les 8 Tafā'īl fondamentales ?"
        ));
        return res;
    }

    private Map<String, Object> buildFamousPoetsResponse(String lower) {
        if (containsAny(lower, "mutanabbi", "متنبي", "المتنبي")) {
            return buildSpecificBahrResponse(bahrCatalog.get("B3"));
        }
        if (containsAny(lower, "antara", "عنترة")) {
            return buildSpecificBahrResponse(bahrCatalog.get("B5"));
        }
        if (containsAny(lower, "shabi", "الشابي")) {
            return buildSpecificBahrResponse(bahrCatalog.get("B15"));
        }
        return buildSpecificBahrResponse(bahrCatalog.get("B1"));
    }

    private Map<String, Object> buildWordVocalizationResponse(String word) {
        Map<String, Object> res = new LinkedHashMap<>();
        List<String> suggestions = fiboTriEngineService.analyzeWordSuggestions(word);
        Map<String, Object> proj = fiboTriEngineService.encodeAndProjectHemistich(word, false);

        StringBuilder sb = new StringBuilder();
        sb.append("🔤 **Analyse Morpho-Prosodique du mot « ").append(word).append(" »**\n\n");
        sb.append("• **Nombre de lettres arabes** : `").append(proj.get("letterCount")).append("`\n");
        sb.append("• **Variantes de déclinaison finale (*I'rāb*)** :\n");
        String[] labels = new String[] { "Marfū' (مرفوع بالضمة)", "Manṣūb (منصوب بالفتحة)", "Majrūr (مجرور بالكسرة)", "Majzūm / Mawqūf (ساكن)" };
        for (int i = 0; i < suggestions.size() && i < labels.length; i++) {
            sb.append("  ").append(i + 1).append(". `").append(suggestions.get(i)).append("` — *").append(labels[i]).append("*\n");
        }
        if (containsArabicDiacritics(word)) {
            sb.append("• **Signature binaire RTL** : `").append(proj.get("valeurRhythmRtl")).append("` (Fibonacci valide : ")
              .append(Boolean.TRUE.equals(proj.get("isFibonacciValid")) ? "✅ Oui" : "⚠️ Non").append(")");
        } else {
            sb.append("\n💡 *Astuce : saisissez un hémistiche ou un vers complet avec ses voyelles (Tachkîl) séparé par `/` pour obtenir son découpage prosodique et identifier son Baḥr !*");
        }

        res.put("intent", "WORD_VOCALIZE");
        res.put("reply", sb.toString());
        res.put("wordSuggestions", suggestions);
        res.put("suggestions", Arrays.asList(
            "قِفَا نَبْكِ مِنْ ذِكْرَى حَبِيبٍ وَمَنْزِلِ / بِسِقْطِ اللِّوَى بَيْنَ الدَّخُولِ فَحَوْمَلِ",
            "Quels sont les 16 بحور de la poésie arabe ?"
        ));
        return res;
    }

    private Map<String, Object> buildWelcomeResponse() {
        Map<String, Object> res = new LinkedHashMap<>();
        String reply = "👋 **Bienvenue ! مَرْحَبًا بِكُمْ — Je suis *Al-Khalīl AI*, l'assistant conversationnel de Metarabia dédié à la Poésie Arabe (*'Ilm al-'Arūḍ*).**\n\n"
            + "Voici ce que je peux faire pour vous en français ou en arabe :\n"
            + "1. 🔍 **Scander et identifier la mer (*Baḥr*) d'un vers arabe** : envoyez un vers vocalisé sous la forme `الصدر / العجز` (ex: *قِفَا نَبْكِ... / بِسِقْطِ اللِّوَى...*).\n"
            + "2. 📜 **Explorer les 16 Mers poétiques (*Buḥūr* `B1..B16`)** : demandez *« Explique le Bahr At-Tawil »*, *« بحر الكامل »*, *« البسيط »*, etc.\n"
            + "3. ⚖️ **Comprendre les 8 *Tafā'īl*, le *Sabab* et le *Watid***.\n"
            + "4. 🧮 **Découvrir la théorie *FiboTri-Tachkil*** (mots de Fibonacci, automate interdisant `00` et logique modale tripolaire).\n\n"
            + "👇 *Cliquez sur l'une des suggestions ci-dessous ou posez votre question !*";

        res.put("intent", "WELCOME_HELP");
        res.put("reply", reply);
        res.put("suggestions", Arrays.asList(
            "Quels sont les 16 بحور de la poésie arabe d'Al-Khalil ?",
            "قِفَا نَبْكِ مِنْ ذِكْرَى حَبِيبٍ وَمَنْزِلِ / بِسِقْطِ اللِّوَى بَيْنَ الدَّخُولِ فَحَوْمَلِ",
            "Explique le Bahr Al-Basit et analyse le vers d'Al-Mutanabbi",
            "Quel est le lien entre la suite de Fibonacci et la poésie arabe ?",
            "Quelles sont les 8 Tafā'īl fondamentales ?"
        ));
        return res;
    }

    private String extractFirstArabicWord(String text) {
        String[] tokens = text.split("\\s+");
        for (String tok : tokens) {
            if (fiboTriEngineService.countArabicLetters(tok) >= 2) {
                return tok;
            }
        }
        return null;
    }

    private boolean containsAny(String haystack, String... needles) {
        for (String n : needles) {
            if (haystack.contains(n)) {
                return true;
            }
        }
        return false;
    }
}
