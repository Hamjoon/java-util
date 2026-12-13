package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.TimeZone;

import static org.junit.Assert.*;

public class StringConversions_toTimeZone_27_SBTest {

    @Test
    public void testToTimeZone() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class); // not used by the method but required by signature

        // Act & Assert

        // 1. Null input should return null
        assertNull(StringConversions.toTimeZone(null, converter));

        // 2. Blank (or whitespace‑only) string should be trimmed to null and return null
        assertNull(StringConversions.toTimeZone("   \t\n  ", converter));

        // 3. Valid time‑zone ID should be returned unchanged
        TimeZone tzNY = StringConversions.toTimeZone("America/New_York", converter);
        assertNotNull(tzNY);
        assertEquals("America/New_York", tzNY.getID());

        // 4. Leading/trailing whitespace should be trimmed before lookup
        TimeZone tzGMT = StringConversions.toTimeZone("  GMT  ", converter);
        assertNotNull(tzGMT);
        assertEquals("GMT", tzGMT.getID());

        // 5. An unknown ID is delegated to TimeZone.getTimeZone, which falls back to "GMT"
        TimeZone tzInvalid = StringConversions.toTimeZone("Invalid/Zone", converter);
        assertNotNull(tzInvalid);
        assertEquals("GMT", tzInvalid.getID());
    }
}
