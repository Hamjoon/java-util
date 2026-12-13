package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SafeSimpleDateFormat#toString()} implementation.
 * The {@code toString()} method is expected to contain the pattern that the
 * formatter was constructed with (and, implicitly, the locale information).
 */
public class SafeSimpleDateFormat_toString_10_STest {

    @Test
    public void testToString() {
        // Arrange: create a formatter with a known pattern
        String pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        SafeSimpleDateFormat formatter = new SafeSimpleDateFormat(pattern);

        // Act: obtain the string representation
        String description = formatter.toString();

        // Assert: the description must contain the pattern we supplied
        assertThat("SafeSimpleDateFormat#toString() should embed the pattern",
                description, Matchers.containsString(pattern));

        // Additionally, it should contain the default locale (non‑null) to prove
        // that locale information is part of the representation.
        String localeString = java.util.Locale.getDefault().toString();
        assertThat("SafeSimpleDateFormat#toString() should embed the locale",
                description, Matchers.containsString(localeString));
    }
}
