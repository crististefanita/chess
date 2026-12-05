# Ciclul documentației și al dovezilor

[Regulile de redactare și navigare](../governance/README.md) dețin forma documentelor; acest ghid deține ciclul și autoritatea informației.

## Scop și autoritate

Folosiți sursa live pentru comportament, un document proprietar pentru contract, o gardă executabilă pentru verificare și dovezi originale pentru execuție. Un raport generat, o structură tradusă sau o citare RAG consultativă nu înlocuiește altă verigă a acestui lanț.

| Informație | Proprietar | Întrebarea reviziei |
|---|---|---|
| Intrarea în produs și descărcări | README-ul proiectului | Găsește utilizatorul jocul curent fără zgomot intern de testare? |
| Comportament stabil și granițe | Ghidul arhitecturii, tablei sau release-ului | Ce sursă și gardă implementează contractul? |
| Acceptare neîndeplinită | Feedbackul domeniului | Ce mai eșuează, cine deține problema și ce observație o închide? |
| Execuții și experimente respinse | Fixture portabil în proiect sau dovezile ediției | Ce sursă, setări, aserțiuni și limite susțin verdictul? |

## Ciclul feedbackului

Înainte de eliminarea unui ToDo, comparați sursa live, testul proprietar și ghidul tehnic. Păstrați criteriile neîndeplinite și acceptarea parțială. Mutați doar comportamentul reutilizabil la proprietarul normativ; păstrați dovezile originale în colecția identificată. Un checklist completat sau o recepție cu stare închisă nu rămâne în backlogul activ.

[FeedbackLifecycleTest](../../atf-tests/src/test/java/ro/atf/chess/FeedbackLifecycleTest.java), local consumatorului, adaptează practica J0. Respinge stări/checklisturi explicit încheiate în ambele limbi și păstrează linia sursă în diagnostic. Acceptă eșecuri deschise și exemple între delimitatoare de cod. Nu decide dacă un defect al motorului sau interfeței a fost reparat efectiv.

Păstrați [procedura de diagnostic Native](native-diagnostics.md) independentă de orice rulare. Puneți ID-urile cazurilor, liniile, consumul și verdictele în datele testului responsabil. Legați testul de criteriul deschis de acceptare.

## Autoritatea Hard și RAG

Schimbările fișierelor/politicilor Hard cunoscute trebuie să citeze [prioritățile curente](../feedback/hard.md), admiterea componentelor/transferului și Elo pereche din [protocolul măsurării](hard-ab-elo.md). Gărzile generice ale tablei sunt insuficiente pentru planificare. [HardRagGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/HardRagGovernanceTest.java) acoperă căi reale, deduplicare, amprentele surselor și negative cu proprietari absenți.

RAG rămâne consultativ: alege documentația, nu un test trecut sau un motor promovat. Separați corectitudinea mutării, economia de lucru, acceptarea traseului puzzle-ului, transferul independent și Delta Elo măsurat. Păstrați selectorul efectiv și paritatea Basic/Advanced. Fără partide noi calificate rezultatul este NOT_MEASURED; nici bugetul mărit, nici ratingul Stockfish nu furnizează Elo Native.

Metadatele localizate din afara Markdown cer și ele verificarea EN/RO, inclusiv îndrumarea Java și registrul tradus al schimbării testelor. RAG reutilizează inventarul de fișiere localizate al porții perechii. [RagLocaleGovernanceTest](../../atf-tests/src/test/java/ro/atf/chess/RagLocaleGovernanceTest.java) păstrează obligația chiar dacă fișierul nu are încă rută consultativă revizuită; codul comun obișnuit nu devine cod tradus.

Catalogul comun RAG deține selectorii, căile documentelor și identificatorii de verificare în ordine. Textul ediției furnizează titlurile și proza, cu un substituent pentru fiecare identificator. Verificarea perechii compară octeții catalogului și ai retrieverului în ambele ramuri. Testele resping un substituent lipsă și verifică respingerea unei schimbări de responsabil sau de comandă într-o singură ediție. [Catalog](../../release-tools/src/main/java/ro/atf/chess/release/RagRouteCatalog.java) · [Testele catalogului](../../atf-tests/src/test/java/ro/atf/chess/release/RagRouteCatalogTest.java)

[Pilotul opțional LangGraph](../../release-tools/README.md#pilotul-langgraph) revizuiește selecția JVM exactă și XML-urile Surefire originale. Calificarea verifică dovezile APK și de platformă. Rezultatul planificării lasă criteriile deschise la responsabilii lor.

## Stocarea dovezilor și căile arhivate

Laboratorul local găzduiește buildurile și colectează PGN, UCI și Extent pe durata analizei. Pentru o problemă activă, comiteți cel mai mic istoric rejucabil, comportamentul așteptat, contraexemplul și recepția oracolului sau raportul din proiect fixat pe sursă. Dovezile de release calificate urmează catalogul edițiilor.

Folosiți arhivele locale pentru recuperare și comparație istorică. O sarcină nouă cere reproducere pe sursa curentă. Înregistrați selectorul executabil la proprietarul din proiect înainte de a trata observația drept regresie deschisă.

## Limitele verificării

[Guvernanța documentației](../../atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java) verifică navigarea și structura proprietarilor; [guvernanța perechii](../../atf-tests/src/test/java/ro/atf/chess/DocumentationPairGovernanceTest.java) verifică inventarul EN/RO, structura și destinațiile. Traducerea semantică necesită încă revizie. Componentele trecute nu înseamnă randare Android/Web, calificare APK sau promovarea forței de joc.
