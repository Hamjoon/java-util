package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.Duration;
import java.time.format.DateTimeParseException;

public class StringConversions_toDuration_19_SBTest {

    @Test
    public void testToDuration() {
        // ----- Successful conversion -----
        String isoString = "PT15M30S"; // 15 minutes 30 seconds
        Duration expected = Duration.parse(isoString);
        Duration actual = StringConversions.toDuration(isoString, null);
        assertEquals("Duration should be parsed correctly", expected, actual);

        // ----- Failure conversion -----
        String badString = "not-a-duration";
        try {
            StringConversions.toDuration(badString, null);
            fail("Expected IllegalArgumentException for invalid duration string");
        } catch (IllegalArgumentException e) {
            // Verify the message contains the original input
            assertThat(e.getMessage(), containsString("Unable to parse '" + badString + "' as a Duration."));
            // Verify the cause is a DateTimeParseException
            assertThat(e.getCause(), instanceOf(DateTimeParseException.class));
        }
    }
}
