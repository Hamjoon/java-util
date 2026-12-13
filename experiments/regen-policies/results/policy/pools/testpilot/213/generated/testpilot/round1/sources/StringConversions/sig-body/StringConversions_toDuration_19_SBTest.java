package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringConversions_toDuration_19_SBTest {

    @Test
    public void testToDuration() {
        // Decimal seconds string – should be parsed as seconds + nanoseconds
        Duration decimal = StringConversions.toDuration("123.456", null);
        assertEquals(Duration.ofSeconds(123, 456_000_000), decimal);

        // ISO‑8601 duration string – should be parsed by Duration.parse()
        Duration iso = StringConversions.toDuration("PT1H2M3.456S", null);
        Duration expectedIso = Duration.ofHours(1)
                .plusMinutes(2)
                .plusSeconds(3)
                .plusNanos(456_000_000);
        assertEquals(expectedIso, iso);

        // Invalid string – expect IllegalArgumentException with a helpful message
        try {
            StringConversions.toDuration("not-a-duration", null);
            fail("Expected IllegalArgumentException for unparsable string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to parse"));
        }

        // Non‑String input – expect IllegalArgumentException indicating the type problem
        try {
            StringConversions.toDuration(123, null);
            fail("Expected IllegalArgumentException for non‑String input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Expected a String"));
        }
    }
}
