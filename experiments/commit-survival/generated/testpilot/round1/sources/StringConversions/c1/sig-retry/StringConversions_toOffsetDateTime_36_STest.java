package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.OffsetDateTime;
import static org.junit.Assert.*;

public class StringConversions_toOffsetDateTime_36_STest {

    @Test
    public void testToOffsetDateTime() {
        // a Converter instance is required – the library uses it for options even when the value is null
        Converter converter = new Converter();

        // 1. Null input should return null (still must supply a non‑null Converter)
        assertNull(StringConversions.toOffsetDateTime(null, converter));

        // 2. String input should be parsed correctly
        String isoString = "2023-03-25T10:15:30+01:00";
        OffsetDateTime expectedFromString = OffsetDateTime.parse(isoString);
        OffsetDateTime actualFromString = StringConversions.toOffsetDateTime(isoString, converter);
        assertEquals("String should be converted to the correct OffsetDateTime",
                     expectedFromString, actualFromString);

        // 3. OffsetDateTime input should be returned unchanged (equal)
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime actualFromOffset = StringConversions.toOffsetDateTime(now, converter);
        assertEquals("OffsetDateTime input should be returned unchanged", now, actualFromOffset);
    }
}
