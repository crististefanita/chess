# Paritate APK–Web · Chess Lab

## Pe scurt

**Joacă în browser** se află sub linkul de descărcare a APK-ului din README-ul principal. Adresa de bază Web deschide meniul principal; o adresă directă deschide ecranul cerut. Progresul rămâne local pe dispozitiv. [README principal](../README.md#jocul)

## Contracte și probe

Folosiți același caz de componentă pentru starea inițială, acțiuni și observații. Verificați că rezultatele coincid înainte de a compara interfețele randate.

- **Responsabil comun:** `chess-core` furnizează motorul și catalogul. Adaptorul Android scrie în preferințe; adaptorul Web trimite aceleași comenzi în worker și salvează ultimul checkpoint confirmat.
- **Probe de componentă:** Respingeți comenzile expirate și testați erorile la scriere, progresul după upgrade și compatibilitatea salvărilor cu intrări controlate.
- **Sanity de interfață:** Păstrați un singur traseu minim Android sau Web când contractul cere randare, accesibilitate sau un eveniment real de ciclu de viață. [Strategia de testare](../docs/testing/README.md)

| Funcție | Contract comun | Dovezi |
|---|---|---|
| Meniu principal | APK și adresa de bază Web deschid **Chess Lab**, cu **Partide**, **Studiu** și **Profil** în aceeași ordine. | Texte și grupuri RO/EN; navigare cu istoric și stocare simulate. [Probe de meniu](README.md#meniul-principal-și-piesele) |
| Piese și culori | Partidele și Analiza partidei au contururile Staunton din `ChessPieceArtwork` și culorile din `BoardView`. | Componenta de randare și o mutare pe tabla Web. [Probe de piese](README.md#meniul-principal-și-piesele) |
| Partidă locală | Motor comun; ambele culori pot muta, iar checkpointul salvat se redeschide. | Rocadă, en passant, pat, promovare, remize; mutare, restart, reluare și o nouă mutare. |
| Partidă cu AI | Alb, Negru sau Aleatoriu; Basic, Advanced sau Hard Native. Runtime-ul Web publicat oferă și Stockfish Lite: mai întâi repertoriul Hard comun, apoi mutări Lite validate de Java. APK-ul semnat 0.18.1 include opțiunea. Debifați **Lasă AI-ul să mute** pentru a controla ambele culori în aceeași partidă. | Verificările comune acoperă selectarea, salvarea/relansarea, prioritatea repertoriului, mutările legale și închiderea sigură la eroare; Elo Native rămâne separat. [Controlul replicilor](README.md#controlul-replicilor-ai) |
| Locuri de joc cu nume | Core numește Alex, Mira și Atlas după nivelul AI; fiecare adaptor pune numele și capturile la același loc, sus sau jos, după întoarcerea tablei și navigarea în istoric. | `MatchSeatParityTest`, etichete și geometrie Web simulate în RO/EN, identitatea din workerul împachetat, apoi recepții randate pereche la dimensiune compactă și largă. [Contractul locurilor](README.md#partida-cu-ai) |
| Piese capturate | Proiecția comună `MatchCaptures` selectează capturile și avantajul fiecărui jucător pentru semimutarea vizibilă și orientarea tablei. Ambele adaptoare folosesc siluetele `ChessPieceArtwork` pe grila de 48 de unități; pictogramele Web respectă paleta, conturul și scara 82% din APK. | O singură partidă înregistrată alimentează probele JVM, DOM simulat și worker pentru semimutările 13–16, întoarcere și reluare. Extent păstrează aserțiunile pe cadru; paritatea randată cere încă bundle-ul Web servit și o recepție APK. [Partidă cu AI](README.md#partida-cu-ai) · [Contractul de testare](../docs/testing/README.md#analiza-în-partida-cu-ai) |
| Analiza în partida cu AI | Configurarea activează bara din stânga și becul de lângă istoric de la poziția inițială; checkpointul păstrează alegerea. | JVM și workerul compară aceeași semimutare. Probele reale RO/EN verifică latura utilă maximă, tabla fixă, comenzile vizibile și redarea de la 1/2 cu redeschidere la 2/2. [Contract](README.md#analiza-în-partida-cu-ai) · [Probe](../docs/testing/README.md#analiza-în-partida-cu-ai) |
| Orientarea tablei | **Întoarce tabla** se păstrează în slotul activ. În previzualizarea arhivei, schimbarea este temporară. | Comparați poziția și cursorul înainte și după întoarcere, apoi orientarea la redeschidere. [Probe](../docs/testing/README.md#orientarea-tablei-în-partidă) |
| Redare la dimensiunea sursei | Liniile calculate și de mat capturează latura sursei la deschidere; pașii și variantele o păstrează. Web folosește rânduri fixe și explicație derulabilă; APK transmite geometria măsurată către `ReplayBoardLayout`. | Componentele și MCP verifică egalitatea cu sursa, lipsa suprapunerilor și comenzile fixe pe trei profiluri. Buildul și componentele native păstrează separat verdictul vizual Android. [Contract](../docs/board/README.md#redare-la-dimensiunea-sursei) |
| Dimensiunea tablei Web | Tabla de analiză oferă o singură limită adaptivă pentru Probleme, Partide și Deschideri. Barele au aceeași lățime; textul suplimentar nu micșorează din nou pătratul. | Comparați fiecare ecran cu reperul la aceeași fereastră și mărime a textului, apoi verificați istoricul, redarea și accesul la comenzi. [Dimensiuni](README.md#tabla-din-probleme-și-din-partidă) |
| Istoric și continuare | Istoricul activ poate înlocui slotul; o semimutare arhivată din Analiza partidei pornește o partidă separată. | Continuați din Analiza partidei pe Android și Web. |
| Partide salvate și încheiate | `MatchStore` și `MatchArchive` păstrează câte zece intrări. ID-ul și checkpointul leagă analiza de poziția de reluare; eliminarea șterge datele intrării. | Recuperați ambele liste după o actualizare a pachetului. |
| Analiza partidei | Tabla fixă, graficul și lista folosesc poziția selectată. Antetul Web pe întreaga lățime pune titlul lângă Înapoi, precum antetul Android folosește marginea sa inițială. | Probele din browser acoperă poziția titlului la text 130%, valoarea graficului, rândul selectat și focusul după **De ce?**. Confirmați separat vorbirea NVDA în RO/EN. [Proba Web](README.md#cititorul-de-ecran-în-analiza-partidei) |
| Probleme și antrenament | Șase capitole folosesc catalogul, indiciile, punctajul și reluarea comune. `QuestPayoff` furnizează redarea tacticii și motivul pericolului verificat. | Componentele și browserul refac progresul din Tactică, Antrenament tactic și Mutarea intermediară. [Probe de upgrade](README.md#explicațiile-și-progresul-la-actualizare) |
| Meniul partidei cu AI | `MatchControls` definește aceleași acțiuni, rezultate la remiză sau renunțare și aceeași politică de arhivare. | Workerul verifică oferta refuzată și respinge comenzile din istoric sau expirate. Browserul verifică analiza, confirmarea și rezultatul la reîncărcare. [Opțiunile partidei](README.md#opțiunile-partidei-cu-ai) |
| Deschideri | `OpeningLesson` folosește aceeași geometrie pentru tablă și comenzi pe profilurile compact și orizontal la font 1,3×. Web folosește pragul nativ pentru panouri alăturate pe peisaj compact. | Componentele leagă pragul și încadrarea tablei; un parcurs EN/RO în browser verifică 740 × 420 fără derularea documentului și cu pătratul fix la Următoarea/Anterioara. Captura pereche a APK-ului semnat rămâne separată. [Profiluri](../docs/testing/README.md#deschideri) |
| Tablă de analiză | `AnalysisEntry` leagă sursa, semimutarea și orientarea pentru partide active și arhivate. Înapoi reia sursa; studiul își păstrează propriul marcaj. | Cazuri comune JVM/worker; mock pentru navigare, stocare și restaurarea focusului. [Proba de contract](../docs/testing/README.md#tabla-de-analiză-dintr-o-partidă) |
| Profil, limbă și prezentare | Profilul local păstrează numele din partidă și preferința RO/EN. | Verificați fontul mărit, piesele capturate, avantajul material, tastatura și echivalentele accesibilității native. |

Ghidurile jocului dețin regulile de produs și comportamentul platformelor. [Partide, probleme și analiză](../docs/board/README.md) · [Analiza partidei](../docs/board/game-review.md)

## Publicarea linkului

Alege furnizorul după scop. Web și Android folosesc Stockfish Lite fixat pentru analiza calculată și îl oferă ca adversar. Native Basic, Advanced și Hard rămân opțiuni independente. [Furnizor și jurnale](stockfish.md) · [APK publicat](../release/README.md)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Publicarea arborelui Web calificat
    accDescr: Cererea fixează arborele static. Pages validează artefactul și servește octeții calificați.
    Tree["Arbore static"] -->|fixează| Request["Cerere pe main"]
    Request -->|declanșează| Upload["Upload Pages"]
    Upload -->|transmite ID| Deploy["Deploy Pages"]
    Deploy -->|servește| Proof["Octeți verificați"]
```

<details>
<summary><strong>Legendă — sursă, artefact și livrare</strong></summary>

- Cererea identifică commitul static și amprenta arborelui brut. Push-ul cererii pe `main` și lansarea explicită selectează aceeași politică.
- Uploadul trece ID-ul exact al artefactului către deploy. Politica verifică numele, expirarea și rularea înainte de a folosi OIDC Pages.
- Compară octeții serviți și verifică reluarea în browser. Păstrează revizia sursă, commitul static, amprenta runtime și recepțiile Extent.

</details>

<details>
<summary><strong>Referințe — verificări de publicare</strong></summary>

- [Fluxul Pages](../.github/workflows/chess-pages.yml)
- [Politica de publicare](scripts/deploy-pages.mjs)
- [Componenta de workflow](../atf-tests/src/test/java/ro/atf/chess/PagesWorkflowComponentTest.java)

</details>

1. **Califică pachetul.** Construiește într-un worktree extern separat. Păstrează arborele static exact accesibil prin commit sau tag.
2. **Păstrează adresele runtime.** Conservă octet cu octet directoarele `runtime/<SHA-256>/` existente și adresele vechi din rădăcină. Comite împreună noul runtime, `index.html`, `.nojekyll` și `.gitattributes` generat. Compară bloburile pregătite cu pachetul calificat. Regula `* -text` păstrează octeții.
3. **Cere publicarea.** Pune commitul static calificat și `manifest_sha256` în [publication.request](publication.request), apoi publică cererea pe `main`. Calculează amprenta într-un shell POSIX:

    ```bash
    git ls-tree -r --full-tree "$SITE_COMMIT" | sha256sum
    ```

4. **Verifică livrarea.** Urmează **Joacă în browser**, compară fișierele versionate independent de cache, apoi verifică reîncărcarea cu cache, reluarea checkpointului și jocul offline după prima încărcare.
5. **Înregistrează și păstrează.** Reține cele patru identități din legendă. Înainte de curățarea ramurilor sau tagurilor temporare, păstrează commitul static accesibil din ambele ramuri permanente.

<details>
<summary><strong>Păstrează commitul static și repară o livrare eșuată</strong></summary>

- Pentru arborele static generat, folosește `git merge --strategy=ours --no-ff --allow-unrelated-histories <SITE_COMMIT>` pe fiecare ramură permanentă și compară ID-ul arborelui sursă înainte și după. Integrează schimbările de cod prin fluxul normal de surse.
- Pentru un upload lipsă sau ambiguu, verifică inventarul artefactelor. Reluarea aceluiași job poate crea duplicate. Pornește o rulare nouă pe `main`, cu același commit și aceeași amprentă, apoi verifică rezultatul unic al uploadului și octeții publicați.
- Dacă eroarea persistă cu un singur artefact valid, verifică mai întâi compatibilitatea clienților. Păstrează eșecul deschis până trec deploy-ul și verificarea octeților.
- După încărcare, politica permite până la 15 secunde de așteptare între reîncercările temporare pentru ID-ul exact al artifactului. Respinge recepțiile străine sau expirate înainte de a cere deploy-ul.
- Politica raportează ID-ul validat al deploy-ului, ultima stare recunoscută, timpul în milisecunde și rezultatul anulării. [Testele politicii](tests/publication/pages-deployment.test.mjs) · [API-ul de deploy Pages](https://github.com/actions/deploy-pages/blob/368f82528645a54fb793d4d04e342629a3f51346/src/internal/api-client.js#L115-L153)

</details>

[Schema pachetului](README.md#identitatea-pachetului-web) · [Strategia de testare](../docs/testing/README.md#actualizarea-pachetului-web) · [Procesul de release](../docs/release/README.md)

## Limite compacte și capturi

La text mărit, meniul Home comprimă spațierea fără să micșoreze țintele de 48 px. Rândul de navigare al Deschiderilor are înălțime fixă; textul complet rămâne în buton pentru accesibilitate, iar varianta lungă este elidată vizual. Panoul de detalii al analizei poziționează local titlurile ascunse vizual, astfel încât doar detaliile să deruleze, nu tabla sau antetul.

Proba Web compactă poate aplica o foaie externă de calificare cu font la 130%, păstrând nemodificate fișierele runtime. Declară profilul și amprenta întregului bundle. MCP aplică viewport-ul tabului selectat; verifică dimensiunile măsurate pentru fiecare tab nou. Păstrează JPEG-ul original; conversia pentru contractul PNG verifică aceiași pixeli decodați, fără redimensionare. Capturile native își păstrează bytes originali.
