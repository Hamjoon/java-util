package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toDuration_19_STest {

    @Test
    public void testToDuration_NullInput() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> StringConversions.toDuration(null, null));
        assertEquals("Unable to parse 'null' as a Duration.", ex.getMessage());
    }

    @Test
    public void testToDuration_AlreadyDuration() {
        // When the source is already a Duration, the same instance should be returned
        Duration original = Duration.ofHours(2).plusMinutes(30);
        Duration result = StringConversions.toDuration(original, null);
        assertSame("Passing a Duration should return the same instance", original, result);
    }

    @Test
    public void testToDuration_IsoString() {
        // ISO‑8601 duration string should be parsed correctly
        String isoString = "PT2H30M";
        Duration expected = Duration.ofHours(2).plusMinutes(30);
        Duration result = StringConversions.toDuration(isoString, null);
        assertEquals("ISO‑8601 string should be converted to the correct Duration", expected, result);
    }
}
