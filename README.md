# Bosanski Zmaj – učite uz BiH zmajeve

(Ranije „GOL!“; ID aplikacije `ba.golkviz` i ime fajla `GOL-kviz.apk` ostaju zbog nadogradnje i linka.)

Android aplikacija (Kotlin + Jetpack Compose) za vježbanje tablice množenja kroz fudbalsku igru.
Bez interneta, bez naloga, bez reklama. Napredak se čuva samo na telefonu.

## Šta se pamti
- otključane tablice i tačnost zadnjih rundi
- golovi danas (sutra se broji od nule)
- zvuk uključen/isključen
- za svaki račun: koliko puta je postavljen i koliko puta promašen (za pametno ponavljanje)

Aplikacija nema dozvolu za internet, a `allowBackup="false"` sprječava i kopiranje u Google backup.
Brisanje napretka: *Postavke telefona → Aplikacije → GOL! → Pohrana → Obriši podatke*.

## Struktura

```
app/src/main/java/ba/golkviz/
├── MainActivity.kt          ulazna tačka
├── game/                    logika igre: čisti Kotlin, bez Androida
│   ├── Question.kt          model pitanja (zajednički za sve predmete)
│   ├── QuestionGenerator.kt interfejs izvora pitanja
│   ├── Subject.kt           predmeti (množenje, dijeljenje) i njihovi generatori
│   ├── MultiplicationGenerator.kt  pitanja iz tablice množenja (s pametnim ponavljanjem)
│   ├── DivisionGenerator.kt pitanja dijeljenja (56 : 8 = ?)
│   ├── ParentReport.kt      brojke za roditeljski ekran
│   ├── FactStats.kt         pokušaji/promašaji po računu i težina za ponavljanje
│   ├── Distractors.kt       "pametni" netačni ponuđeni odgovori
│   ├── Hints.kt             pomoć: trik, ne rezultat
│   ├── Round.kt             pravila runde (5 golova, greške se vraćaju)
│   ├── PenaltyShootout.kt   bonus penal-serija
│   ├── english/             engleski: to be, množina, telling the time, rečenice
│   ├── music/               muzika: note, klavijatura, trajanje, takt, znakovi, sluh, melodije
│   ├── zmajevi/             kviz o reprezentaciji BiH (banka pitanja)
│   └── Progress.kt          otključavanje tablica
├── data/                    lokalno spremanje napretka (samo na telefonu)
│   ├── SavedData.kt         šta se pamti + interfejs ProgressStore
│   ├── SaveCodec.kt         čitljiv zapis statistike: "7x8:5:2;6x9:3:1"
│   └── DataStoreProgressStore.kt  spremanje preko Jetpack DataStore
├── sound/SoundPlayer.kt     zvukovi gola, odbrane i pehara, ton klavira
├── midi/MidiKeyboard.kt     prava klavijatura preko MIDI-ja
└── ui/
    ├── GolKvizApp.kt        navigacija između ekrana
    ├── theme/               boje i fontovi
    ├── components/          dugmad, brojčanik, kružići golova, scena s golmanom,
    │                        konfeti, pehar, animacija "iskakanja"
    └── screens/             Početni, Pitanje, Gol, Promašaj, Pehar
tools/generate_sounds.py     pravi zvukove u app/src/main/res/raw (sintetizovani, bez licenci)
```

Verzije biblioteka su na jednom mjestu: `gradle/libs.versions.toml`.

## Pokretanje na telefonu

### 1. Instaliraj Android Studio
Preuzmi s https://developer.android.com/studio i instaliraj sa zadanim opcijama.
Pri prvom pokretanju Studio sam preuzme Android SDK.

### 2. Otvori projekat
`File → Open` → izaberi folder `gol-kviz`. Sačekaj da završi „Gradle sync“ (prvi put traje
nekoliko minuta). Ako Studio ponudi nadogradnju Gradle/AGP verzije, može se prihvatiti.

### 3. Pripremi telefon (jednom)
1. `Postavke → O telefonu` → tapni **7 puta** na **Broj verzije** (kod Samsunga:
   `O telefonu → Informacije o softveru → Broj verzije`).
2. U `Postavke → Opcije za programere` uključi **USB otklanjanje grešaka** (USB debugging).

### 4. Pokreni
- **Kablom:** poveži telefon USB kablom i na telefonu potvrdi „Dozvoli USB otklanjanje grešaka“.
  U Studiju gore izaberi telefon i klikni zeleni ▶ **Run**.
- **Bez kabla (Android 11+):** u opcijama za programere uključi **Bežično otklanjanje grešaka**.
  U Studiju: `Device Manager → Pair Devices Using Wi-Fi` i skeniraj QR kod telefonom
  (računar i telefon moraju biti na istoj Wi-Fi mreži).

