# Indicii și reluarea progresului la probleme

## Pe scurt

Verificările țintite acoperă ce arată fiecare indiciu, ce revine la redeschiderea problemei și când se salvează progresul și punctele.

| Verificare | Comportament observat |
|---|---|
| Indicii și explicație | Indiciul de piesă, indiciul de mutare și redarea sunt disponibile în ordine. Destinațiile legale și opțiunile de promovare se păstrează, iar indiciile așteaptă replica adversarului. |
| Reluare după întrerupere | Capitolul reia problema după ID. Replica prevăzută rămasă în așteptare se aplică o singură dată. O problemă rezolvată redă finalul jucat când salvarea acestuia poate fi folosită. |
| Progres și puncte | O rezolvare primește puncte o singură dată. O scriere refuzată păstrează starea anterioară. După schimbarea catalogului rămân ID-urile rezolvate și selecția salvată a capitolului. |

Executat pe 12 decembrie 2026, pe reviziile de mai jos. Publicarea actualizează ghidurile și adaugă aceste dovezi.

| Ediție | Sursă | JVM | Probe Web controlate |
|---|---|---:|---:|
| Engleză | `6e07ccde2fca032d1835c701984a8d6ef5d1faa1` | 36 trecute | 15 trecute |
| Română | `f1fd8fdc27e5ca3e675cad4c61be3274734dad3e` | 36 trecute | 15 trecute |

Motorul TeaVM compilat pentru verificare a trecut cinci cazuri suplimentare. Acestea acoperă o replică salvată, o salvare Web mai veche, câte o rezolvare din fiecare dintre cele șase capitole și poziții independente pe capitole. Sursele executabile și intrările testelor coincid în ambele revizii, așa că verificarea a folosit un singur build.

Arhiva păstrează rezultatele Surefire și TAP pe ediție, ieșirea TAP a motorului compilat și datele execuției. Copiile publice scurtează căile locale și omit proprietățile Java de execuție. Manifestul include amprentele fișierelor originale și publice și SHA-256 pentru motorul Web.

Rulările observă componentele JVM, probele Web cu date controlate și motorul Web compilat. Aplicația Android instalată și randarea în browser au probele dedicate platformei.

[Arhiva dovezilor](progress-receipts.zip) · [Verificarea problemelor](../../docs/testing/engine/puzzles/verification.md#progresul-problemelor) · [Execuția testelor](../../docs/testing/execution/README.md#pe-scurt)

**SHA-256** `90e36f792490a30008fa178fd003fe117338fd295fc624d4ac5336f9d841bd6c`

## Observații istorice pe Android

Ghidul inițial consemnează instalarea APK-ului 0.10.0 peste 0.9.0 pe API 28. Fiecare observație privește instalarea și catalogul de atunci. [Notele originale de upgrade (EN)](https://github.com/crististefanita/chess/blob/bf9eb9067d2aeb36640845c4e59920d4057df634/docs/testing/android/progress-upgrade.md#historical-upgrade-notes)

| Verificare | Observație din ghidul inițial |
| --- | --- |
| ID-ul problemei și rangul în catalog | `mate-008` s-a redeschis la `23/500`, cu două rezolvări și 20 de puncte. În catalogul vechi era a treia. |
| Progresul și apărarea în așteptare | Profilul a păstrat 105 ID-uri rezolvate, 1.072 de puncte, seria de trei, încercarea asistată și mutarea finală. La deschiderea capitolului Mat în 3 s-a jucat apărarea restantă, iar **Următoarea** a rămas blocată până la mat. |
| Capitol completat | Mat în 1 s-a deschis la `500/500` cu `102/500` rezolvate. **Următoarea** era dezactivată, iar **Precedentă** a deschis `499/500`. |

[Protocolul curent de upgrade semnat](../../docs/testing/android/progress-upgrade.md#proba-de-upgrade-semnat)
