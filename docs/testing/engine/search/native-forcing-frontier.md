# Verificarea unei linii la limita căutării

[Diagnostic Native](../../native-diagnostics.md) · [Verificarea puzzle-urilor](../puzzles/hard-puzzle-study.md)

## Domeniu

O căutare poate găsi prima mutare corectă și își poate opri explicația înaintea unei replici decisive. Rejoacă linia afișată înainte să verifici adâncimea la care s-a oprit motorul.

```mermaid
flowchart LR
    accTitle: Verifică ultima poziție din linie
    accDescr: Rejoacă linia. Dacă se termină cu șah, examinează replicile legale. Verifică orice schimbare pe poziții noi.
    A["Linia afișată"] -->|rejoacă| B["Ultima poziție"]
    B -->|dacă e șah| C["Replici legale"]
    C -->|compară| D["Verificare separată"]
```

<details>
<summary><strong>Legendă — legalitate și adâncime</strong></summary>

- Ultima poziție include istoricul original al mutărilor, culoarea la mutare și regulile aplicabile.
- În șah, enumeră toate replicile legale, inclusiv mutările liniștite. O replică legală poate infirma continuarea afișată chiar dacă prima mutare este solidă.
- Pentru o schimbare de căutare, taxează lucrul suplimentar în bugetul testat și consemnează iterațiile incomplete.

</details>

<details>
<summary><strong>Referințe — verificări de componentă</strong></summary>

- [NativeFrontierRegressionTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/NativeFrontierRegressionTest.java)
- [TacticalFrontierCheckTest](../../../../atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/TacticalFrontierCheckTest.java)

</details>

## Calificare

Compară mutările candidate la aceeași adâncime completă, apoi verifică linia împotriva replicilor libere cu un motor independent. Folosește ambele culori și păstrează ca martori un sacrificiu corect și o apărare liniștită. Dacă o continuare legală diferă de catalog, verifică sursa și obiectivul puzzle-ului. [Diagnostic Native](../../native-diagnostics.md#schimbul-la-orizontul-nominal) · [Curarea puzzle-urilor](../../../board/quest-curation.md)

Evaluează separat prima mutare, traseul complet și forța de joc. Confirmă transferul pe familii noi înainte de a trage o concluzie din partidele pe perechi. [Metoda pe perechi](../../hard-ab-elo.md)
