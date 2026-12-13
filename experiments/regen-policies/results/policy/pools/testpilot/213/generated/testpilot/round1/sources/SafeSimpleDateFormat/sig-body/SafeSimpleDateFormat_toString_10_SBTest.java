package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests the {@code toString()} implementation of {@link SafeSimpleDateFormat}.
 * The method should simply return the format pattern supplied at construction time
 * and must not be affected by subsequent formatting operations.
 */
public class SafeSimpleDateFormat_toString_10_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a formatter with a known pattern
        String pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        SafeSimpleDateFormat formatter = new SafeSimpleDateFormat(pattern);

        // Act & Assert: the toString() should initially return the pattern
        assertEquals("Initial toString() should return the supplied pattern",
                     pattern, formatter.toString());

        // Act: format a date to ensure internal state changes (if any) do not affect toString()
        Date now = new Date();
        String result = formatter.format(now);
        assertNotNull("Formatting should produce a non‑null string", result);

        // Assert: toString() must still return the original pattern after formatting
        assertEquals("toString() must remain unchanged after formatting",
                     pattern, formatter.toString());
    }
}
