# Instrumentele de release Chess

## Mecanisme comune și runtime autonom

Validatorul folosește binarele calificate Governance Kit și nucleul neutru Core pentru XML securizat, fapte despre rapoartele native și parsare Markdown. Chess păstrează identitatea recepțiilor, reconcilierea Extent, contractele bilingve cu ordinale/exemple și autoritatea promovării. [Harta responsabilităților](../lib/README.Governance.md)

Maven copiază dependențele runtime în `target/lib`; manifestul JAR și adaptorul PowerShell folosesc acel classpath independent. `Get-ChessReleaseClasspath` rezolvă rolurile ATF selectate din `lib/library-provenance.json` și verifică octeții înainte să pornească Java. Binarele lipsă, modificate sau învechite cer reconstruire. Nu este permisă folosirea alternativă a claselor testelor consumatorului. Artifactele jocului Android și Web nu primesc aceste dependențe.

`ReleaseModuleLayoutTest` verifică tooling-ul relocat, respingerea binarelor lipsă/modificate, reparația și preflight-ul XML autonom original. Folosește intrări controlate fără credențiale, semnare, upload sau E2E de produs.

## Pe scurt

Modul JVM independent pentru planificarea, calificarea și livrarea edițiilor Chess. Produce `chess-release-tools`; Android și jocul Web nu consumă acest JAR. [Procesul de release](../docs/release/README.md)

Promovarea impune domeniile UI compacte obligatorii din diff-ul Git revizuit, independent de RAG consultativ. Calificarea și publicarea cer solicitarea cu schema 1; verificarea doar a recepțiilor brute nu poate promova. [Contractul și comenzile de admitere UI](../docs/testing/ui-promotion.md)

## Responsabilități

| Zonă | Deține |
|---|---|
| `src/main/java` | RAG consultativ, revizuire Git imuabilă, porți de dovezi și sincronizarea release-ului local. |
| `scripts` | Adaptoare pentru semnare, continuitatea certificatului, download autentificat și livrare locală. |
| [`.atf-signing`](.atf-signing/README.md) | Identitatea protejată existentă, certificatul public și manifestul relativ. |
| [Componentele ATF](../atf-tests/src/test/java/ro/atf/chess/ReleaseModuleLayoutTest.java) | Granițele modulului, căile mutate, cazurile negative de recuperare și execuția prin dependența compilată. |

Modulul folosește versiunile fixate pentru Governance Kit și SnakeYAML. Kitul furnizează mecanismele comune pentru Markdown și XML și încarcă biblioteca neutră ATF Core. `atf-tests` consumă artefactul prin Maven; vechea includere directă a surselor este eliminată. Testele de integrare rămân în suitele ATF existente, cu un singur publicator Extent auditabil per execuție. Fișierele de semnare și scripturile de livrare sunt în afara resurselor JAR-ului.

Cititoarele pipe-urilor Git și scriitorul intrării folosesc fire daemon independente. Componentele verifică intrare mare și loturi binare repetate cu un singur fir purtător pentru fire virtuale; termenul existent de 20 de secunde pentru proces rămâne neschimbat. Astfel citirea blocată nu poate împiedica pornirea scriitorului pe un JVM mic.

```mermaid
flowchart LR
    RAG["RAG consultativ"] -->|selectează verificări| Gate["Porți de dovezi"]
    Scripts["Scripturi de livrare"] -->|apelează| Gate
    Scripts -->|încarcă identitatea existentă| Signing["Identitate protejată"]
    Tests["Suite ATF de componente"] -->|testează artefactul compilat| Gate
    Gate -->|validează| Release["Ediția publicată și copia locală"]
```

<details>
<summary>Legendă — autoritate și responsabilități</summary>

- RAG citează ghidurile și selectează verificările.
- Porțile admit dovezi verificate; scripturile execută pașii expliciți de livrare.
- Identitatea de semnare este încărcată neschimbată.
- Integrarea testelor oferă aserțiuni Extent originale fără ca JAR-ul de producție să depindă de joc sau de raportarea ATF.

</details>

## Build și comenzi

