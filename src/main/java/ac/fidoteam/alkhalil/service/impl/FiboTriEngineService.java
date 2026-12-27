package ac.fidoteam.alkhalil.service.impl;

import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service Neuro-Symbolique Hybride FiboTri-Tachkil intégré dans Metarab (MySQL Edition).
 *
 * Implémente :
 *  - La borne stricte N_max = 200 lettres arabes par séquence ;
 *  - L'encodage modal tripolaire V = {0, 1, 2, 3, φ} (14 classes M_1..M_14, Article 2) ;
 *  - La projection surjective π : M -> B vers les 4 briques binaires de Fibonacci
 *    b='1', c='01', d='10', e='010' (Article 1 & Article 2, Éq. 18) ;
 *  - Le transducteur contextuel Sandhi (Table 12 & Éq. 20) avec distinction exacte
 *    des 14 lettres solaires (الشمسية) et 14 lettres lunaires (القمرية) ;
 *  - La validation formelle par l'Automate Minimal d'Al-Khalīl à 3 états (q0, q1, q2)
 *    interdisant l'iltiqā' as-sākinayn ('00').
 */
@Service
public class FiboTriEngineService {

    public static final int MAX_LETTERS = 200;

    private static final Set<Character> SOLAR_LETTERS = new HashSet<>(Arrays.asList(
        'ت', 'ث', 'د', 'ذ', 'ر', 'ز', 'س', 'ش', 'ص', 'ض', 'ط', 'ظ', 'ل', 'ن'
    ));

    private static final Set<Character> ARABIC_LETTERS = new HashSet<>(Arrays.asList(
        'ء', 'أ', 'إ', 'آ', 'ؤ', 'ئ', 'ا', 'ب', 'ة', 'ت', 'ث', 'ج', 'ح', 'خ',
        'د', 'ذ', 'ر', 'ز', 'س', 'ش', 'ص', 'ض', 'ط', 'ظ', 'ع', 'غ', 'ف', 'ق',
        'ك', 'ل', 'م', 'ن', 'ه', 'و', 'ى', 'ي'
    ));

