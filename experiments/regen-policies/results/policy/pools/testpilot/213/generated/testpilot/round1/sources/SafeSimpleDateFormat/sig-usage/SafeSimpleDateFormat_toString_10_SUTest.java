package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SafeSimpleDateFormat_toString_10_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a SafeSimpleDateFormat with a known pattern
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);

        // Act: obtain its string representation
        String result = sdf.toString();

        // Assert: the result is non‑null and contains the original pattern
        assertNotNull("SafeSimpleDateFormat.toString() should not return null", result);
        assertThat("SafeSimpleDateFormat.toString() should include the pattern used for construction",
                result, Matchers.containsString(pattern));
    }
}
