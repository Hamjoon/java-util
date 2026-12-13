package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;

/**
 * Tests for {@link StringConversions#toDuration(Object, Converter)}.
 */
public class StringConversions_toDuration_19_SBTest {

    @Test
    public void testToDuration() {
        // Successful conversion – ISO‑8601 duration string
        String isoString = "PT20.345S"; // 20.345 seconds
        Duration expected = Duration.parse(isoString);
        Duration actual = StringConversions.toDuration(isoString, null);
        assertEquals("Duration should be parsed correctly", expected, actual);

        // Failure conversion – non‑parseable string
        String badString = "not-a-duration";
        try {
            StringConversions.toDuration(badString, null);
            fail("Expected IllegalArgumentException for unparsable duration string");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the original value",
                    e.getMessage().contains(badString));
        }
    }
}
