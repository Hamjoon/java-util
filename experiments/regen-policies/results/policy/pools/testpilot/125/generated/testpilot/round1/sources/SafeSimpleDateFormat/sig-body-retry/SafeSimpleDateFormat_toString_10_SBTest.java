package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;

/**
 * Tests the {@code toString()} implementation of {@link SafeSimpleDateFormat}.
 * The method returns the pattern string used to construct the formatter.
 * Therefore the result must be identical to the pattern supplied.
 */
public class SafeSimpleDateFormat_toString_10_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a pattern and corresponding formatters
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS Z";
        SafeSimpleDateFormat safeFormat = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat javaFormat = new SimpleDateFormat(pattern);

        // Act: obtain the string representations
        String safeString = safeFormat.toString();
        String javaPattern = javaFormat.toPattern();

        // Assert: SafeSimpleDateFormat.toString() should return the original pattern
        assertEquals("SafeSimpleDateFormat.toString() should return the original pattern",
                     javaPattern, safeString);
    }
}
