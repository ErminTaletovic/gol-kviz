package ba.golkviz.game.zmajevi

import ba.golkviz.game.zmajevi.ZmajeviTopic.HISTORY
import ba.golkviz.game.zmajevi.ZmajeviTopic.MATCHES
import ba.golkviz.game.zmajevi.ZmajeviTopic.PLAYERS
import ba.golkviz.game.zmajevi.ZmajeviTopic.STAFF

/**
 * Banka pitanja o reprezentaciji BiH. Stanje: decembar 2026.
 * Aplikacija nema internet, pa se nove činjenice dodaju ručno ovdje (i u docs/ZMAJEVI-PITANJA.md).
 * Ulaze samo činjenice potvrđene u više izvora.
 */
object ZmajeviBank {

    val ALL: List<TriviaFact> = listOf(
        // ---------------- Igrači ----------------
        TriviaFact(
            "dzeko_caps", PLAYERS,
            "Koliko je utakmica Edin Džeko odigrao za BiH?",
            "152", listOf("100", "125", "175", "98"),
            "Džeko: 152 utakmice – najviše u historiji BiH!",
        ),
        TriviaFact(
            "dzeko_goals", PLAYERS,
            "Koliko je golova Edin Džeko dao za BiH?",
            "73", listOf("37", "52", "99", "64"),
            "Džeko: 73 gola – najbolji strijelac u historiji BiH!",
        ),
        TriviaFact(
            "dzeko_nick", PLAYERS,
            "Kako navijači zovu Edina Džeku?",
            "Bosanski dijamant", listOf("Bosanski lav", "Plavi zmaj", "Zlatna kopačka"),
            "Edin Džeko je \"Bosanski dijamant\" 💎",
        ),
        TriviaFact(
            "dzeko_farewell", PLAYERS,
            "Protiv koga je Džeko odigrao oproštajnu utakmicu (oktobar 2026)?",
            "Švedska", listOf("Italija", "Poljska", "Rumunija", "Kanada"),
            "Oproštaj 2. 10. 2026: BiH – Švedska 1:1.",
        ),
        TriviaFact(
            "dzeko_captain", PLAYERS,
            "Ko je bio kapiten Zmajeva na SP 2026?",
            "Edin Džeko", listOf("Sead Kolašinac", "Nikola Vasilj", "Haris Tabaković"),
            "Kapiten na SP 2026 bio je Edin Džeko.",
        ),
        TriviaFact(
            "wales_header", PLAYERS,
            "Ko je glavom izjednačio protiv Walesa u baražu?",
            "Edin Džeko", listOf("Haris Tabaković", "Kerim Alajbegović", "Sead Kolašinac"),
            "Džeko je glavom zabio za 1:1 u 86. minuti.",
        ),
        TriviaFact(
            "wales_pen", PLAYERS,
            "Ko je pogodio odlučujući penal protiv Walesa?",
            "Kerim Alajbegović", listOf("Edin Džeko", "Esmir Bajraktarević", "Nikola Vasilj"),
            "Alajbegović je zabio zadnji penal – BiH ide u finale baraža!",
        ),
        TriviaFact(
            "italy_goal", PLAYERS,
            "Ko je zabio za 1:1 protiv Italije u Zenici?",
            "Haris Tabaković", listOf("Edin Džeko", "Kerim Alajbegović", "Sead Kolašinac"),
            "Tabaković je zabio za 1:1 (31. 3. 2026).",
        ),
        TriviaFact(
            "italy_pen", PLAYERS,
            "Ko je pogodio odlučujući penal protiv Italije?",
            "Esmir Bajraktarević", listOf("Edin Džeko", "Haris Tabaković", "Kerim Alajbegović"),
            "Bajraktarević je zabio zadnji penal – idemo na SP! 🇧🇦",
        ),
        TriviaFact(
            "qatar_first", PLAYERS,
            "Ko je dao prvi gol Kataru na SP 2026?",
            "Kerim Alajbegović", listOf("Edin Džeko", "Haris Tabaković", "Esmir Bajraktarević"),
            "Alajbegović je otvorio pobjedu 3:1 protiv Katara.",
        ),
        TriviaFact(
            "mahmic", PLAYERS,
            "Ko je zabio Švicarskoj i Kataru na SP 2026?",
            "Mahmić", listOf("Džeko", "Tabaković", "Kolašinac"),
            "Mahmić je zabio i Švicarskoj i Kataru.",
        ),
        TriviaFact(
            "vasilj", PLAYERS,
            "Na kojoj poziciji igra Nikola Vasilj?",
            "Golman", listOf("Napadač", "Vezni igrač", "Odbrana"),
            "Nikola Vasilj je golman Zmajeva 🧤",
        ),
        TriviaFact(
            "kolasinac", PLAYERS,
            "Gdje na terenu igra Sead Kolašinac?",
            "U odbrani", listOf("Na golu", "U napadu", "Na klupi kao trener"),
            "Sead Kolašinac je iskusni odbrambeni igrač.",
        ),
        TriviaFact(
            "pjanic_iran", PLAYERS,
            "Ko je, uz Džeku, zabio Iranu na SP 2014?",
            "Miralem Pjanić", listOf("Edin Višća", "Sead Kolašinac", "Asmir Begović"),
            "Protiv Irana su zabili Džeko, Pjanić i Vršajević.",
        ),

        // ---------------- Selektor i štab ----------------
        TriviaFact(
            "coach", STAFF,
            "Ko je selektor Zmajeva?",
            "Sergej Barbarez", listOf("Safet Sušić", "Kenan Hasagić", "Edin Džeko"),
            "Selektor je Sergej Barbarez.",
        ),
        TriviaFact(
            "coach_job", STAFF,
            "Šta radi selektor reprezentacije?",
            "Bira igrače i vodi tim", listOf("Sudi utakmice", "Brani gol", "Prodaje karte"),
            "Selektor bira igrače i vodi reprezentaciju.",
        ),
        TriviaFact(
            "gk_coach", STAFF,
            "Ko je trener golmana u reprezentaciji?",
            "Kenan Hasagić", listOf("Sergej Barbarez", "Edin Džeko", "Safet Sušić"),
            "Trener golmana je Kenan Hasagić, i sam bivši golman.",
            hint = "I on je nekad bio golman reprezentacije.",
        ),
        TriviaFact(
            "assistant", STAFF,
            "Ko je jedan od pomoćnika selektora Barbareza?",
            "Mirko Hrgović", listOf("Miralem Pjanić", "Asmir Begović", "Vedad Ibišević"),
            "Pomoćnici selektora su Mirko Hrgović i Zlatan Bajramović.",
        ),
        TriviaFact(
            "barbarez_player", STAFF,
            "Barbarez je kao igrač bio najbolji strijelac lige u kojoj državi?",
            "Njemačka", listOf("Italija", "Španija", "Engleska"),
            "Barbarez je igrao u Njemačkoj (Hamburg) i bio najbolji strijelac lige.",
        ),
        TriviaFact(
            "coach_2014", STAFF,
            "Ko je bio selektor na SP 2014 u Brazilu?",
            "Safet Sušić", listOf("Sergej Barbarez", "Kenan Hasagić", "Edin Džeko"),
            "Na prvo SP 2014 Zmajeve je vodio Safet Sušić.",
        ),
        TriviaFact(
            "squad_size", STAFF,
            "Koliko igrača je selektor smio povesti na SP 2026?",
            "26", listOf("11", "18", "30"),
            "Na SP 2026 svaka reprezentacija vodi 26 igrača.",
            hint = "Više od dvije ekipe po 11 igrača.",
        ),

        // ---------------- Utakmice ----------------
        TriviaFact(
            "italy_score", MATCHES,
            "Kako je BiH pobijedila Italiju na penale (31. 3. 2026)?",
            "4:1", listOf("3:2", "5:4", "4:3", "2:0"),
            "BiH – Italija 1:1, penali 4:1 – idemo na SP!",
        ),
        TriviaFact(
            "italy_city", MATCHES,
            "U kojem gradu je BiH pobijedila Italiju u finalu baraža?",
            "Zenica", listOf("Sarajevo", "Rim", "Mostar", "Tuzla"),
            "Finale baraža igralo se u Zenici, na Bilinom Polju.",
        ),
        TriviaFact(
            "wales_city", MATCHES,
            "Gdje je BiH igrala polufinale baraža protiv Walesa?",
            "Cardiff", listOf("Zenica", "London", "Dublin"),
            "Wales – BiH 1:1 u Cardiffu, a BiH je pobijedila na penale 4:2.",
        ),
        TriviaFact(
            "group_not", MATCHES,
            "Koja reprezentacija NIJE bila u grupi s BiH na SP 2026?",
            "Italija", listOf("Kanada", "Švicarska", "Katar"),
            "Grupa B: Kanada, Švicarska, BiH i Katar.",
        ),
        TriviaFact(
            "first_wc_match", MATCHES,
            "Protiv koga su Zmajevi igrali prvu utakmicu na SP 2026?",
            "Kanada", listOf("Švicarska", "Katar", "SAD"),
            "Prva utakmica: Kanada – BiH 1:1.",
        ),
        TriviaFact(
            "canada_score", MATCHES,
            "Kako je završila utakmica Kanada – BiH na SP 2026?",
            "1:1", listOf("2:0", "0:1", "3:1"),
            "Kanada – BiH 1:1.",
        ),
        TriviaFact(
            "qatar_score", MATCHES,
            "Kako je završila utakmica BiH – Katar na SP 2026?",
            "3:1", listOf("1:1", "2:0", "0:1"),
            "BiH – Katar 3:1, pobjeda!",
        ),
        TriviaFact(
            "points", MATCHES,
            "Koliko bodova su Zmajevi osvojili u grupi na SP 2026?",
            "4", listOf("1", "3", "7"),
            "Pobjeda (3) + neriješeno (1) = 4 boda.",
            hint = "Pobjeda nosi 3 boda, neriješeno 1.",
        ),
        TriviaFact(
            "first_time", MATCHES,
            "Šta su Zmajevi prvi put u historiji uradili na SP 2026?",
            "Prošli grupu", listOf("Osvojili SP", "Igrali finale", "Dali 10 golova"),
            "Prvi put smo prošli grupu na Svjetskom prvenstvu!",
        ),
        TriviaFact(
            "usa", MATCHES,
            "Ko je izbacio BiH sa SP 2026?",
            "SAD", listOf("Kanada", "Brazil", "Švicarska"),
            "SAD – BiH 2:0 u šesnaestini finala.",
        ),
        TriviaFact(
            "hosts", MATCHES,
            "Koje su države organizovale SP 2026?",
            "SAD, Kanada i Meksiko", listOf("Brazil i Argentina", "Katar", "Njemačka i Francuska"),
            "SP 2026 se igralo u SAD-u, Kanadi i Meksiku.",
        ),
        TriviaFact(
            "nations_group", MATCHES,
            "Ko je s BiH u grupi Lige nacija 2026/27?",
            "Švedska, Poljska, Rumunija",
            listOf("Italija, Wales, Kanada", "Švicarska, Katar, SAD", "Brazil, Iran, Nigerija"),
            "Liga nacija, Liga B: Švedska, BiH, Poljska i Rumunija.",
        ),
        TriviaFact(
            "nations_place", MATCHES,
            "Koje mjesto je BiH zauzela u grupi Lige nacija 2026/27?",
            "Drugo", listOf("Prvo", "Treće", "Četvrto"),
            "BiH je druga sa 11 bodova, iza Švedske.",
        ),

        // ---------------- Stadioni i historija ----------------
        TriviaFact(
            "nickname", HISTORY,
            "Kako zovemo našu fudbalsku reprezentaciju?",
            "Zmajevi", listOf("Vatreni", "Orlovi", "Lavovi"),
            "Mi smo Zmajevi! 🐉",
        ),
        TriviaFact(
            "nickname2", HISTORY,
            "Koji je drugi nadimak reprezentacije BiH?",
            "Zlatni ljiljani", listOf("Plavi lavovi", "Zlatne zvijezde", "Crveni đavoli"),
            "Zmajevi se zovu i Zlatni ljiljani.",
        ),
        TriviaFact(
            "stadium", HISTORY,
            "Kako se zove stadion u Zenici gdje igraju Zmajevi?",
            "Bilino Polje", listOf("Koševo", "Tušanj", "Grbavica"),
            "Bilino Polje u Zenici – tvrđava Zmajeva!",
        ),
        TriviaFact(
            "stadium_city", HISTORY,
            "U kojem gradu je stadion Bilino Polje?",
            "Zenica", listOf("Sarajevo", "Mostar", "Banja Luka", "Tuzla"),
            "Bilino Polje je u Zenici.",
        ),
        TriviaFact(
            "colors", HISTORY,
            "Koje su boje reprezentacije BiH?",
            "Plava i žuta", listOf("Crvena i bijela", "Zelena i bijela", "Crna i žuta"),
            "Plava i žuta, kao naša zastava 🇧🇦",
        ),
        TriviaFact(
            "first_wc", HISTORY,
            "Koje godine su Zmajevi prvi put igrali na SP-u?",
            "2014", listOf("1998", "2006", "2022"),
            "Prvo SP: 2014. u Brazilu.",
        ),
        TriviaFact(
            "wc2014_host", HISTORY,
            "U kojoj državi se igralo SP 2014?",
            "Brazil", listOf("Njemačka", "Rusija", "Katar"),
            "SP 2014 se igralo u Brazilu.",
        ),
        TriviaFact(
            "wc2014_win", HISTORY,
            "Koga su Zmajevi pobijedili 3:1 na SP 2014?",
            "Iran", listOf("Argentinu", "Nigeriju", "Brazil"),
            "BiH – Iran 3:1, prva pobjeda na SP-u!",
        ),
        TriviaFact(
            "wc2014_first_goal", HISTORY,
            "Ko je dao prvi gol BiH na nekom SP-u (2014, protiv Argentine)?",
            "Vedad Ibišević", listOf("Edin Džeko", "Miralem Pjanić", "Sergej Barbarez"),
            "Ibišević je dao prvi gol BiH na SP-u.",
        ),
        TriviaFact(
            "wc_count", HISTORY,
            "Koliko puta su Zmajevi igrali na SP-u (do kraja 2026)?",
            "2", listOf("1", "3", "5"),
            "Dva puta: 2014. u Brazilu i 2026. u Americi.",
        ),
    )
}
