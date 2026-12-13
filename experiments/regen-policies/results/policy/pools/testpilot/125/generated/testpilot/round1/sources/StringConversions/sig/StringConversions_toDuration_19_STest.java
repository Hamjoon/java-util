package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toDuration_19_STest {

    @Test
    public void testToDuration() {
        // 1. Null input should return null (no conversion possible)
        assertNull("Null source should produce null", StringConversions.toDuration(null, null));

        // 2. When the source is already a Duration, the same instance should be returned
        Duration original = Duration.ofHours(2).plusMinutes(30);
        Duration resultFromDuration = StringConversions.toDuration(original, null);
        assertSame("Passing a Duration should return the same instance", original, resultFromDuration);

        // 3. ISO‑8601 duration string should be parsed correctly
        String isoString = "PT2H30M";
        Duration resultFromString = StringConversions.toDuration(isoString, null);
        assertEquals("ISO‑8601 string should be converted to the correct Duration", original, resultFromString);
    }
}
