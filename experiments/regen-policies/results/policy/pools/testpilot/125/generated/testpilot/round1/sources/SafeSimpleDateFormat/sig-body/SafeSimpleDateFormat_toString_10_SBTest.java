package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;

/**
 * Tests the {@code toString()} implementation of {@link SafeSimpleDateFormat}.
 * The method should delegate to the underlying {@link java.text.SimpleDateFormat}
 * instance, therefore the result must be identical to the {@code toString()}
 * of a standard {@code SimpleDateFormat} created with the same pattern.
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
        String javaString = javaFormat.toString();

        // Assert: they must be equal
        assertEquals("SafeSimpleDateFormat.toString() should delegate to the underlying SimpleDateFormat",
                     javaString, safeString);
    }
}
