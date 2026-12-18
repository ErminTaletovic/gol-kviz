package ba.golkviz.data

import java.security.MessageDigest

/** Roditeljski PIN: na telefonu se čuva samo njegov hash, nikad sam PIN. */
object Pin {
    const val LENGTH = 4

    fun isValid(pin: String) = pin.length == LENGTH && pin.all { it.isDigit() }

    fun hash(pin: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest("golkviz-roditelj:$pin".toByteArray())
            .joinToString("") { "%02x".format(it) }

    fun matches(pin: String, hash: String?) = hash != null && hash(pin) == hash
}