    /**
     * Compte le nombre de lettres arabes (hors signes diacritiques et espaces).
     */
    public int countArabicLetters(String text) {
        if (text == null) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (ARABIC_LETTERS.contains(text.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    /**
     * Encode un texte ou hémistiche arabe vocalisé en séquence modale tripolaire M
     * et projette via π vers la signature binaire RTL `valeur_rhythm` de Metarab.
     */
    public Map<String, Object> encodeAndProjectHemistich(String text, boolean ishbaaHemistichEnd) {
        Map<String, Object> response = new LinkedHashMap<>();
        if (text == null || text.trim().isEmpty()) {
            response.put("letterCount", 0);
            response.put("valeurRhythmRtl", "");
            response.put("tripolarCodes", Collections.emptyList());
            response.put("isFibonacciValid", true);
            return response;
        }

        List<String> tripolarCodes = new ArrayList<>();
        StringBuilder rtlBinary = new StringBuilder();
        int letterCount = 0;

        String trimmed = text.trim();
        int len = trimmed.length();
        int i = 0;
        boolean atWordStart = true;
        boolean forceNextShadda = false;

        while (i < len) {
            char ch = trimmed.charAt(i);
            if (ch == ' ') {
                atWordStart = true;
                i++;
                continue;
            }
            if (!ARABIC_LETTERS.contains(ch)) {
                i++;
                continue;
            }

            // Détection de l'article défini "ال" en début de mot (Transducteur Sandhi, Table 12 & Éq. 20)
            if (atWordStart && ch == 'ا') {
                int afterAlif = i + 1;
                while (afterAlif < len && !ARABIC_LETTERS.contains(trimmed.charAt(afterAlif)) && trimmed.charAt(afterAlif) != ' ') {
                    afterAlif++;
                }
                if (afterAlif < len && trimmed.charAt(afterAlif) == 'ل') {
                    int afterLam = afterAlif + 1;
                    while (afterLam < len && !ARABIC_LETTERS.contains(trimmed.charAt(afterLam)) && trimmed.charAt(afterLam) != ' ') {
                        afterLam++;
                    }
                    if (afterLam < len && ARABIC_LETTERS.contains(trimmed.charAt(afterLam))) {
                        char targetLetter = trimmed.charAt(afterLam);
                        boolean isSolar = SOLAR_LETTERS.contains(targetLetter);
                        letterCount += 2; // 'ا' et 'ل'
                        if (rtlBinary.length() == 0) {
                            // Début d'hémistiche : Hamzat al-Waṣl vocalisée ('1')
                            tripolarCodes.add("1");
                            rtlBinary.insert(0, "1");
                        } else {
                            // Milieu d'hémistiche (Waṣl) : élision de Hamzat al-Waṣl ('φ')
                            tripolarCodes.add("φ");
                            // Abrègement prosodique d'une voyelle longue finale précédente devant 'ال'
                            if (rtlBinary.charAt(0) == '0') {
                                rtlBinary.deleteCharAt(0);
                            }
                        }
                        if (isSolar) {
                            // Assimilation solaire (Idghām Shamsī) : 'ل' assimilé ('φ') et gémination de la solaire
                            tripolarCodes.add("φ");
                            forceNextShadda = true;
                        } else {
                            // Lettre lunaire (Iẓhār Qamarī) : 'ل' quiescent ('0')
                            tripolarCodes.add("0");
                            rtlBinary.insert(0, "0");
                        }
                        atWordStart = false;
                        i = afterLam;
                        continue;
                    }
                }
            }

            letterCount++;
            atWordStart = false;
            boolean hasShadda = forceNextShadda;
            forceNextShadda = false;
            int vowelPole = 0; // 0=sukun, 1=fatha, 2=kasra, 3=damma
            boolean isTanwin = false;

            int j = i + 1;
            while (j < len && !ARABIC_LETTERS.contains(trimmed.charAt(j)) && trimmed.charAt(j) != ' ') {
                char d = trimmed.charAt(j);
                if (d == '\u0651') {
                    hasShadda = true;
                } else if (d == '\u064E') {
                    vowelPole = 1;
                } else if (d == '\u0650') {
                    vowelPole = 2;
                } else if (d == '\u064F') {
                    vowelPole = 3;
                } else if (d == '\u064B') {
                    vowelPole = 1;
                    isTanwin = true;
                } else if (d == '\u064D') {
                    vowelPole = 2;
                    isTanwin = true;
                } else if (d == '\u064C') {
                    vowelPole = 3;
                    isTanwin = true;
                } else if (d == '\u0652') {
                    vowelPole = 0;
                }
                j++;
            }

            String triCode;
            String binRtl;
            if (hasShadda) {
                if (isTanwin) {
                    triCode = "0" + vowelPole + "0";
                    binRtl = "010";
                } else {
                    int v = vowelPole == 0 ? 1 : vowelPole;
                    triCode = "0" + v;
                    binRtl = "10";
                }
            } else if (isTanwin) {
                triCode = vowelPole + "0";
                binRtl = "01";
            } else if (vowelPole > 0) {
                triCode = String.valueOf(vowelPole);
                binRtl = "1";
            } else {
                triCode = "0";
                binRtl = "0";
            }

            tripolarCodes.add(triCode);
            rtlBinary.insert(0, binRtl);
            i = j;
        }

        // Saturation prosodique de fin d'hémistiche (Ishbā' al-'Arūḍ wa-l-Ḍarb)
        if (ishbaaHemistichEnd && rtlBinary.length() > 0 && rtlBinary.charAt(0) == '1') {
            rtlBinary.insert(0, '0');
        }

        String rhythmStr = rtlBinary.toString();
        boolean fiboValid = !rhythmStr.contains("00") && (rhythmStr.isEmpty() || !rhythmStr.endsWith("0"));

        response.put("letterCount", letterCount);
        response.put("maxLetters", MAX_LETTERS);
        response.put("withinBound200", letterCount <= MAX_LETTERS);
        response.put("tripolarCodes", tripolarCodes);
        response.put("valeurRhythmRtl", rhythmStr);
        response.put("isFibonacciValid", fiboValid);
        response.put("solarLettersCount", SOLAR_LETTERS.size());
        return response;
    }

    /**
     * Génère les suggestions morpho-prosodiques vocalisées d'un mot arabe
     * selon les 4 déclinaisons finales (Marfū', Manṣūb, Majrūr, Sukūn).
     */
    public List<String> analyzeWordSuggestions(String mot) {
        if (mot == null || mot.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String clean = mot.trim().split("\\s+")[0];
        StringBuilder bare = new StringBuilder();
        for (int i = 0; i < clean.length(); i++) {
            char c = clean.charAt(i);
            if (ARABIC_LETTERS.contains(c)) {
                bare.append(c);
            }
        }
        String stem = bare.length() > 0 ? bare.toString() : clean;
        char[] endings = new char[] { '\u064F', '\u064E', '\u0650', '\u0652' };
        List<String> suggestions = new ArrayList<>();
        for (char end : endings) {
            suggestions.add(stem + end);
        }
        return suggestions;
    }
}
