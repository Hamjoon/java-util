package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;

/**
 * Tests the {@code toString()} implementation of {@link SafeSimpleDateFormat}.
 * The method should return the pattern string used to construct the formatter.
 */
public class SafeSimpleDateFormat_toString_10_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a pattern and the two format objects that should be equivalent.
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        SafeSimpleDateFormat safeFormat = new SafeSimpleDateFormat(pattern);
        SimpleDateFormat javaFormat = new SimpleDateFormat(pattern);

        // Act: obtain the string representations.
        String safeString = safeFormat.toString();
        String javaPattern = javaFormat.toPattern(); // the pattern string used by SimpleDateFormat

        // Assert: the SafeSimpleDateFormat should return exactly the pattern string.
        assertEquals("SafeSimpleDateFormat.toString() should return the pattern string used for construction",
                     javaPattern, safeString);
    }
}
