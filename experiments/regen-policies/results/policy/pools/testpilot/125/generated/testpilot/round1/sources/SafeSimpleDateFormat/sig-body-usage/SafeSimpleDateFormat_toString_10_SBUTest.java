package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;

/**
 * Tests the {@code toString()} implementation of {@link SafeSimpleDateFormat}.
 * The method should delegate to the underlying {@link SimpleDateFormat}'s {@code toString()}.
 */
public class SafeSimpleDateFormat_toString_10_SBUTest {

    @Test
    public void testToString() {
        // Arrange: create a SafeSimpleDateFormat with a known pattern
        String pattern = "yyyy-MM-dd HH:mm:ss.SSSZ";
        SafeSimpleDateFormat safeFormat = new SafeSimpleDateFormat(pattern);

        // Act: obtain the string representation from both the safe wrapper and a plain SimpleDateFormat
        String safeString = safeFormat.toString();
        SimpleDateFormat plainFormat = new SimpleDateFormat(pattern);
        String plainString = plainFormat.toString();

        // Assert: the two string representations must be identical
        assertEquals("SafeSimpleDateFormat.toString() should delegate to the underlying SimpleDateFormat",
                     plainString, safeString);
    }
}
