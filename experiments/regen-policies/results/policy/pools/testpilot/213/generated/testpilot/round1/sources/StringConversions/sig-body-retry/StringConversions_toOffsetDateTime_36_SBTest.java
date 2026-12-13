package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.OffsetDateTime;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toOffsetDateTime_36_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – create a Converter with default options
        Converter converter = new Converter(new ConverterOptions());

        // 1. Null input should return null
        assertNull("Null input must produce null",
                StringConversions.toOffsetDateTime(null, converter));

        // 2. String containing an ISO‑8601 offset date‑time should be parsed correctly
        String isoString = "2023-08-15T12:34:56+02:00";
        OffsetDateTime expectedFromString = OffsetDateTime.parse(isoString);
        OffsetDateTime actualFromString = StringConversions.toOffsetDateTime(isoString, converter);
        assertEquals("String ISO‑8601 should be converted to the correct OffsetDateTime",
                expectedFromString, actualFromString);

        // 3. Passing an OffsetDateTime instance should return the same instance (equal value)
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime actualFromOffset = StringConversions.toOffsetDateTime(now, converter);
        assertEquals("OffsetDateTime input should be returned unchanged", now, actualFromOffset);
    }
}
