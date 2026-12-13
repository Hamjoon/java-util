package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toDuration_31_STest {

    @Test
    public void testToDuration() {
        // 1) When the source object is already a Duration, the same instance should be returned.
        Duration original = Duration.ofMinutes(10);
        Duration fromDuration = MapConversions.toDuration(original, (Converter) null);
        assertSame("Expected the same Duration instance to be returned", original, fromDuration);

        // 2) When the source object is an ISO‑8601 duration string, it should be parsed correctly.
        String isoString = "PT2H15M";
        Duration expected = Duration.ofHours(2).plusMinutes(15);
        Duration fromString = MapConversions.toDuration(isoString, (Converter) null);
        assertEquals("ISO‑8601 string should be parsed to the correct Duration", expected, fromString);
    }
}