`ReleaseRag` scrie stdout și stderr ca octeți UTF-8, independent de paginile de cod ale ieșirii JVM. Erorile întorc un cod de ieșire diferit de zero și diagnosticul original UTF-8. Contractul CLI nu înlocuiește fluxurile globale și nu schimbă recuperarea programatică, amprentele citărilor sau recepțiile istorice. Consumatorii trebuie să decodeze UTF-8; redirecționarea nativă este verificată cu PowerShell 7.4 sau mai nou.

[RagCliEncodingTest](../atf-tests/src/test/java/ro/atf/chess/RagCliEncodingTest.java) pornește JVM-uri reale cu stdout/stderr implicit Windows-1252 și intrare UTF-8. Verifică titluri și căi Unicode, octeții redirecționați exacți, amprentele citărilor, proiecte/ancore lipsă și documente UTF-8 invalide. Octeții originali ai ieșirii/erorilor și codurile proceselor sunt incluse în Extent. Setează `chess.pwsh` la executabilul PowerShell când nu este în PATH.

Datele de test păstrează argumentele comenzii reprezentabile în pagina de cod nativă Windows și pun textul românesc și Unicode extins în documente UTF-8. Astfel, validarea ieșirii este separată de conversia anterioară a argumentelor în lansator; argumentele arbitrare din afara paginii de cod native nu intră în acest contract al ieșirii.

Construiește într-un worktree extern sub `C:\work\sah`, cu propriul repository Maven. `package` produce JAR-ul și bibliotecile necesare la rulare în `target/lib`. Manifestul indică `ReleaseGate` și căile relative ale bibliotecilor.

Folosește câte un depozit Maven nou și inscriptibil pentru fiecare checkout paralel. Maven 3.9+ poate citi un cache existent ca rezervă și scrie în depozitul privat. Folosește `-o` doar cu un cache deja populat. Omite `-CacheRepository` dacă pornești fără cache local. Bootstrapul din rădăcină instalează în continuare JAR-urile și POM-urile urmărite din `lib/` în depozitul privat. Un artefact urmărit lipsă blochează buildul chiar dacă depozitul de rezervă are o copie mai veche. Refolosește aceleași argumente pentru comenzile secvențiale din același checkout. [Teste de argumente](scripts/tests/MavenRepositoryArguments.Tests.ps1)

```powershell
$cache = Join-Path ([Environment]::GetFolderPath('UserProfile')) '.m2/repository'
$mavenRepo = @(./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $workRoot -CacheRepository $cache)
mvn @mavenRepo -pl release-tools -am package
$version = ([xml](Get-Content -Raw pom.xml)).project.version
$releaseJar = "release-tools/target/chess-release-tools-$version.jar"
java -jar $releaseJar links README.md
java -cp $releaseJar ro.atf.chess.release.ReleaseRag release-tools pom.xml
```

