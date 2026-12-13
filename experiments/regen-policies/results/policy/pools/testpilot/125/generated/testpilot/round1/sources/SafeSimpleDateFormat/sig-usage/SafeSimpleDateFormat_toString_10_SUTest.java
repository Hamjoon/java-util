package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Tests the {@link SafeSimpleDateFormat#toString()} implementation.
 *
 * The contract of {@code SafeSimpleDateFormat#toString()} (as defined in the library) is to return
 * the pattern string that was supplied at construction time. This test verifies that the method
 * returns the original pattern unchanged, even after the formatter has been used to format a date.
 */
public class SafeSimpleDateFormat_toString_10_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a formatter with a known pattern
        String pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        SafeSimpleDateFormat formatter = new SafeSimpleDateFormat(pattern);

        // Act & Assert: the toString() should initially return the pattern
        assertEquals("toString() should return the original pattern", pattern, formatter.toString());

        // Use the formatter to format a date – this must not alter the internal pattern
        Date now = new Date();
        formatter.format(now); // invoke a method that could potentially mutate internal state

        // Verify that toString() still returns the original pattern after usage
        assertEquals("toString() must remain unchanged after formatting", pattern, formatter.toString());
    }
}
