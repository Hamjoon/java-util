package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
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
    public void testToLocalTime() {
        // 1. Convert a well‑formed time string.
        LocalTime expected = LocalTime.of(13, 45, 30);
        LocalTime fromString = StringConversions.toLocalTime("13:45:30", null);
        assertEquals("String should be parsed to the correct LocalTime", expected, fromString);

        // 2. Pass an existing LocalTime – the method should return the same instance.
        LocalTime now = LocalTime.now().withNano(0); // strip nanos for deterministic comparison
        LocalTime fromLocalTime = StringConversions.toLocalTime(now, null);
        assertSame("When a LocalTime is supplied it should be returned unchanged", now, fromLocalTime);

        // 3. Null input should yield null output.
        assertNull("Null input must produce null output", StringConversions.toLocalTime(null, null));

        // 4. An invalid string should cause a RuntimeException (the exact type is implementation‑specific).
        try {
            StringConversions.toLocalTime("not-a-time", null);
            fail("Expected an exception for an invalid time string");
        } catch (Exception e) {
            // The library throws a RuntimeException (often IllegalArgumentException) for bad formats.
            assertThat("Exception type should be a RuntimeException", e, Matchers.instanceOf(RuntimeException.class));
        }
    }
}
