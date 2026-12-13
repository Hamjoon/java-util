package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SafeSimpleDateFormat#toString()} implementation.
 * The {@code toString()} method is expected to contain the pattern that the
 * formatter was constructed with.
 */
public class SafeSimpleDateFormat_toString_10_STest {

    @Test
    public void testToString_containsPattern() {
        // Arrange: create a formatter with a known pattern
        String pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        SafeSimpleDateFormat formatter = new SafeSimpleDateFormat(pattern);

        // Act: obtain the string representation
        String description = formatter.toString();

        // Assert: the description must contain the pattern we supplied
        assertThat("SafeSimpleDateFormat#toString() should embed the pattern",
                description, Matchers.containsString(pattern));
    }
}
