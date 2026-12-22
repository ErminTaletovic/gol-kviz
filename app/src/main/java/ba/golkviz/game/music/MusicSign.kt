package ba.golkviz.game.music

/** Grupe znakova: netačni ponuđeni odgovori dolaze iz iste grupe, da se znakovi stvarno razlikuju. */
enum class SignGroup { CLEF, BARLINE, ACCIDENTAL, DYNAMICS, ARTICULATION }

/** Muzički znakovi iz 1. razreda: naziv i šta znači (kratko, za dijete; najviše 30 znakova da stane u dugme). */
enum class MusicSign(val title: String, val meaning: String, val group: SignGroup) {
    TREBLE_CLEF("violinski ključ", "desna ruka – visoki tonovi", SignGroup.CLEF),
    BASS_CLEF("bas ključ", "lijeva ruka – niski tonovi", SignGroup.CLEF),
    BARLINE("taktna crta", "odvaja takt od takta", SignGroup.BARLINE),
    FINAL_BARLINE("završna crta", "kraj kompozicije", SignGroup.BARLINE),
    REPEAT("znak ponavljanja", "ponovi taj dio još jednom", SignGroup.BARLINE),
    SHARP("povisilica", "povisi notu za pola stepena", SignGroup.ACCIDENTAL),
    FLAT("snizilica", "snizi notu za pola stepena", SignGroup.ACCIDENTAL),
    NATURAL("razrješilica", "poništava povisilicu/snizilicu", SignGroup.ACCIDENTAL),
    PIANO("piano (p)", "tiho", SignGroup.DYNAMICS),
    MEZZO_FORTE("mezzoforte (mf)", "srednje glasno", SignGroup.DYNAMICS),
    FORTE("forte (f)", "glasno", SignGroup.DYNAMICS),
    CRESCENDO("crescendo", "postepeno sve glasnije", SignGroup.DYNAMICS),
    DECRESCENDO("decrescendo", "postepeno sve tiše", SignGroup.DYNAMICS),
    FERMATA("korona (fermata)", "zadrži notu duže", SignGroup.ARTICULATION),
    STACCATO("staccato", "kratko i odvojeno", SignGroup.ARTICULATION),
    LEGATO("legato (luk)", "povezano, bez prekida", SignGroup.ARTICULATION),
}
