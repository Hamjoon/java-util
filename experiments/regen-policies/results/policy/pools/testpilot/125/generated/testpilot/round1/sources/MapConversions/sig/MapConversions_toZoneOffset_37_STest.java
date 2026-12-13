package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;

public class MapConversions_toZoneOffset_37_STest {

    @Test
    public void testToZoneOffset() {
        // The Converter class lives in the same package, so we can instantiate it directly.
        Converter converter = new Converter();

        // Positive offset expressed as a string.
        assertEquals(ZoneOffset.ofHours(2), MapConversions.toZoneOffset("+02:00", converter));

        // Negative offset with minutes.
        assertEquals(ZoneOffset.ofHoursMinutes(-5, -30), MapConversions.toZoneOffset("-05:30", converter));

        // UTC designator.
        assertEquals(ZoneOffset.UTC, MapConversions.toZoneOffset("Z", converter));

        // Null input should safely return null.
        assertNull(MapConversions.toZoneOffset(null, converter));
    }
}
