package ba.golkviz.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChildNameTest {
    @Test
    fun `pozdrav i puno ime se trimuju`() {
        val s = ParentSettings(childFirstName = "  Ana ", childLastName = " Anić  ")
        assertEquals("Ana", s.greetingName)
        assertEquals("Ana Anić", s.fullName)
    }

    @Test
    fun `bez imena nema pozdrava`() {
        val s = ParentSettings(childFirstName = "   ", childLastName = "")
        assertNull(s.greetingName)
        assertNull(s.fullName)
    }

    @Test
    fun `samo prezime - puno ime bez pozdrava`() {
        val s = ParentSettings(childLastName = "Anić")
        assertNull(s.greetingName)
        assertEquals("Anić", s.fullName)
    }
}
