package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;

/**
 * Fixed unit test for {@link MapConversions#toZoneOffset(Object, Converter)}.
 * The original test failed because {@link Converter} does not have a no‑arg
 * constructor – it requires a {@link ConverterOptions} instance.
 */
public class MapConversions_toZoneOffset_37_STest {

    @Test
    public void testToZoneOffset() {
        // Create a Converter with default options (no special configuration needed for this test)
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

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
