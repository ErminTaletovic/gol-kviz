package ba.golkviz.game

import kotlin.random.Random

/** Nasumičan izbor gdje element s težinom 3 ima tri puta veću šansu od elementa s težinom 1. */
internal fun <T> Random.weightedPick(items: List<T>, weight: (T) -> Double): T {
    val weights = items.map(weight)
    var roll = nextDouble() * weights.sum()
    items.forEachIndexed { i, item ->
        roll -= weights[i]
        if (roll < 0) return item
    }
    return items.last()
}
