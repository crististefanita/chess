package ro.atf.chess.release.rag;

import java.util.List;

/** Edition text for RAG. Paths and executable identifiers belong to the shared catalog. */
final class RagEditionText {
    static final String REQUIRE_ARGS = "Utilizare: ";
    static final String WRITE_ERROR = "Ieșirea RAG nu a putut fi scrisă în UTF-8";
    static final String MISSING_ANCHOR = "Lipsește ancora citării: ";
    static final String PRIMARY_MATRIX_PROBE = "**Probă principală** ";
    static final String MISSING_MATRIX_PROBE = "Se așteaptă o singură probă principală în matrice: ";
    static final String MULTIPLE_MATRIX_PROBES = "Mai multe probe principale în matrice: ";
    static final String INVALID_PRIMARY_LINK = "Se așteaptă un link Java cu numele probei principale: ";
    static final String INVALID_PROBE_TARGET = "Destinație invalidă pentru probă: ";
    static final String INVALID_PROBE_FILE = "Fișier de probă invalid: ";
    static final String MISSING_DECLARATION_ANCHOR = "Lipsește ancora metodei Java: ";
    static final String INVALID_DECLARATION_PROBE = "Declarație invalidă pentru probă: ";
    static final String MISSING_WORKFLOW = "Lipsește ancora fluxului de release";
    static final String ADVISORY = "Calificarea și publicarea au starea NOT_RUN.";
    static final String DOC_PAIR = "main EN / main_RO RO. Vezi %s (Documentație bilingvă).";
    static final String PAIR_COMMAND = "  Rulează %s pentru cele două revizii candidate, apoi verifică fidelitatea traducerii.";
    static final String NO_MATCH = "Revizuiește căile modificate împreună cu responsabilul release-ului.";
    static final String VERIFY = "Verifică";

    private RagEditionText() { }

    record Wording(String heading, String template, String alternateHeading) {
        Wording(String heading, String template) {
            this(heading, template, null);
        }

        String headingIn(List<String> lines) {
            return lines.contains(heading) || alternateHeading == null ? heading : alternateHeading;
        }
    }

