package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;

/**
 * Tests for {@link DurationConversions#toTimestamp(Object, Converter)}.
 */
public class DurationConversions_toTimestamp_7_SBTest {

    @Test
    public void testToTimestamp() {
        // Normal conversion: Duration -> Timestamp (epoch + duration)
        Duration duration = Duration.ofSeconds(5).plusMillis(123);
        Timestamp expected = Timestamp.from(Instant.EPOCH.plus(duration));

        Timestamp actual = DurationConversions.toTimestamp(duration, null);
        assertEquals("Timestamp should represent epoch plus the given duration", expected, actual);

        // Verify that the nanosecond component is preserved
        assertEquals("Nanoseconds should match", expected.getNanos(), actual.getNanos());

        // Edge case: passing a non‑Duration should result in a ClassCastException
        Object notADuration = "PT10S";
        try {
            DurationConversions.toTimestamp(notADuration, null);
            fail("Expected ClassCastException when passing a non‑Duration object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
            assertThat(e.getMessage(), Matchers.containsString("java.time.Duration"));
        }

        // Edge case: passing null should result in a NullPointerException
        try {
            DurationConversions.toTimestamp(null, null);
            fail("Expected NullPointerException when passing null as the source object");
        } catch (NullPointerException e) {
            // Expected exception – test passes
        }
    }
}
