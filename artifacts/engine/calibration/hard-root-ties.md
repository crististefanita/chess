# Recăutarea mutărilor la egalitate în Hard nativ

## Diagnosticul cu fereastră completă

Pentru Pirc am folosit istoricul legal original din [auditul partidelor](hard-game-losses.md). Fiecare dintre cele trei mutări ale Negrului a fost verificată la ambele adâncimi, cu o fereastră completă proaspătă. Valorile sunt pe scara de evaluare a motorului nativ.

| Mutare | H5 exact | H6 exact |
|---|---:|---:|
| `c6b4` | 104 | −101 |
| `c8d7` | 104 | −122 |
| `e7e5` | 104 | −257 |

În bugetul comun de 200.000 de noduri suplimentare, după H5 mai rămăseseră 92.580. Fereastra completă a încheiat `c6b4`, iar căutarea pentru `c8d7` a epuizat bugetul. Candidatul verifică întâi la H6 cele două sau trei mutări aflate la egalitate. O alternativă mai slabă poate încheia cu o limită superioară validă. Candidatul folosește câștigătoarea doar dacă o poate separa de toate alternativele din grup și rezultatul căutării H6 generale nu este disponibil. În Pirc a ales `c6b4` cu același plafon.

În Pirc, verificarea grupului a consumat 86.217 noduri suplimentare. Cele două recăutări forțate cu Stockfish au măsurat pentru `c6b4` un câștig față de `c8d7` de 365‰ la H17 și de 346,5‰ la H19.

## Validarea independentă și A/B

| Măsurare | Rezultat |
|---|---|
| Transferul stabilit în avans | 72 poziții în șase familii. 0 alegeri diferite, cu 0 câștiguri stabile, 0 regresii stabile și 0 regresii critice. |
| Controale cu turnuri | 14 din 14 identice la mutare, adâncime, noduri suplimentare și mutările de vârf. Advanced a avut aceleași rezultate pe controale și pe istoriile de transfer. |
| A/B nativ direct | 16 perechi cu culori inversate. Candidatul are 16 victorii, 4 remize, 12 înfrângeri și 0 partide la plafon. Istoricul mutărilor a diferit în 12 perechi. |
| Variația Elo relativă | +44 Elo, interval 95% între −11 și +100. |
| Costul căutării | Percentila 95 pe aceleași poziții, 200.000 → 200.000 noduri suplimentare. |

Transferul compară cele două mutări în căutări Stockfish 19 pornite la rece, pe același istoric, la adâncimile 17 și 19. O diferență stabilă atinge 50‰ în aceeași direcție la ambele adâncimi. O pierdere de cel puțin 150‰ la ambele praguri este critică. A/B a păstrat aceeași politică adaptivă, limita de 300 de semimutări și perechile complete. Pilotul fix cere un câștig de cel puțin +5 Elo și o limită inferioară pozitivă la 95%, după trecerea controalelor pe poziții. Pilotul a rămas neconcludent pentru promovare. Candidatul rămâne un experiment de diagnostic. [Metoda pe perechi](../../../docs/testing/hard-ab-elo.md)

Auditul retrospectiv a folosit prima mutare diferită pe același istoric în fiecare pereche divergentă. În cele 12 poziții, cea mai mare diferență în valoare absolută la oricare dintre adâncimi a fost de 1,5‰.

Doar cinci dintre cele 72 de poziții de transfer au încheiat H5 la egalitate. Patru s-au încadrat ca dimensiune în grupul verificat. Trei au epuizat bugetul, iar una a rămas la egalitate și la H6. Egalitatea dintre opt mutări a fost în afara regulii testate.

## Următorul diagnostic

În două înfrângeri arhivate, ordinea se inversează fără o egalitate inițială. În Alekhine, diferența dintre mutarea jucată și alternativa Stockfish trece de la +196 la H5 la −57 la H6. În Petroff trece de la +154 la −52. Urmărim prima replică forțantă care produce inversarea și măsurăm o verificare taxată pe familii noi înainte de extinderea grupului de mutări. Dovezile păstrează ambele linii cu fereastră completă.

## Rejucare

[Arhiva de rejucare](hard-root-ties-replay.zip) păstrează cele 32 de PGN-uri, registrele de mutări, scorurile de transfer, schimburile UCI și patch-urile exacte pentru candidat și adaptorul studiului. Manifestul identifică referințele publicate și amprentele claselor. Extrage într-un director temporar, compilează `HardTieStudy.java` și `HardLossStudy.java` din `receipts/` cu dependențele testelor Chess Lab și rulează `ro.atf.chess.calibration.HardTieStudy replay <directorul-study>`. Rejucarea reconstruiește partidele și estimările Elo. Compilează și `PostGameTieAudit.java` și rulează `ro.atf.chess.calibration.PostGameTieAudit replay <directorul-study>` pentru răspunsurile Stockfish din auditul retrospectiv. Candidatul se poate reconstrui separat de adaptor. `PircWindowProbe` reproduce cele șase scoruri native exacte, iar `HardTieControls` verifică eșantionul cu turnuri.

**SHA-256 al arhivei** `75a3c5c83924469c770015271930368ee1220cf2ea5bb24c1a85b6d8303691eb`