Aplikacija se instalira kao „GOL!“ i ostaje na telefonu i kad isključiš kabl.

### Alternativa: APK fajl
`Build → Build App Bundle(s) / APK(s) → Build APK(s)`. Fajl je u
`app/build/outputs/apk/debug/app-debug.apk`. Prebaci ga na telefon i otvori
(telefon će tražiti dozvolu za instalaciju iz nepoznatih izvora).

## Razredna verzija (dijeljenje APK-a preko Vibera)
- Pri prvom pokretanju aplikacija pita **Djevojčica / Dječak**, pa su tekstovi u pravom rodu
  („Pobijedila/Pobijedio si!“). Može se promijeniti na roditeljskom ekranu.
- Tekst nagrade bira roditelj (zadano: „po dogovoru s roditeljima“).
- Uputstvo za roditelje: [`docs/UPUTSTVO-ZA-RODITELJE.md`](docs/UPUTSTVO-ZA-RODITELJE.md).
- **Viber ne dozvoljava slanje `.apk` fajlova**, pa se u grupu šalje link na GitHub Release
  (repozitorij mora biti javan). Za novu verziju: *Releases → Draft a new release*, tag `v1.8`…,
  priloži APK pod **istim imenom `GOL-kviz.apk`** – tada link
  `https://github.com/ErminTaletovic/gol-kviz/releases/latest/download/GOL-kviz.apk`
  uvijek vodi na najnoviju verziju.

### Release build i ključ
Razredna verzija se potpisuje **privatnim release ključem** koji **nije u repozitoriju**:
1. Ključ (`gol-kviz-release.jks`) i lozinke čuvaj na sigurnom (USB + upravitelj lozinki).
   **Ako se ključ izgubi, nova verzija se ne može instalirati preko stare** – svi bi morali
   brisati aplikaciju i izgubili bi napredak.
2. Kopiraj `keystore.properties.example` u `keystore.properties` (u `.gitignore`) i upiši putanju i lozinke.
3. `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`.
   U Android Studiju: *Build → Generate Signed App Bundle / APK…* s istim ključem.
4. Prije svakog dijeljenja povećaj `versionCode` u `app/build.gradle.kts`.

`app/debug.keystore` je samo za probne (debug) verzije kod kuće. Debug i release verzija imaju
različit potpis, pa prelazak s jedne na drugu traži jednom brisanje aplikacije.

## Unit testovi
Testovi logike igre su u `app/src/test/`. U Studiju: desni klik na folder `test` → **Run Tests**.
Iz terminala: `./gradlew testDebugUnitTest`.

## Pravila koja se lako mijenjaju
- Redoslijed tablica, broj rundi i prag za otključavanje: `Progress.kt` (`TABLE_GROUPS`, `ROUNDS_TO_UNLOCK`, `UNLOCK_ACCURACY`)
- Broj golova u rundi i razmak prije ponavljanja greške: `Round.kt` (`goalsToWin`, `retryGap`)
- Koliko često se upisuje broj: `MultiplicationGenerator.kt` (`typingChance`)
- Koliko jače se ponavljaju teški računi: `Repetition` u `FactStats.kt` (bira roditelj u aplikaciji)

## Dijeljenje
Dugme „Dijeljenje“ na početnom ekranu. Dijeljenje je obrnuto množenje: iz 7 × 8 = 56 nastaje
**56 : 8 = ?**, gdje je djelilac tablica koju dijete uči (uvijek bez ostatka). Pomoć povezuje s
množenjem („8 × ? = 56“). Koristi tablice otključane kroz množenje, a runde dijeljenja ne
otključavaju nove tablice. Ima svoju statistiku (`56:8`) i pametno ponavljanje.

## Engleski
Dugme „Engleski“ na početnom ekranu otvara kratku lekciju na bosanskom i dvije teme:
- **to be**: „She ___ at school.“ → am / is / are (pomoć: „she = ona → jedna osoba → is“)
- **množina**: „one box → two ___“ → boxes (pomoć s pravilom i prevodom riječi)
- **telling the time**: nacrtan sat i „What time is it?“ → o'clock, quarter past, half past,
  quarter to (pomoć upozorava: half past three = kod nas „pola četiri“). Kad savlada četvrtine
  (16+ odgovora, 80 %+ tačnih), sami se otključavaju i oblici s 5 minuta: ten past, twenty to…
- **kratke rečenice**: riječi su izmiješane, dijete ih tapa pravim redom; pomoć je prevod
  („Na bosanskom: Igramo fudbal poslije škole.“). U penal-seriji ima 25 s umjesto 10.

Rečenice i riječi su u `game/english/` (`ToBeGenerator.SUBJECTS`, `COMPLEMENTS`,
`PluralGenerator.NOUNS`, `TimeGenerator`, `SentenceGenerator.SENTENCES`) – nove se dodaju jednim redom. Pametno ponavljanje radi i ovdje
(statistika `be:she`, `pl:child`, `time:half`, `sent:…`). Engleske runde ne otključavaju tablice množenja.

