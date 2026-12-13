package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;

/**
 * Tests for {@link MapConversions#toOffsetDateTime(Object, Converter)}.
 */
public class MapConversions_toOffsetDateTime_27_STest {

    @Test
    public void testToOffsetDateTime() {
        // Create a Converter instance that will be used for all conversions.
        // The default constructor registers the standard converters needed for the tests.
        Converter converter = new Converter();

        // 1. Null input should return null
        assertNull("Converting null should return null",
                MapConversions.toOffsetDateTime(null, converter));

        // 2. Input that is already an OffsetDateTime should be returned unchanged (or equal)
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime resultFromOffsetDateTime = MapConversions.toOffsetDateTime(now, converter);
        assertNotNull("Result should not be null for an OffsetDateTime input", resultFromOffsetDateTime);
        assertEquals("Result should be equal to the original OffsetDateTime", now, resultFromOffsetDateTime);

        // 3. ISO‑8601 string with offset should be parsed correctly
        String isoString = "2023-08-15T12:34:56+02:00";
        OffsetDateTime expected = OffsetDateTime.parse(isoString);
        OffsetDateTime actual = MapConversions.toOffsetDateTime(isoString, converter);
        assertNotNull("Result should not be null for a valid ISO‑8601 string", actual);
        assertEquals("Parsed OffsetDateTime does not match expected value", expected, actual);
    }
}
