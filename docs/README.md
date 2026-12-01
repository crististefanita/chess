# Documentația Chess Lab

## Pe scurt

Porniți de la ghidul care răspunde întrebării. Verificați afirmațiile despre comportament în surse și în testele proiectului.

| Întrebare | Ghid |
|---|---|
| Cum se leagă motorul, aplicația și testele? | [Arhitectura Chess](../README.md#arhitectura-chess) · [Atlas de context](architecture.md) · [Motor și adaptoare](../web/README.md#motor-comun-și-adaptoare-de-platformă) · [Bibliotecile ATF](../lib/README.md) |
| Cum păstrez clare responsabilitățile și dependențele codului? | [Contractul de calitate a codului](code-quality.md) · [Harta ownerilor și testelor](architecture.md#harta-ownerilor-și-a-testelor) |
| Cum se joacă și cum se configurează problemele? | [Tabla și jocul](board/README.md) · [Catalogul](board/quest-curation.md) |
| Cum se măsoară adversarii AI și cum se interpretează analiza unei partide? | [Protocolul AI](board/ai-quality.md#control-la-fiecare-schimbare) · [Analiza partidei](board/game-review.md) · [Recuperarea analizei APK](testing/apk-review.md) |
| Ce trebuie verificat înaintea unei schimbări? | [Alegerea nivelului de testare](testing/README.md#alegerea-nivelului) · [Raportare Extent](testing/README.md#raportare-extent) |
| Cum se verifică o funcție pe Web și APK? | [Ghidul Web](../web/README.md) · [Matricea de paritate](../web/parity.md) |
| Cum se califică un APK și unde sunt dovezile ediției? | [Procesul de release](release/README.md#calificare-și-publicare) · [Edițiile publicate](../release/README.md) |
| Ce ipoteze mai cer dovezi? | [Feedback](feedback/README.md) |

Adversarul Hard și solverele cu obiectiv de puzzle au dovezi distincte: [studiu puzzle nativ](testing/hard-puzzle-study.md).


```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Question["Schimbare sau<br/>întrebare"] -->|identifică<br/>responsabilul| Guide["Ghidul ariei"]
    Guide -->|urmărește| Source["Cod și configurație"]
    Source -->|observat prin| Check["Nivel adecvat de<br/>test"]
    Check -->|actualizează contractul| Guide
    Check -->|lacună rămasă| Feedback["Feedback activ"]
```

<details>
<summary>Legendă — identifică responsabilul înaintea alegerii dovezilor</summary>

Aceasta este o hartă de lectură și întreținere, fără a reprezenta dependențe de build. Ghidul responsabil leagă afirmația de codul actual și de nivelul de test care o observă; acceptanța nerezolvată rămâne în feedback. Linkurile de mai sus către module, arhitectură, testare și livrare conduc la contractele detaliate.

</details>

## Reguli de întreținere

- **README principal:** scop, linkurile APK și browser în Jocul, orientare **Pe scurt**,
  stivă tehnologică și hartă owner/build colapsate, notele ediției separat și rute
  către testare, release și feedback. Legați tehnologiile de declarațiile POM,
  Gradle sau compilator reale; separați zonele de surse de modulele reactorului
  și dependențele runtime de uneltele de verificare.
- **Ghidul zonei:** responsabilitate, intrări, rezultat și limite. Puneți
  comanda lângă prerechizite și indicați dovada care confirmă rezultatul.
- **Format:** un titlu, Markdown semantic și blocuri cu limbaj declarat.
  Folosiți tabele pentru comparații și pași ordonați pentru proceduri.
  Diagrama răspunde unei singure întrebări și are legenda imediat sub ea.
  Folosiți `flowchart LR`, `sequenceDiagram`, `stateDiagram-v2` sau `classDiagram`, cu conținut executabil după tip. Etichetați relațiile de flux prin verbe scurte.
- **Identitate.** Folosiți `chess` pentru rutele actuale ale depozitului și checkout-ului, iar Chess Lab pentru aplicație. Păstrați identificatorii opaci de semnare/protocol și recepțiile istorice imuabile. Fixați dovada istorică la commitul care o conține; tagul buildului poate preceda raportul ulterior.
- **Limbă:** revizuiți proza și etichetele vizibile din ambele ramuri conform
  [contractului documentației bilingve](release/README.md#documentație-bilingvă).
- **Linkuri:** căi relative și ancore existente; verificați destinația după
  mutarea documentului. În exemple, folosiți parametri pentru căi locale.
- **Feedback:** observație, prioritate, responsabilitate, probă și criteriu de
  închidere. Promovați regula confirmată în ghidul ei și eliminați punctul închis.
- **Dovezi:** build-urile, capturile și rapoartele de lucru stau în TMP.
  Dovezile promovate aparțin dosarului ediției și rămân legate de binar și commit.

## Verificarea documentației

Rulați din copia TMP, cu JDK 21. Dacă folosiți `-o`, depozitul Maven ales
trebuie să conțină deja dependențele și pluginurile.

```powershell
mvn -pl atf-tests -am test '-Dtest=ChessGovernanceSuite' '-Dsurefire.failIfNoSpecifiedTests=false' '-Dchess.extent=target/doc-governance.html'
```

`ChessGovernanceSuite` include `SourceBoundaryGovernanceTest` pentru limitele
importurilor de producție, plus `DocumentationGovernanceTest`,
`DocumentationPairGovernanceTest`, `MarkdownDiagramGovernanceTest`,
`SuiteGovernanceTest`, `ExtentGovernanceTest` și guvernanța release-ului.
Împreună verifică rutele README, navigarea locală, structura bilingvă,
Markdown-ul, auditarea rapoartelor și regulile de publicare.

La revizie, comparați afirmațiile cu sursele și declarațiile de build.
Verificați proprietarul informației, fidelitatea exemplelor, randarea și
rezultatul comenzilor. [Calificare](release/README.md#calificare-și-publicare)

<details>
<summary>Ce demonstrează verificările documentației</summary>

- `ProjectDocumentationIdentityTest` respinge vechile denumiri din textul, rutele și ancorele ghidurilor curente și rezolvă local dovezile Chess fixate în obiectele Git indicate. Păstrați tagurile/commiturile citate; un arbore exportat singur nu demonstrează proveniența istorică.
- `AiDocumentationBudgetTest` compară introducerea indiciului și tabelul bugetului ordinar cu limitele YAML pentru căutarea ordinară și rezerva de dovadă.
- [ReadmeStackGovernanceTest](../atf-tests/src/test/java/ro/atf/chess/ReadmeStackGovernanceTest.java) compară hărțile colapsate cu țintele Java/Android, modulele reactorului, scope-urile de test și sursele automatizării; cazurile negative resping declarații învechite și responsabilități de modul inventate.
- Identificatorii opaci de semnare/protocol și recepțiile imuabile ale edițiilor își păstrează numele originale.
- Sensul prozei, fidelitatea traducerii și linkurile externe străine cer în continuare revizuire; aceste verificări nu le certifică.

</details>

[Ciclul documentației](testing/documentation-lifecycle.md) guvernează curățarea feedbackului, căile istorice și autoritatea distinctă a sursei, testelor, RAG și dovezilor de execuție.
