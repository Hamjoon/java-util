package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;

/**
 * Tests the {@code toString()} implementation of {@link SafeSimpleDateFormat}.
 * The method should delegate to the underlying {@link java.text.SimpleDateFormat}
 * instance and therefore produce the same string representation.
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
        String javaString = javaFormat.toString();

        // Assert: the SafeSimpleDateFormat should return exactly the same string as the JDK formatter.
        assertEquals("SafeSimpleDateFormat.toString() should delegate to the underlying SimpleDateFormat",
                     javaString, safeString);
    }
}
