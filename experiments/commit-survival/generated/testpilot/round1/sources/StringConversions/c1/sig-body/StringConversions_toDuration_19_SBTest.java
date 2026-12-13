package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.Duration;

public class StringConversions_toDuration_19_SBTest {

    @Test
    public void testToDuration() {
        // ----- valid ISO‑8601 duration strings -----
        Duration d1 = StringConversions.toDuration("PT15M", null);
        assertEquals(Duration.ofMinutes(15), d1);

        Duration d2 = StringConversions.toDuration("PT20.345S", null);
        assertEquals(Duration.ofSeconds(20).plusMillis(345), d2);

        // ----- invalid duration string should produce IllegalArgumentException -----
        try {
            StringConversions.toDuration("not-a-duration", null);
            fail("Expected IllegalArgumentException for an invalid duration string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to parse"));
        }

        // ----- non‑String input should also result in IllegalArgumentException (wrapped ClassCastException) -----
        try {
            StringConversions.toDuration(12345, null);
            fail("Expected IllegalArgumentException for a non‑String input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getCause(), Matchers.instanceOf(ClassCastException.class));
        }
    }
}
