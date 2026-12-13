package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toTimeZone_Test {

    /**
     * The Converter is not used by {@code toTimeZone}, but the method signature requires it.
     */
    @Mock
    private Converter mockConverter;

    @Test
    void toTimeZone_nullInput_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        TimeZone result = StringConversions.toTimeZone(source, mockConverter);
        // THEN
        assertNull(result, "Converting a null source should return null.");
    }

    @Test
    void toTimeZone_blankString_returnsNull() {
        // GIVEN
        Object source = "   \t\n";
        // WHEN
        TimeZone result = StringConversions.toTimeZone(source, mockConverter);
        // THEN
        assertNull(result, "A blank/whitespace‑only string should be trimmed to null and return null.");
    }

    @Test
    void toTimeZone_validTimeZoneId_returnsCorrespondingTimeZone() {
        // GIVEN
        Object source = "UTC";
        // WHEN
        TimeZone result = StringConversions.toTimeZone(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null for a valid time‑zone ID.");
        assertEquals("UTC", result.getID(), "The returned TimeZone should have the same ID as the input string.");
    }

    @Test
    void toTimeZone_invalidTimeZoneId_returnsGMT() {
        // GIVEN
        Object source = "this/is/not/a/real/zone";
        // WHEN
        TimeZone result = StringConversions.toTimeZone(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should never be null – TimeZone.getTimeZone always returns a TimeZone.");
        // According to the JDK spec, an unknown ID falls back to GMT.
        assertEquals("GMT", result.getID(), "An unknown time‑zone ID should cause TimeZone.getTimeZone to return GMT.");
    }

    @Test
    void toTimeZone_stringWithLeadingAndTrailingSpaces_isTrimmedBeforeConversion() {
        // GIVEN
        Object source = "  America/New_York  ";
        // WHEN
        TimeZone result = StringConversions.toTimeZone(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals("America/New_York", result.getID(), "The input string should be trimmed before being passed to TimeZone.getTimeZone.");
    }

    @Test
    void toTimeZone_nonStringInput_throwsClassCastException() {
        // GIVEN
        // Integer, not a String
        Object source = 123;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> StringConversions.toTimeZone(source, mockConverter), "Passing a non‑String object should result in a ClassCastException.");
    }
}
