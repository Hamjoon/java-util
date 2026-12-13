package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Tests the {@link SafeSimpleDateFormat#toString()} method.
 * The expected contract (as implemented in the library) is that {@code toString()}
 * returns the original pattern string supplied at construction time.
 */
public class SafeSimpleDateFormat_toString_10_STest {

    @Test
    public void testToString() {
        // Arrange: create a SafeSimpleDateFormat with a known pattern
        String pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        SafeSimpleDateFormat safeFormat = new SafeSimpleDateFormat(pattern);

        // Act: invoke toString()
        String result = safeFormat.toString();

        // Assert: the result must be exactly the pattern supplied at construction
        assertEquals("toString() should return the original pattern", pattern, result);

        // Additional sanity check: calling format does not alter the toString result
        Date now = new Date();
        safeFormat.format(now); // use the formatter
        assertEquals("toString() must remain unchanged after formatting", pattern, safeFormat.toString());
    }
}