Adaptoarele PowerShell rezolvă checkout-ul după markerii structurii, independent de directorul curent sau un număr fix de părinți. Pot folosi automat modulul compilat și `target/lib`; classpath-ul explicit rămâne acceptat. Rulează componentele ATF din rădăcină cu `-pl atf-tests -am`. [Selectarea suitei](../docs/testing/README.md#suite-jvm)

## Identitate și migrare

Identitatea s-a mutat din rădăcina repository-ului în acest modul fără schimbarea cheii criptate, a anvelopei DPAPI, a certificatului sau a manifestului relativ. Nu crea altă identitate pentru a repara o cale. Inițializatorul respinge înregistrările parțiale și un director vechi rămas în rădăcină înaintea încărcării credențialelor; cheia publicată lipsă cere în continuare recuperare explicită.

Logurile semnării și certificatele generate folosesc un `-WorkRoot` extern; downloadul cere un director extern nou. APK-urile publicate și dovezile originale rămân în [zona de release](../release/README.md). Această refactorizare a structurii surselor nu reconstruiește și nu recalifică APK-ul jocului neschimbat.

## Planificarea Hard și feedback

Fișierele Hard cunoscute citează [prioritatea activă](../docs/feedback/hard.md) și [protocolul componentelor, transferului și Elo pereche](../docs/testing/hard-ab-elo.md) înaintea gărzilor generice ale tablei. Intrările distincte afectate folosesc o singură citare pentru fiecare contract; proprietarii sau titlurile absente produc eroare în locul împrumutării altui paragraf.

RAG este consultativ. Acoperirea înseamnă navigare, nu calificare încheiată sau Elo măsurat. [Ciclul documentației](../docs/testing/documentation-lifecycle.md) ține recepțiile încheiate în afara feedbackului activ; fișierele necunoscute necesită încă revizie. HardRagGovernanceTest și FeedbackLifecycleTest verifică aceste granițe offline.

## Dovezi consultative

`ReleaseRag --evidence` recalculează indicațiile din diferența Git revizuită a candidatului curat. Leagă octeții exacți din `build-artifact.json`, planul și execuția JVM înregistrată. Comanda obișnuită care primește căi rămâne disponibilă. [Testele verificării consultative](../atf-tests/src/test/java/ro/atf/chess/release/RagEvidenceReviewTest.java)

Îngheață planul înainte de execuție. Folosește SHA-256-ul recepției de build existente, strămoșul revizuit complet și un ID nou de execuție cu 32 de caractere hexazecimale mici. Listează numele complete ale claselor JUnit selectate de RAG pentru diferența respectivă. Rulează lista completă cu `-Dtest=<clase complet calificate, separate prin virgule, în ordinea planului>`. Surefire trebuie să înregistreze selectorul exact și să producă un XML pentru fiecare clasă planificată.

```yaml
schema: 1
candidateReceiptSha256: "<SHA-256 al fișierului build-artifact.json>"
reviewBase: "<commitul strămoș revizuit>"
runId: "<32 de caractere hexazecimale mici>"
checks:
  - ro.atf.chess.DocumentationGovernanceTest
```

Transmite commitul candidatului și ID-ul de execuție declarat prin `chess.preflight.commit` și `chess.preflight.runId` la rularea claselor selectate. Transmite și `-Dchess.rag.planSha256=<SHA-256 al fișierului exact al planului>`, astfel încât Surefire să înregistreze planul în XML-ul original. Păstrează planul și rezultatele în directoarele externe de verificare.

<!-- chess-pair: translated -->
Pune indexul recepțiilor lângă fișierele `TEST-*.xml` corespunzătoare. Înregistrează SHA-256-ul planului și al octeților compleți din fiecare recepție brută.

```yaml
schema: 1
planSha256: "<SHA-256 al fișierului exact al planului>"
receipts:
  ro.atf.chess.DocumentationGovernanceTest: "<SHA-256 al recepției Surefire XML brute>"
```

<!-- chess-pair: example -->
```powershell
java -cp $releaseJar ro.atf.chess.release.ReleaseRag --evidence $checkout $buildReceipt $plan $receiptIndex
```

- `RECEIPT_MATCHED` identifică o clasă planificată ai cărei octeți originali, sursă, ID de execuție, plan și cazuri trecute coincid. Legarea candidatului consemnează și identitatea APK-ului declarată în recepția de build.
- `OTHER_GUIDANCE | NOT_OBSERVED` acoperă recomandările rămase, inclusiv execuțiile native și comenzile din afara dovezilor JVM atașate.
- `ADVISORY_ONLY` se aplică întregului rezultat. `ReleaseGate` deține calificarea și publicarea, inclusiv verificarea octeților APK și a dovezilor obligatorii de platformă.

Verificarea perechii protejează exemplul marcat octet cu octet după normalizarea terminatorilor de linie și respinge proza copiată din paragraful marcat, chiar dacă se schimbă codul inline sau împărțirea pe rânduri. Pune `<!-- chess-pair: example -->` imediat înainte de un bloc tipizat al cărui conținut trebuie să coincidă sau `<!-- chess-pair: translated -->` imediat înainte de paragraful de localizat. Verifică separat sensul traducerii. [Componentă dedicată](../atf-tests/src/test/java/ro/atf/chess/release/PairedMarkdownContentTest.java)
