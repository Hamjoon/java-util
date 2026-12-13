package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;

/**
 * Tests the {@link SafeSimpleDateFormat#toString()} method.
 */
public class SafeSimpleDateFormat_toString_10_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a pattern and the corresponding SimpleDateFormat instances
        String pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        SimpleDateFormat javaSdf = new SimpleDateFormat(pattern);
        SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(pattern);

        // Act: obtain the string representations
        String javaToString = javaSdf.toString();
        String safeToString = safeSdf.toString();

        // Assert: SafeSimpleDateFormat's toString() returns only the pattern string,
        // which is the expected behaviour (different from SimpleDateFormat's toString()).
        assertEquals("SafeSimpleDateFormat#toString() should return the pattern string",
                     pattern, safeToString);

        // Optional sanity check: ensure the Java SimpleDateFormat's toString() contains the pattern.
        assertTrue("Java SimpleDateFormat#toString() should contain the pattern",
                   javaToString.contains(pattern));
    }
}
