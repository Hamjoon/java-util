package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

public class SafeSimpleDateFormat_toString_10_STest {

    @Test
    public void testToString() {
        // Arrange: create a SafeSimpleDateFormat with a known pattern
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);

        // Act: retrieve the string representation
        String result = sdf.toString();

        // Assert: the toString() should return the original pattern
        assertEquals("SafeSimpleDateFormat.toString() should return the pattern supplied to the constructor",
                     pattern, result);

        // Additional sanity check: calling toString() again should yield the same result
        assertEquals("Subsequent calls to toString() must be consistent", pattern, sdf.toString());
    }
}
