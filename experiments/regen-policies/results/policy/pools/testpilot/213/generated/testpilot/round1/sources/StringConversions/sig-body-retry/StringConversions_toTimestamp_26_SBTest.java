package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Tests for {@link StringConversions#toTimestamp(Object, Converter)}.
 */
public class StringConversions_toTimestamp_26_SBTest {

    @Test
    public void testToTimestamp() {
        // ----- Normal conversion (Instant -> Timestamp) -----
        // Use a deterministic instant truncated to milliseconds because Timestamp has millisecond precision.
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Timestamp expected = Timestamp.from(now);

        // StringConversions expects a String, so pass the ISO‑8601 representation of the Instant.
        Timestamp actual = StringConversions.toTimestamp(now.toString(), null);
        assertEquals("Timestamp should be created from the given Instant", expected, actual);
    }

    @Test
    public void testToTimestampBeforeYearOneThrows() {
        // ----- Edge case: date before year 0001 should throw IllegalArgumentException -----
        // ISO‑8601 representation of a date before year 0001.
        String beforeYearOne = "-0001-01-01T00:00:00Z";

        try {
            StringConversions.toTimestamp(beforeYearOne, null);
            fail("Expected IllegalArgumentException for dates before year 0001");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("year before 0001"));
        }
    }
}