    static Wording wording(RagRouteCatalog.Topic topic) {
        return switch (topic) {
            case HARD_PRIORITIES -> new Wording(
                    "## Current priorities",
                    "{}: selectorul runtime, prioritatea curentă pentru forța de joc și responsabilul pentru analiza independentă",
                    "## Priorități curente");
            case HARD_COMPONENTS -> new Wording(
                    "## Components before large campaigns",
                    "{}, {}, {}. Paritate Basic/Advanced la mutare, adâncime și noduri. Transfer pe familii excluse din reglaj",
                    "## Componente înaintea campaniilor mari");
            case HARD_ELO -> new Wording(
                    "## Paired games and Elo",
                    "{}, {}, {}. Jocuri pereche, interval de 95%, sensibilitate la partidele neterminate și p95. Delta Elo rămâne {} până la partide jucate",
                    "## Partide pereche și Elo");
            case MAVEN_REPOSITORY -> new Wording(
                    "## Build și comenzi",
                    "{} și inițializare Maven izolată cu un cititor activ al cache-ului");
            case NODE_RECEIPTS -> new Wording(
                    "## API-ul public de audit",
                    "{} pentru datele TAP originale, {} și {} pentru recepțiile rulărilor");
            case RAG_CLI -> new Wording(
                    "## Build și comenzi",
                    "{}: ieșire Unicode verificată separat în JVM și PowerShell, stderr și cazuri negative cu intrări invalide");
            case RAG_EVIDENCE -> new Wording(
                    "## Dovezi consultative",
                    "{}, {}, {}, {}, {} și {}");
            case PAIRED_CONTENT -> new Wording(
                    "## Dovezi consultative",
                    "{} și {}: cazuri negative pe conținut și perechea Git imuabilă");
            case PAGES_DEPLOY -> new Wording(
                    "## Publicarea linkului",
                    "{}: upload exact și diagnostic sigur la eșec, timeout și anulare");
            case RAG_CATALOG -> new Wording(
                    "## Autoritatea Hard și RAG",
                    "{}, {} și {}");
            case CHROME -> new Wording(
                    "## Antet și navigare comune",
                    "{}, {} și {}");
            case GEOMETRY -> new Wording(
                    "### Geometria comună a tablei",
                    "{}, {}, {}, {}. Profil compact RO/EN la 130% pe Android și în MCP");
            case WEB_MENUS -> new Wording(
                    "### Paritatea meniurilor și indiciilor",
                    "{}, {} și verificare în MCP pe profil compact RO/EN la 130%");
            case WEB_TEST_PACKAGES -> new Wording(
                    "### Pachete funcționale",
                    "{} verifică responsabilitățile și căile Node executabile");
            case WEB_STOCKFISH -> new Wording(
                    "## Verificare",
                    "{}, {} cu WASM-ul fixat și verificare separată a randării în Browser MCP");
            case NATIVE_STOCKFISH -> new Wording(
                    "### Rafale UCI native lângă mat",
                    "{}, {}, {} și analiza nativă semnată prin {}");
            case HINT_PRESENTATION -> new Wording(
                    "### Paritatea meniurilor și indiciilor",
                    "{}, {}, {} și verificare Android pe profil compact RO/EN la 130%");
            case ENGINE -> new Wording(
                    "## Motor și proiecție",
                    "{} și {}");
            case AI -> new Wording(
                    "### Control la fiecare schimbare",
                    "{}, {} și {}: Stockfish și liga offline");
            case ADAPTIVE -> new Wording(
                    "### Buget adaptiv Hard",
                    "{}, {}, {} și {}");
            case MATCH_HINTS -> new Wording(
                    "## Partidă și istoric",
                    "{}, {}, {}, {} și {}");
            case FORCING_REPLAY -> new Wording("### Regula forcing comună pentru Hint și Game Review", "{}");
            case DECLARED_PUZZLES -> new Wording(
                    "### Rezolvarea quest-urilor cu obiectiv declarat",
                    "{} și {}");
            case TACTICAL_HOLDOUT -> new Wording(
                    "## Antrenament tactic și lot de verificare",
                    "{}, {} și {}");
            case MATCH_HISTORY -> new Wording(
                    "## Partidă și istoric",
                    "{} și {}");
            case MATE_THREE -> new Wording(
                    "## Mat în trei mutări",
                    "{} și {}");
            case MATE_TWO -> new Wording(
                    "## Mat în două mutări",
                    "{} și {}");
            case PUZZLE_CHAPTERS -> new Wording(
                    "## Configurarea capitolelor",
                    "{} și {}");
            case TRAINING -> new Wording(
                    "## Antrenament tactic și lot de verificare",
                    "{} și {}");
            case INTERMEDIATE -> new Wording(
                    "## Mutarea intermediară",
                    "{} și {}");
            case PUZZLE_CATALOG -> new Wording(
                    "## Antrenament tactic și lot de verificare",
                    "{} pentru integritatea catalogului, {} pentru capturile timpurii și {} pentru câștigurile forțate");
            case TACTIC_SCORING -> new Wording(
                    "## Tactică și punctaj",
                    "{} și {}");
            case TACTIC_REWARDS -> new Wording(
                    "## Tactică și punctaj",
                    "{} și {}");
            case PAWN_RACE_EVIDENCE -> new Wording(
                    "## Comportament corectat",
                    "{} verifică finalul lecției, iar {} verifică poziția finală");
            case HINT_AUDIT -> new Wording(
                    "## Verificarea independentă a calității",
                    "recomandarea în CI cu {}. Rulează separat {} pentru a colecta dovezi de la motorul real");
            case PUZZLE_PROGRESS -> new Wording(
                    "## Progresul problemelor",
                    "{}, {} și {} după repornire");
            case ANDROID -> new Wording(
                    "## Sanity Android",
                    "{}");
            case GAME_REVIEW -> new Wording(
                    "## Partidă și istoric",
                    "{}, {}, {}, {}, {}, {} și {}");
            case ANALYSIS_REPLAY -> new Wording(
                    "## Tablă de analiză",
                    "{}, {} și {}");
            case COMPACT_REPLAY -> new Wording(
                    "## Redare comună pe ecran compact",
                    "{} și {}");
            case MATCH_ARCHIVE -> new Wording(
                    "## Partidă și istoric",
                    "{}, {}, {}, {}, {}, {}, {} și {}");
            case MANUAL_ANALYSIS -> new Wording(
                    "## Tablă de analiză",
                    "{}, {} și {}");
            case AI_LEAGUE -> new Wording(
                    "### Liga offline",
                    "{} verifică partidele pereche și păstrează neterminatele separat");
            case AI_ANCHOR -> new Wording(
                    "#### Rezultatele ancorei externe",
                    "{} și {}");
            case TALKBACK -> new Wording(
                    "## Proba TalkBack",
                    "{}, {} și proba TalkBack");
            case OPENINGS -> new Wording(
                    "## Deschideri",
                    "{} și {}");
            case WEB_OPENINGS -> new Wording(
                    "## Dovezi pentru fluxul deschiderilor",
                    "{}");
            case WEB_ANALYSIS -> new Wording(
                    "### Studiu Web",
                    "{} pentru adaptorul JVM și {} pentru motorul Web compilat");
            case MATCH_COVERAGE -> new Wording(
                    "## Acoperirea persistenței",
                    "{} verifică profilul, iar {} măsoară lotul JVM selectat");
            case TEST_CHANGE_REVIEW -> new Wording(
                    "## Schimbarea testelor față de o bază Git",
                    "{} cu baza Git explicită și {}");
            case PROMOTION_SCOPE -> new Wording(
                    "## Politica domeniilor",
                    "{}: diferențe revizuite, domenii lipsă, faze din alte execuții și control fără UI");
            case PROMOTION_REQUEST -> new Wording(
                    "## Contractul recepțiilor",
                    "{}: schema strictă a cererii și recepțiile originale");
            case PROMOTION_RECEIPTS -> new Wording(
                    "## Contractul recepțiilor",
                    "{}: aserțiuni brute, capturi originale și raportul Extent randat");
            case PROMOTION_QUALIFICATION -> new Wording(
                    "## Comenzi",
                    "{} și {} pe sursa revizuită");
            case PROMOTION_DOWNLOAD -> new Wording(
                    "## Comenzi",
                    "{}: admiterea promovării înainte de descărcarea autentificată");
            case JVM_SUITES -> new Wording(
                    "## Suite JVM",
                    "{} și {}");
            case APK_EXCEPTION_DOCS -> new Wording(
                    "## Excepție strictă pentru instalarea APK-ului exact",
                    "{} și {}");
            case APK_EXCEPTION_NEGATIVES -> new Wording(
                    "## Excepție strictă pentru instalarea APK-ului exact",
                    "{} cu cazuri negative pentru commit, hash, autorizare și Extent");
            case APK_EXCEPTION_RELEASE -> new Wording(
                    "## Excepție strictă pentru instalarea APK-ului exact",
                    "{} și {}");
            case EXTENT -> new Wording(
                    "## Raportare Extent",
                    "{}");
            case AUDIT_API -> new Wording(
                    "## Public audit API",
                    "{}, {} și {}",
                    "## API-ul public de audit");
            case RELEASE_WORKFLOW -> new Wording(
                    "## Calificare și publicare",
                    "{}, {} și {}");
            case DOCUMENTATION_INDEX -> new Wording(
                    "## Verificarea documentației",
                    "{} și {}");
            case DOCUMENTATION_RULES -> new Wording(
                    "## Documentation Checks",
                    "{}, {}, {} și {}",
                    "## Verificarea documentației");
            case SOURCE_BOUNDARY -> new Wording(
                    "## Guvernanță executabilă",
                    "{} și {}",
                    "## Guvernanță executabilă");
            case FEEDBACK_POLICY -> new Wording(
                    "## Feedback lifecycle",
                    "{}, {} și {}",
                    "## Ciclul feedbackului");
            case FEEDBACK_CHECKS -> new Wording(
                    "## Feedback lifecycle",
                    "{}: marcaje de închidere EN/RO, linii sursă, erori deschise și blocuri literale",
                    "## Ciclul feedbackului");
            case ARCHITECTURE -> new Wording(
                    "## Pe scurt",
                    "{}, {} și {}");
            case BOARD_GUIDE -> new Wording(
                    "## Motor și proiecție",
                    "{} și {}");
            case FEEDBACK -> new Wording(
                    "# Feedback · Chess Lab",
                    "{} și revizuirea criteriilor deschise");
            case LIBRARY_PROVENANCE -> new Wording(
                    "## Proveniență",
                    "{}");
            case LIBRARY_BINARY -> new Wording(
                    "## Proveniență",
                    "{}");
            case RELEASE_ARCHIVE -> new Wording(
                    "## Ediția publicată în checkout-ul local",
                    "{} și {}. Încheiați livrarea cu ReleaseGate local-delivery pe artifacts/published.");
            case RELEASE_DOSSIER -> new Wording(
                    "## Organizarea rapoartelor",
                    "offline indexurile edițiilor păstrate, arhivele de recepții și Extent cu {} și {}");
            case RELEASE_JAR -> new Wording(
                    "## Responsabilități",
                    "{} și împachetarea JAR-ului de modul");
            case RELEASE_SCRIPTS -> new Wording(
                    "## Responsabilități",
                    "{}, {} și {}");
            case SIGNING_IDENTITY -> new Wording(
                    "## Identitatea de semnare și instalare curată",
                    "{} și continuitatea identității de semnare");
            case SIGNING_CHECKS -> new Wording(
                    "## Identitatea de semnare și instalare curată",
                    "{} și {}");
            case TACTICS_SCRIPT -> new Wording(
                    "## Antrenament tactic și lot de verificare",
                    "{} și {}");
        };
    }
}
