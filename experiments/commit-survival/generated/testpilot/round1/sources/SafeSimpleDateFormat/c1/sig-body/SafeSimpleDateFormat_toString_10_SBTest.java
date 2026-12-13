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

        // Assert: SafeSimpleDateFormat delegates to the underlying SimpleDateFormat
        assertEquals("SafeSimpleDateFormat#toString() should match SimpleDateFormat#toString()", 
                     javaToString, safeToString);
    }
}
