package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

public class SafeSimpleDateFormat_toString_10_SBUTest {

    @Test
    public void testToString() {
        // Arrange: create a SafeSimpleDateFormat with a known pattern
        String pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);

        // Act: retrieve the string representation
        String result = sdf.toString();

        // Assert: the toString() method should return the original pattern
        assertEquals("SafeSimpleDateFormat.toString() should return the format pattern used in construction",
                     pattern, result);
    }
}
