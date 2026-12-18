package ba.golkviz.ui

/** {2, 5, 10} → "2, 5 i 10" */
fun formatTables(tables: Set<Int>): String {
    val sorted = tables.sorted().map { it.toString() }
    return if (sorted.size <= 1) sorted.joinToString() else
        sorted.dropLast(1).joinToString(", ") + " i " + sorted.last()
}
