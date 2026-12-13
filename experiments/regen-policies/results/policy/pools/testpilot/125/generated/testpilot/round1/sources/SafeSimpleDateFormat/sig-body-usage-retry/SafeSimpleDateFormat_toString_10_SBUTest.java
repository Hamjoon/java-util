package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;

/**
 * Tests the {@code toString()} implementation of {@link SafeSimpleDateFormat}.
 * The method should return the pattern string used to construct the formatter.
 */
public class SafeSimpleDateFormat_toString_10_SBUTest {

    @Test
    public void testToString() {
        // Arrange: create a SafeSimpleDateFormat with a known pattern
        String pattern = "yyyy-MM-dd HH:mm:ss.SSSZ";
        SafeSimpleDateFormat safeFormat = new SafeSimpleDateFormat(pattern);

        // Act: obtain the string representation from the safe wrapper
        String safeString = safeFormat.toString();

        // Also obtain the pattern from a plain SimpleDateFormat for comparison
        SimpleDateFormat plainFormat = new SimpleDateFormat(pattern);
        String expectedString = plainFormat.toPattern();

        // Assert: the safe wrapper's toString() should equal the pattern string
        assertEquals("SafeSimpleDateFormat.toString() should return the pattern string",
                     expectedString, safeString);
    }
}
