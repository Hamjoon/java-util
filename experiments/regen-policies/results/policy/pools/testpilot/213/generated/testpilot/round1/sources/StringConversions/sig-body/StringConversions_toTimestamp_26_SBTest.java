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
        Timestamp actual = StringConversions.toTimestamp(now, null);
        assertEquals("Timestamp should be created from the given Instant", expected, actual);

        // ----- Edge case: date before year 0001 should throw IllegalArgumentException -----
        // The epoch second for 0001-01-01T00:00:00Z is -62135596800L.
        // One second earlier triggers the exception.
        Instant beforeYearOne = Instant.ofEpochSecond(-62135596801L);
        try {
            StringConversions.toTimestamp(beforeYearOne, null);
            fail("Expected IllegalArgumentException for dates before year 0001");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("year before 0001"));
        }
    }
}
