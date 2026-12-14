# Paritate APK–Web · Chess Lab

## Pe scurt

Deschide **Joacă în browser** din README-ul principal pentru meniul de start. Rutele Web directe deschid ecranul dorit. Ambele aplicații păstrează progresul local. [Jocul și descărcarea](../README.md#jocul)

## Contracte și probe

Compară aceeași poziție, aceleași acțiuni și același rezultat așteptat înainte de a asocia capturile randate. [Selectori și profiluri Web](verification.md) · [Sanity Android](../docs/testing/android/sanity.md#sanity-android)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Compară APK și Web pe același caz
    accDescr: Cazul comun fixează starea așteptată. Android și Web furnizează observații randate distincte.
    Case["Caz comun"] -->|intrare| APK["APK"]
    Case -->|intrare| Web["Web"]
    APK -->|observat| Pair["Dovezi"]
    Web -->|observat| Pair
```

<details>
<summary><strong>Legendă — stare comună și dovezi de platformă</strong></summary>

- Cazul de componentă acoperă rezultatul, comenzile expirate, erorile la scriere și upgrade-ul.
- Asociază capturile după poziție, orientare, cursor, limbă și mărimea textului. Păstrează identitatea APK-ului și a runtime-ului servit.

</details>

<details>
<summary><strong>Referințe — cazuri și recepții</strong></summary>

- [Tablă și redare comune](../docs/board/README.md#redare-la-dimensiunea-sursei) · [Dovezi de randare rămase deschise](../docs/feedback/web-parity.md)

</details>

| Funcție | Contract comun | Dovezi |
|---|---|---|
| Meniu principal | **Chess Lab** deschide grupurile **Partide**, **Studiu**, **Profil** în ordine. | Texte și grupuri RO/EN, istoric și stocare simulate. [Probe de meniu](verification.md#intrarea-în-meniul-web) |
| Piese și culori | Partidele și Analiza partidei folosesc contururile Staunton din `ChessPieceArtwork` și culorile `BoardView`. | Componenta de randare și o mutare pe Web. [Probe de piese](games.md#meniul-principal-și-piesele) |
| Partidă locală | Ambele culori folosesc motorul comun. Reload-ul restaurează checkpointul salvat. | Rocadă, en passant, promovare, pat și remize. Verifică reluarea cu încă o mutare. [Partidă locală](games.md#partida-locală-și-o-analiză-nouă) |
| Partidă cu AI | Alb, Negru sau Aleatoriu. Native Basic, Advanced, Hard sau Stockfish Lite. Controlul manual permite mutările ambelor culori. | Salvare și reluare, prioritatea repertoriului, legalitatea în Java și comportamentul la eroare. Elo Native are măsurători proprii. [Configurare AI](games.md#partida-cu-ai) · [Contractul Stockfish](stockfish.md#responsabilități) |
| Locuri de joc cu nume | Un adversar nou primește un nume liber, independent de nivel. Salvările vechi folosesc numele asociat nivelului. | `MatchSeatParityTest`, geometrie EN/RO simulată și identitatea în worker după întoarcere și istoric. Încadrarea pe compact și lat cere încă recepții pereche. [Contractul locurilor](games.md#partida-cu-ai) |
| Piese capturate | `MatchCaptures` folosește semimutarea afișată și orientarea. Adaptoarele folosesc aceeași siluetă de 48 de unități, paletă, contur și scară de 82% din etichetă. | Semimutările 13–16, întoarcere și reload în JVM, DOM simulat și worker. Păstrează aserțiunile și capturile separate APK și Web servit pentru încadrare. [Dovezi pentru capturi](verification.md#analiza-în-partida-cu-ai) |
| Analiza în partida cu AI | Slotul salvează opțiunea care activează bara din stânga și becul de lângă istoric de la poziția inițială. | Aceeași semimutare în JVM și worker. Proba RO/EN acoperă latura utilă, comenzile vizibile, redarea de la 1/2 și redeschiderea la 2/2. [Cazul pereche](verification.md#sanity-nativ-la-dimensiunea-sursei) |
| Orientarea tablei | Întoarcerea se păstrează în slotul activ. Previzualizarea arhivei are orientare temporară. | Poziția și cursorul după întoarcere, orientarea după redeschidere. [Probe](verification.md#orientarea-tablei-în-partidă) |
| Redare la dimensiunea sursei | Liniile calculate și de mat păstrează pătratul sursă la pași și variante. | Componentele și MCP verifică trei profiluri, comenzile fixe și lipsa suprapunerilor. Randarea Android are recepție proprie. [Contractul redării](../docs/board/README.md#redare-la-dimensiunea-sursei) |
| Dimensiunea tablei Web | Tabla de analiză fixează o singură limită adaptivă pentru Probleme, Partide și Deschideri. | Compară pătratul, bara și comenzile la aceeași fereastră și scară de text, inclusiv în istoric și redare. [Profiluri de geometrie](verification.md#geometria-comună-a-tablei) |
| Istoric și continuare | Continuarea păstrează prefixul ales și protejează partida arhivată. | Verifică rescrierea slotului activ și crearea unei partide separate din arhivă pe ambele adaptoare. [Probe de stocare](verification.md#partide-salvate-arhivă-și-continuare) |
| Partide salvate și încheiate | Câte zece intrări. ID-ul și checkpointul leagă analiza de starea reluată. Eliminarea șterge datele intrării. | Ambele liste și checkpointurile se refac după actualizare. [Probe pentru liste și arhivă](verification.md#partide-salvate-arhivă-și-continuare) |
| Analiza partidei | Tabla, graficul și lista folosesc aceeași semimutare. Titlul se aliniază cu Înapoi. | Antet la text 130%, valoarea graficului, rândul și focusul după **De ce?**. Consemnează separat vorbirea NVDA în EN/RO. [Accesibilitate](game-review.md#cititorul-de-ecran-în-analiza-partidei) |
| Probleme și antrenament | Șase capitole au catalog, indicii, punctaj și reluare comune. `QuestPayoff` oferă linia și amenințarea verificată. | Recuperează progresul în Tactică, Antrenament tactic și Mutarea intermediară în componente și browser. [Upgrade](study.md#explicațiile-și-progresul-la-actualizare) |
| Meniul partidei cu AI | `MatchControls` gestionează remiza, renunțarea și decizia de arhivare. | Workerul respinge comenzile expirate sau din istoric și verifică remiza refuzată. Browserul verifică analiza, confirmarea și rezultatul după reload. [Opțiuni](games.md#opțiunile-partidei-cu-ai) |
| Deschideri | `OpeningLesson` deține lecția. În peisaj compact, Web urmează pragul nativ pentru panouri alăturate. | Componenta verifică pragul. Proba EN/RO la 740 × 420 și text 130% verifică tabla fixă la Înainte și Înapoi, cu derulare zero a paginii. Captura pereche a APK-ului semnat rămâne separată. [Probele lecției](study.md#verificarea-studiului) |
| Tablă de analiză | `AnalysisEntry` leagă sursa, semimutarea și orientarea. Înapoi restaurează sursa. Studiul păstrează propriul marcaj. | Paritate între JVM și worker, navigare, stocare și focus simulate. [Fluxul din Studiu](study.md#tabla-de-analiză) · [Proba contractului](../docs/testing/README.md#tabla-de-analiză-dintr-o-partidă) |
| Profil, limbă și prezentare | Profilul local păstrează numele jucătorului și limba RO/EN. | Text mărit, capturi, avantaj material, tastatură și accesibilitate nativă. [Profil și reload](games.md#meniul-principal-și-piesele) |

## Publicarea linkului

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Urmărirea publicării Pages de la arbore la octeții serviți
    accDescr: Verifică arborele static cerut, încarcă fișierele extrase, leagă artefactul de rularea curentă și verifică octeții serviți după deploy.
    Request["Commit + digest"] -->|verifică arbore| Site["Arhivă verificată"]
    Site -->|încarcă| Artifact["ID exact artefact"]
    Artifact -->|leagă de rulare| Deploy["Deploy Pages"]
    Deploy -->|succeed| Url["Adresă publicată"]
    Deploy -->|eșec sau timeout| Cancel["Încearcă anularea"]
    Url -->|compară HTTPS| Verify["Dovada livrării"]
```

<details>
<summary><strong>Legendă — ce dovedește fiecare identitate</strong></summary>

- **Cerere.** Schimbarea în `web/publication.request` pe `main` și lansarea manuală pe `main` folosesc aceeași verificare. Jobul verifică commitul static și amprenta arborelui, admite fișiere obișnuite și cere `index.html` și directorul `runtime` înainte să încarce arhiva extrasă.
- **Upload și deploy.** Folosește ID-ul emis la upload. Deploy-ul verifică ID-ul exact, numele, expirarea și rularea din care provine artefactul înainte să ceară OIDC Pages. Commitul static identifică datele. SHA-ul workflow-ului identifică sursa deploy-ului.
- **Livrare.** Jobul emite adresa la `succeed`. Dacă există un ID de deploy, o eroare la citirea stării, un eșec terminal, o adresă lipsă sau expirarea așteptării declanșează o încercare de anulare. Compară independent octeții HTTPS și păstrează revizia sursei, commitul static, amprenta runtime și recepțiile Extent. APK-ul are dovezi proprii de release.

</details>

<details>
<summary><strong>Referințe — politica Pages și ediția</strong></summary>

- [Fluxul Pages](../.github/workflows/chess-pages.yml) · [Validarea cererii](scripts/validate-publication-request.mjs) · [Politica de deploy](scripts/deploy-pages.mjs)
- [Componenta workflow](../atf-tests/src/test/java/ro/atf/chess/release/policy/PagesWorkflowComponentTest.java) · [Testele de deploy](tests/publication/pages-deployment.test.mjs)
- [Verificarea upgrade-ului Web](verification.md#actualizarea-pachetului-web) · [Procesul de release](../docs/release/README.md) · [APK publicat](../artifacts/releases/README.md)

</details>

| Când | Dovezi de păstrat |
| --- | --- |
| Înainte de upload | Construiește într-un checkout extern. Păstrează octet cu octet vechile directoare `runtime/<SHA-256>/` și adresele istorice din rădăcină prezente în arborele static anterior. Comite runtime-ul nou, `index.html`, `.nojekyll` și `.gitattributes` generat împreună. Verifică bloburile pregătite. Regula `* -text` le păstrează octeții. |
| În workflow | Fixează commitul static și `manifest_sha256` în [publication.request](publication.request). Păstrează identitățile exacte ale uploadului și deploy-ului. |
| După deploy | Compară octeții HTTPS independent de cache. Pornește din linkul de joc din README și verifică reload-ul normal cu cache, reluarea checkpointului și jocul offline după prima încărcare. |

<details>
<summary><strong>Amprenta arborelui, retenție și recuperare</strong></summary>

```bash
git ls-tree -r --full-tree "$SITE_COMMIT" | sha256sum
```

- Păstrează commitul static accesibil din ambele ramuri cu `git merge --strategy=ours --no-ff --allow-unrelated-histories <SITE_COMMIT>`. Verifică arborele sursă identic înainte de curățarea referințelor temporare.
- La upload lipsă sau ambiguu, verifică inventarul artefactelor. Pornește o rulare nouă cu același commit și digest. Cere un singur artefact potrivit și verifică octeții serviți. Dacă un singur artefact valid tot eșuează, verifică compatibilitatea clienților. Păstrează incidentul deschis până trec deploy-ul și verificarea octeților.
- Cererile REST cu erori tranzitorii reîncearcă ID-ul exact până la 15 secunde. Recepțiile străine sau expirate blochează deploy-ul. Păstrează ID-ul deploy-ului, ultima stare, timpul și rezultatul anulării. [Testele politicii](tests/publication/pages-deployment.test.mjs) · [API-ul de deploy Pages](https://github.com/actions/deploy-pages/blob/368f82528645a54fb793d4d04e342629a3f51346/src/internal/api-client.js#L115-L153)

</details>

## Limite compacte și capturi

- Păstrează țintele de 48 px, textele accesibile complete și derularea locală a explicațiilor. [Profilurile de geometrie Web](verification.md#geometria-comună-a-tablei)
- Consemnează fereastra măsurată și scara textului pentru fiecare tab Browser MCP. Aplică extern foaia pentru text la 130% și păstrează octeții runtime. Notează amprenta completă a pachetului.
- Păstrează JPEG-ul original și octeții capturilor native. Dacă este necesar PNG, verifică păstrarea pixelilor decodați și a dimensiunilor. [Dovezile pentru Studiu](study.md#verificarea-studiului)