## Muzika (1. razred muzičke škole, klavir)
Dugme „Muzika 🎹“ na početnom ekranu, s kratkom lekcijom i dvije teme:
- **Note na linijama** (violinski ključ, c1–c2): nacrtana nota → izaberi naziv ili tapni tipku.
  Pomoć: položaj note i „Linije odozdo: E G H D F, praznine: F A C E“.
- **Klavijatura**: „Tapni D!“, pomoć prema crnim tipkama (grupe od 2 i 3).
- **Trajanje nota i pauza**: nacrtan znak → „Kako se zove?“ (cijela nota, polovinka, polovinka
  s tačkom, četvrtinka, osminka, pauze) ili „Koliko dobi traje?“ (4, 3, 2, 1, ½).
- **Takt**: „Koja je mjera?“ (2/4, 3/4, 4/4 – saberi dobe) i „Koja nota nedostaje?“ (takt s „?“).
  Dugme „🔊 Poslušaj ritam“ odsvira takt (tempo 100, jedna doba = 0,6 s).
- **Muzički znakovi** (16): ključevi, taktna i završna crta, ponavljanje, povisilica/snizilica/
  razrješilica, p/mf/f, crescendo/decrescendo, korona, staccato, legato → „Kako se zove?“ ili
  „Šta znači?“; netačni odgovori iz iste grupe.
- **Sluh**: telefon sam odsvira tonove (i kad je zvuk isključen), dugme „🔊 Ponovo“ –
  „Je li drugi ton viši, niži ili isti?“ i „Kuda ide melodija?“ (gore, dolje, gore pa dolje…).
- **Sviraj uz klavijaturu**: 5 melodija bez autorskih prava (Blistaj zvijezdo mala, Bratec Martin,
  Marija i janje, Oda radosti, Zvončići), c1–c2. Note na linijama, tekuća tipka svijetli;
  tačna nota (s ekrana ili s prave klavijature) ide dalje, greške se broje. Bez greške = GOL.
  „🎵 Sviraj sa mnom“ pomjera oznaku u tempu (80) za sviranje bez kabla, na kraju dijete
  samo kaže kako je išlo. Melodije su u `game/music/Melodies.kt`.

### Prava klavijatura (MIDI)
`midi/MidiKeyboard.kt` koristi `android.media.midi`: klavijatura se prepozna sama čim se
uključi (npr. Farfisa TK 78 → MIDI OUT → USB-MIDI kabl → OTG adapter → telefon), bez interneta
i posebnih dozvola. Prihvata Note On na bilo kojem kanalu; nota se priznaje u bilo kojoj
oktavi. Parser (`MidiNoteParser`) podržava running status i preskače sve ostalo.

Klavijatura na ekranu svira ton (jedan sintetizovani uzorak klavira, `piano_c4.wav`, podešen
na svaku visinu). Nazivi nota **C D E F G A H** ili **do re mi** – bira roditelj. Kod promašaja
se pokaže tačna tipka i odsvira tačna nota. Statistika: `note:g1`, `key:d1`, `dur:QUARTER`, `takt:3/4`, `takt:fill`, `sign:SHARP`, `ear:step`, `play:oda`.

Violinski ključ se crta fontom **Noto Music** (SIL Open Font License 1.1, `licenses/NotoMusic-OFL.txt`);
u aplikaciji je samo podskup sa znakovima ključeva, pauza, predznaka i korone (`res/font/noto_music.ttf`).


## Zmajevi – kviz o reprezentaciji
Široko dugme „🐉 Zmajevi“ na početnom ekranu. Teme: Igrači, Selektor i štab, Utakmice (baraž, SP 2026,
Liga nacija), Stadioni i historija, plus „Sve izmiješano“. Pitanja su u stalnoj banci
`game/zmajevi/ZmajeviBank.kt` (stanje: decembar 2026; ulaze samo činjenice potvrđene u više izvora),
pregled svih pitanja je u `docs/ZMAJEVI-PITANJA.md`. Statistika po pitanju (`bih:stadium`), pa
pametno ponavljanje i penal-serija rade kao kod drugih predmeta.

Novo pitanje: dodaj `TriviaFact` u banku (jedinstven `id`, tačan odgovor, bar 3 netačna,
kratko objašnjenje) i ažuriraj `docs/ZMAJEVI-PITANJA.md`. Testovi u `ZmajeviTest` provjeravaju dužine i ispravnost.

## Automatski dalje
Nakon gola (i nakon penala) igra sama ide dalje za 5 sekundi (`AUTO_NEXT_SECONDS` u `ui/components/AutoNext.kt`),
a može se i tapnuti ranije: traka iznad dugmeta se prazni, na dugmetu piše „DALJE · 4“. Zadnji gol (→ pehar),
zadnji penal (→ rezultat) i ekran odbrane („Zapamti: …“) ostaju na klik.

