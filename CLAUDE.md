# Bosanski Zmaj (ranije GOL!) – upute za Claude

Android igrica (Kotlin + Jetpack Compose) za dijete u 4. razredu (BiH) i 1. razredu muzičke škole
(klavir). Fudbalska tema: tačno = gol, netačno = odbrana golmana; nema kazne, greške se vraćaju.
Predmeti: množenje, dijeljenje, engleski (to be, množina, sat, rečenice), muzika (note, klavijatura,
trajanje, takt, znakovi, sluh, sviranje uz MIDI klavijaturu), Zmajevi (kviz o reprezentaciji BiH). Detalji su u `README.md`.

## Način rada
- Komunikacija i cijeli UI na **bosanskom**; engleski sadržaj ostaje na engleskom.
- Mali koraci: plan → odobrenje → kod → izvještaj (šta je urađeno, šta je sljedeće). Pitati kad nešto nije jasno.
- Korisnik je iskusan (.NET/C#, IT, mreže): kratko i tehnički direktno, bez pretjeranih uputa.
- Svaki korak: unit testovi + vizuelna provjera ekrana (Robolectric render, mali telefon 360×640 dp),
  commit s jasnom porukom, push na `main`, potpisan release APK `GOL-kviz.apk` korisniku.

## Tehnički
- `game/` je čisti Kotlin (logika, generatori pitanja, `Subject`, `ParentReport`); `ui/` Compose; `data/` DataStore;
  `music/`, `english/`, `zmajevi/` podpaketi; `midi/MidiKeyboard.kt` (android.media.midi); `sound/SoundPlayer.kt`.
- Nema INTERNET dozvole, `allowBackup=false` – tako i ostaje.
- Statistika po "činjenici" (ključevi `7x8`, `56:8`, `be:she`, `note:g1`, `play:oda`…); pametno ponavljanje preko `FactStats.weight`.
- Notni zapis: `ui/components/NotationDrawing.kt` (zajedničko crtanje), font `res/font/noto_music.ttf`
  (podskup Noto Music, OFL, `licenses/`). Za nove znakove proširiti podskup (`pyftsubset`).
- Testovi: `./gradlew testDebugUnitTest`. Za render/UI testove koristi se odvojena kopija projekta
  s Robolectricom (nije u repozitoriju, da projekat ostane lagan).
- Brend: `ui/components/Brand.kt`, slike zmaja u `res/drawable-nodpi/`, moderni stil kroz `GlassCard`/`GlassButton`/`HintBox`,
  font naslova Baloo 2 (OFL). ID `ba.golkviz` i APK ime `GOL-kviz.apk` se NE mijenjaju (nadogradnja, link).
- Verzija u `app/build.gradle.kts` (`versionCode` +1 za svaku isporuku).
- Zmajevi: banka `game/zmajevi/ZmajeviBank.kt` + pregled `docs/ZMAJEVI-PITANJA.md` (držati usklađeno).
  Samo činjenice potvrđene u više izvora; nesigurne (novi kapiten poslije Džeke, ime Lukića – gol Kanadi,
  treći golman na SP) čekaju potvrdu korisnika.

## Release i distribucija
- Footer s imenima: lokalni `razred.properties` (gitignore, kao ključ) → BuildConfig. Imena NE stavljati u kod.
- Release ključ **nije u repozitoriju**; `keystore.properties` (u `.gitignore`) ga čita. Ključ čuva vlasnik.
  `app/debug.keystore` je samo za probne verzije.
- Viber ne prima `.apk` → dijeli se link na GitHub Release; APK se prilaže pod imenom `GOL-kviz.apk`
  (`…/releases/latest/download/GOL-kviz.apk`).
- 2027: Google verifikacija programera – treba otvoriti besplatni "limited distribution" nalog.

## Otvoreno
- v3.4 (automatski "dalje") je na `main` i izgrađen; korisnik treba objaviti release `v3.4` s fajlom `GOL-kviz.apk`
  (sesija ne smije praviti releaseove – proxy vraća 403), pa provjeriti link bez prijave.
- Nova sesija/kontejner: vratiti `keystore.properties` + `.jks` (kopija kod korisnika) i napraviti `razred.properties`
  (posveta + autor, vidi `.example`), inače release nije potpisan i nema footera.
- Čeka se USB-MIDI kabl (Farfisa TK 78, okrugli MIDI OUT) za prvi stvarni MIDI test.
- Čeka se povratna informacija o nazivima (polovinka/polovina, korona/fermata, rade li ♯ ♭) i tempu.
