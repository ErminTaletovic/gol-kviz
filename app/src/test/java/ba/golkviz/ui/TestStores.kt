package ba.golkviz.ui

import ba.golkviz.data.InMemoryProgressStore
import ba.golkviz.data.Player
import ba.golkviz.data.SavedData

/** Store u kojem je igrač već izabran, pa aplikacija kreće s početnog ekrana (bez dobrodošlice). */
fun readyStore(data: SavedData = SavedData()) =
    InMemoryProgressStore(data.copy(settings = data.settings.copy(player = Player.GIRL)))