## Penal-serija (bonus)
Nakon pehara dugme „PENALI ⚽“: 5 penala, svaki je pitanje s ponuđenim odgovorima i tajmerom
od 10 sekundi (`PenaltyShootout.SECONDS_PER_KICK`). Tačno na vrijeme = gol, inače golman brani.
Golovi iz serije se broje u „golove danas“; netačan odgovor ulazi u statistiku računa,
a isteklo vrijeme ne (može biti samo nepažnja).

## Ime djeteta
Pri prvom pokretanju upisuje se ime i prezime (nije obavezno) i bira djevojčica/dječak. Ime se vidi u
pozdravu na početnom ekranu („Zdravo, Ana! 🐉“) i na peharu („BRAVO, ANA!“), a puno ime na roditeljskom
ekranu, gdje se može i promijeniti. Čuva se samo u DataStore-u na telefonu (nema interneta, nije u kodu).

## Roditeljski ekran
Dugme „👤 Roditelji“ gore lijevo na početnom ekranu. Prvi put se pravi PIN od 4 cifre (dvaput isti),
kasnije se upisuje. Nakon 3 pogrešna pokušaja otključavanje je blokirano 30 sekundi.
Na telefonu se čuva samo hash PIN-a (`data/Pin.kt`).

Ekran pokazuje otključane tablice, tačnost po tablici i najteže račune, a postavke su:
trajanje nagrade (5–30 min), jačina pametnog ponavljanja (isključeno / normalno / jako),
promjena PIN-a i brisanje napretka (postavke i PIN ostaju).

Zaboravljen PIN: *Postavke telefona → Aplikacije → GOL! → Pohrana → Obriši podatke* (briše i napredak).

## Pametno ponavljanje
Svaki račun ima težinu `1 + 4 × promašaji / (pokušaji + 2)`. Račun s težinom 3 dolazi tri puta
češće od novog ili savladanog. Primjer: 7 × 8 promašen 2 od 5 puta → težina 2,1. Kad ga dijete
počne pogađati, težina sama opada (2 od 22 → 1,4). Unutar runde i dalje važi: promašen račun se
vraća nakon 2 druga pitanja.

## Početni ekran
Odozgo: animirani zmaj preko cijele širine
(`ui/components/DragonHero.kt`: slika se crta neizmijenjena, a plamen, sjaj oka i iskre su poseban sloj),
kartica **NEXT** sa sljedećom utakmicom i odbrojavanjem, ime i moto, golovi i tablice, predmeti, footer.

- Sljedeća utakmica: `game/Matches.kt` (`Matches.NEXT`). Aplikacija nema internet, pa se nakon utakmice
  podaci mijenjaju ručno; kartica NEXT sama nestane dan poslije utakmice.
- Footer (posveta razredu i autor): lokalni `razred.properties` (UTF-8, nije na GitHubu, primjer u
  `razred.properties.example`) → `BuildConfig.FOOTER_DEDICATION` / `FOOTER_AUTHOR`. Bez fajla footer se ne prikazuje.

## Zvukovi
Zvukovi su generisani programski (`tools/generate_sounds.py`, treba Python i numpy). Za promjenu
uredi skriptu i pokreni `python3 tools/generate_sounds.py`. Možeš i staviti svoje `.wav`/`.ogg`
fajlove s istim imenima (`goal`, `save`, `win`) u `app/src/main/res/raw/`.

## Brzo testiranje bez telefona
U Studiju otvori bilo koji fajl iz `ui/screens/` i klikni **Split/Design**: vidiš pregled ekrana
(`@Preview`) bez pokretanja aplikacije.

## Izgled i brend
- Ime i moto: `ui/components/Brand.kt` (`Brand.NAME`, `Brand.MOTTO`); ime aplikacije u `res/values/strings.xml`.
- Zmaj: `res/drawable-nodpi/zmaj_banner.webp` (originalna slika, puna rezolucija), `zmaj_icon.webp` (glava, avatar)
  i `ic_launcher_zmaj.webp` (ikona aplikacije, 432 px, adaptivna maska). Prikaz s `FilterQuality.High`.
- Moderni stil (po mockupu): tamnozelena podloga, kartice s tankim rubom (`GlassCard`), staklena dugmad
  (`GlassButton`), napredak u segmentima (`GoalDots`), pomoć u žutom okviru (`HintBox`).
- Font naslova: **Baloo 2** (SIL OFL 1.1, `licenses/Baloo2-OFL.txt`), podskup Latin + Latin Extended (č ć š ž đ),
  težine 700 i 800 (`res/font/baloo2_*.ttf`).
