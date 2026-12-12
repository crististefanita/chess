# Verificarea lecțiilor de deschidere și a tablei de analiză

## Pe scurt

Verificările urmăresc o lecție de la alegerea ei în catalog și redarea unei variante de pe tabla de analiză.

| Verificare | Comportament observat |
|---|---|
| Alegi lecția și culoarea | Același catalog funcționează în ambele limbi și pentru ambele culori. O mutare legală din afara lecției păstrează pasul curent. Indiciul și replica urmează linia predată. |
| Consulți mutările jucate | Consultarea istoricului pune replica în așteptare. **Înapoi** păstrează pasul curent. **Rejoacă de aici** reia exercițiul din poziția aleasă. |
| Urmărești o variantă și revii | Redarea are propriul pas. La închidere se refac poziția inițială, pasul selectat în istoric și linia de studiu. O mutare alternativă schimbă studiul și păstrează sursa lui. |

Verificările au rulat pe 12 decembrie 2026, pe reviziile de mai jos.

| Ediție | Sursă | JVM | Web cu date controlate |
|---|---|---:|---:|
| Engleză | `86f1971851b18b32a646acab45d576b013c65711` | 39 trecute | 47 trecute |
| Română | `d35e0e877b9d16510c96c75d0ea1877d9f208ac4` | 39 trecute | 47 trecute |

Au trecut trei probe pe o compilare TeaVM nouă. Acoperă lecțiile de deschidere, tabla de analiză deschisă separat și analiza pornită dintr-o poziție existentă. Edițiile împart codul executabil și datele de test, astfel că probele au folosit aceeași compilare. Cele șase diagrame modificate s-au afișat la o lățime mobilă de 360 de pixeli CSS.

Arhiva include rezultatele Surefire și TAP pentru fiecare ediție, ieșirea motorului Web compilat, raportul de afișare a diagramelor și manifestul. Copiile publice omit proprietățile de rulare Java și scurtează căile locale. Manifestul consemnează amprentele fișierelor și SHA-256 al motorului compilat.

[Arhiva dovezilor](openings-analysis-receipts.zip) · [Alege o lecție](../../docs/board/openings.md#alege-o-lecție) · [Urmărește o variantă și revino](../../docs/board/README.md#urmărește-o-variantă-și-revino)

**SHA-256** `9e074b62d637226efab6c655a26d2b6021b299486da11dd9df4fa313c74545da`
