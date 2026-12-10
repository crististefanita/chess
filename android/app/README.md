# Aplicația Android Chess Lab

## Pe scurt

Modulul Gradle `:app` deține ecranele native, accesibilitatea, persistența pe dispozitiv și transportul Stockfish. Chess Core furnizează regulile și starea comună. [Surse native](src/main/java) · [Motorul comun](../../chess-core/README.md)

## Build și verificare

Alegeți buildul după identitatea pe care trebuie să o dovedească rezultatul. Ambele variante instrumentate rulează `BoardSanity` pe aplicația corespunzătoare. Gradle compilează și țintește API 36, cu minimum API 26. Regulile comune și comportamentul adaptorului au și teste JVM.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Alegerea variantei Android și a dovezii
    accDescr: Verificarea pachetului comun precedă buildul. Alegeți varianta sanity izolată sau distribuția semnată cu instrumentarea corespunzătoare.
    Engine["Pachet Lite fixat"] -->|preBuild| App["Build Gradle"]
    App -->|dezvoltare| Sanity["Pereche APK sanity"]
    App -->|distribuție| Release["Pereche APK semnată"]
    Sanity -->|probă nativă| Dev["Recepție sanity"]
    Release -->|APK exact| Signed["Recepție release"]
```

<details>
<summary><strong>Legendă — pachet, identitate instalată și ținta probei</strong></summary>

- `verifyStockfishPackage` verifică manifestul Lite, rețeaua, arhiva sursă și executabilul fiecărui ABI înainte de `preBuild`. Gradle păstrează octeții executabilului și extrage biblioteca nativă la instalare, ca adaptorul s-o poată lansa ca proces.
- Instrumentarea implicită țintește `sanity` și instalează `ro.atf.chess.android.sanity`. Cu `-Pj7Distribution`, instrumentarea țintește `release`, iar aplicația folosește `ro.atf.chess.android` și configurația de semnare pentru distribuție.
- Folosiți instrumentarea țintită pentru randare, intrare, accesibilitate și ciclul de viață. La calificare păstrați APK-ul semnat exact, instrumentarea corespunzătoare, sursa și ID-ul rulării. Testele JVM pot verifica separat contractele resurselor și ale adaptorului.

</details>

<details>
<summary><strong>Referințe — build, transport și dovezi</strong></summary>

- [Buildul aplicației](build.gradle) · [Poarta pachetului Stockfish](../stockfish-package.gradle) · [Testele adaptorului nativ](../../atf-tests/src/test/java/ro/atf/chess/android/stockfish/AndroidStockfishCoachingTest.java)
- [BoardSanity](src/androidTest/java/ro/atf/chess/android/BoardSanity.java) · [Instrucțiuni sanity](../../docs/testing/android/sanity.md) · [Dovezi de release](../../docs/release/README.md)

</details>
