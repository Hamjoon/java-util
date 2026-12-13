package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.LocalTime;

/**
 * Tests for {@link StringConversions#toLocalTime(Object, Converter)}.
 */
public class StringConversions_toLocalTime_31_STest {

    @Test
    public void testToLocalTime_ValidString() {
        // 1. Convert a well‑formed time string.
        LocalTime expected = LocalTime.of(13, 45, 30);
        LocalTime actual = StringConversions.toLocalTime("13:45:30", null);
        assertEquals("String should be parsed to the correct LocalTime", expected, actual);
    }

    @Test
    public void testToLocalTime_NullInput() {
        // 2. Null input should yield null output.
        assertNull("Null input must produce null output", StringConversions.toLocalTime(null, null));
    }

    @Test
    public void testToLocalTime_InvalidString() {
        // 3. An invalid string should cause a RuntimeException (implementation‑specific, usually IllegalArgumentException).
        try {
            StringConversions.toLocalTime("not-a-time", null);
            fail("Expected an exception for an invalid time string");
        } catch (Exception e) {
            assertThat("Exception type should be a RuntimeException", e, Matchers.instanceOf(RuntimeException.class));
        }
    }

    @Test
    public void testToLocalTime_StringBuilderInput() {
        // 4. The method should also accept CharSequence implementations (e.g., StringBuilder).
        LocalTime expected = LocalTime.of(9, 15);
        LocalTime actual = StringConversions.toLocalTime(new StringBuilder("09:15"), null);
        assertEquals("CharSequence should be parsed to the correct LocalTime", expected, actual);
    }
}
