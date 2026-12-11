# Ciclul documentației și al dovezilor

Ghidul arată cum ajunge un rezultat dintr-o verificare în proiect sau în arhiva locală de lucru. [Regulile de redactare și navigare](../governance/README.md)

## Scop și autoritate

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Unde păstrăm un rezultat verificat
    accDescr: Un test verifică regula din ghid. Dovezile pentru o decizie live intră în proiect. Rezultatele exploratorii rămân în arhiva locală de lucru.
    Source["Sursa live"] -->|definește| Owner["Ghidul responsabil"]
    Owner -->|indică| Guard["Test executabil"]
    Guard -->|consemnează| Result["Rezultat"]
    Result -->|susține live| Project["Dovadă în proiect"]
    Result -->|explorează| Archive["Arhivă locală de lucru"]
```

<details>
<summary><strong>Legendă — comportament și dovadă</strong></summary>

- Ghidurile descriu comportamentul susținut de cod și teste. Feedbackul activ păstrează o abatere reproductibilă și criteriul ei de închidere.
- Publică dovezi pentru un reper de referință, o regresie activă sau o schimbare acceptată. Păstrează în arhiva locală rulările exploratorii ale căror rezultate nu susțin niciuna dintre aceste decizii.

</details>

<details>
<summary><strong>Referințe — responsabilități și dovezi</strong></summary>

- [Guvernanța documentației](../governance/README.md)
- [Procedura de release](../release/README.md)
- [Catalogul de rute RAG](../../release-tools/src/main/java/ro/atf/chess/release/rag/RagRouteCatalog.java)
- [Indexul de execuție a testelor](execution/README.md#pe-scurt)
- [Revizia dovezilor cu LangGraph](../release/README.md#pilotul-langgraph)

</details>

## Copii de lucru și sincronizare

1. Identifică ramura de integrare și commitul de bază pentru fiecare ediție. Păstrează checkout-ul de sincronizare pentru reconciliere și folosește câte o copie dedicată pentru modificări și probe paralele.
2. Compară afirmațiile cu sursa din copia analizată și păstrează pentru fiecare rulare propriile directoare de build, Maven și dovezi. Catalogul ediției publicate identifică APK-ul prin commit și hash. Versiunea sau starea copiei de lucru se stabilește separat.
3. Înainte de sincronizare, revizuiește diff-ul față de baza înregistrată și verifică perechea EN/RO. Transferă numai fișierele revizuite și păstrează recepțiile istorice legate de execuțiile lor. [Verificarea edițiilor](../release/README.md#documentație-bilingvă)

## Ciclul feedbackului

1. Compară sursa live, testul responsabil și ghidul tehnic.
2. Păstrează criteriile neîndeplinite și acceptarea parțială în feedback. Mută comportamentul confirmat și reutilizabil în ghidul responsabil. Elimină punctele închise și arhivează recepțiile originale.
3. Pune ID-urile cazurilor, liniile, consumul și verdictele în datele testului responsabil. Leagă cazul executabil din feedback și păstrează procedura reutilizabilă. [Diagnostic Native](native-diagnostics.md)

[FeedbackLifecycleTest](../../atf-tests/src/test/java/ro/atf/chess/governance/feedback/FeedbackLifecycleTest.java) respinge stările explicit închise și listele completate în EN și RO. Păstrează eșecurile deschise, exemplele de cod și linia diagnosticului. Reproduce comportamentul ca să confirmi închiderea.

## Autoritatea Hard și RAG

- **Selecția Hard.** Citează prioritățile curente, admiterea componentelor și a transferului, apoi măsurarea Elo pe perechi, înaintea ghidului general. Păstrează selectorul efectiv și paritatea Basic/Advanced. [Feedback Hard](../feedback/hard.md) · [Protocolul măsurării](hard-ab-elo.md) · [HardRagGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/governance/ai/HardRagGovernanceTest.java)
- **Verdicte distincte.** Urmărește separat corectitudinea mutării, economia de căutare, acceptarea liniei de puzzle, transferul independent și Elo măsurat. Raportează `NOT_MEASURED` până când partidele calificate furnizează dovada Elo Native.
- **EN/RO.** Catalogul comun deține căile, selectorii și identificatorii de verificare în ordine. Ediția deține titlurile și textul localizat. Verificarea perechii compară octeții catalogului și ai retrieverului și include îndrumarea Java și registrul testelor, chiar și pentru o rută consultativă nemapată. [Testele de localizare](../../atf-tests/src/test/java/ro/atf/chess/release/rag/RagLocaleGovernanceTest.java) · [Testele catalogului](../../atf-tests/src/test/java/ro/atf/chess/release/rag/RagRouteCatalogTest.java)
- **Dovezi consultative.** Pilotul LangGraph compară planul JVM exact și recepțiile Surefire originale. Dovezile APK și de platformă au porți de calificare proprii. [Pilotul LangGraph](../../release-tools/README.md#pilotul-langgraph)

## Stocarea dovezilor și căile arhivate

Păstrează data, amprentele sursei, numărătorile și interpretarea în dosarul execuției. Folosește [indexul dovezilor de calibrare](../../artifacts/engine/calibration/README.md) pentru reperele verificate și [procedura de calificare](../release/README.md#calificare-și-publicare) pentru dovezile de release.

Pentru o regresie activă, include cel mai mic istoric rejucabil, comportamentul așteptat și verificarea executabilă. Păstrează patch-urile exploratorii, jurnalele complete și comparațiile neconcludente în arhiva locală de lucru. O observație arhivată revine în feedbackul activ după ce o reproduci pe sursa curentă.

## Limitele verificării

[Guvernanța documentației](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java) verifică navigarea și structura proprietarilor; [guvernanța perechii](../../atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationPairGovernanceTest.java) verifică inventarul EN/RO, structura și destinațiile. Traducerea semantică necesită încă revizie. Componentele trecute nu înseamnă randare Android/Web, calificare APK sau promovarea forței de joc.
