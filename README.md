# Club Sportiv – aplicație Android (Java)

Tema: **Club sportiv – evidența membrilor, antrenamentelor și abonamentelor.**

## Deschidere
1. Android Studio → **File → Open** → alegeți folderul `ClubSportiv`.
2. Așteptați Gradle Sync (descarcă singur Gradle 8.7 și bibliotecile).
3. Run ▶ pe emulator sau telefon (minSdk 24, Android 7.0+).

## Ecrane (Activity)
| Activity | Ce face |
|---|---|
| `MainActivity` | Lista membrilor (ListView cu imagini), căutare (EditText), filtru pe sport (Spinner), statistică (TextView), meniu (Adaugă / Statistica / Despre), meniu contextual (Modifică / Șterge) |
| `EditMemberActivity` | Adăugare / modificare: EditText, Spinner, RadioGroup, CheckBox, DatePickerDialog, SeekBar, Switch, validare, calcul preț, returnează rezultat (`setResult`) |
| `DetailActivity` | Primește datele prin `Intent` (`putExtra`), afișează detaliile, ImageView, ProgressBar (cât s-a consumat din abonament), zile rămase, reînnoire, modificare, ștergere cu AlertDialog |

Treceri: Main → Detail (click pe membru), Main → Edit (buton / meniu / meniu contextual), Detail → Edit. Toate cu `startActivityForResult` + `onActivityResult`.

## Baza de date SQLite (`club_sportiv.db`)
Tabela `members`:
`_id INTEGER PK, name TEXT, phone TEXT, age INTEGER, sport TEXT, subscription TEXT, start_date TEXT, sauna INTEGER, personal_trainer INTEGER, trainings_per_week INTEGER, active INTEGER`

La prima pornire se adaugă 4 membri fictivi. Datele rămân după repornirea aplicației.

## Calcule
- Costul abonamentului: preț sport × luni (−10% trimestrial, −20% anual) + saună + antrenor.
- Data expirării și zilele rămase; preț pe un antrenament.
- Pe ecranul principal: număr membri, activi, suma totală; în meniul Statistica: membri pe sport și antrenamente pe săptămână.

## Validare
Nume obligatoriu (min. 3 caractere), telefon `0XXXXXXXX`, vârsta 6–90.
