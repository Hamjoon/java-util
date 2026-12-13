package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import java.util.Locale;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link SafeSimpleDateFormat}.
 */
public class SafeSimpleDateFormat_toString_10_STest {

    @Test
    public void testToString() {
        // Arrange: create a SafeSimpleDateFormat with a known pattern and locale
        String pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        Locale locale = Locale.US;
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern, locale);

        // Act: obtain the string representation
        String result = sdf.toString();

        // Assert: the result should contain the pattern and the locale information
        assertThat("toString() should contain the date pattern", result,
                Matchers.containsString(pattern));
        assertThat("toString() should contain the locale", result,
                Matchers.containsString(locale.toString()));
    }
}
