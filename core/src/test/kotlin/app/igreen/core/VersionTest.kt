package app.igreen.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class VersionTest {
    @Test
    fun version_name_is_first_release() {
        assertEquals("0.1.0", Version.NAME)
    }
}
