package com.cedarsoftware.util;

import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link SafeSimpleDateFormat}.
 */
public class SafeSimpleDateFormat_toString_10_STest {

    @Test
    public void testToString_containsPattern() {
        // Arrange: create a SafeSimpleDateFormat with a known pattern
        String pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);

        // Act: obtain the string representation
        String result = sdf.toString();

        // Assert: the result should contain the pattern
        assertThat("toString() should contain the date pattern", result,
                Matchers.containsString(pattern));
    }
}
