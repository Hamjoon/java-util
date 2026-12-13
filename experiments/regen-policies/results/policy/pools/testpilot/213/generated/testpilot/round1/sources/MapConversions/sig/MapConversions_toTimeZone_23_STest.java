package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.TimeZone;

public class MapConversions_toTimeZone_23_STest {

    @Test
    public void testToTimeZone() {
        // Create a mock Converter – the implementation of toTimeZone does not need it for the
        // cases we are exercising, but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. When the input is already a TimeZone, the same instance should be returned.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone result = MapConversions.toTimeZone(utc, mockConverter);
        assertSame("Should return the same TimeZone instance when given a TimeZone", utc, result);

        // 2. When the input is a valid zone‑ID string, the corresponding TimeZone should be produced.
        String zoneId = "America/New_York";
        TimeZone expected = TimeZone.getTimeZone(zoneId);
        result = MapConversions.toTimeZone(zoneId, mockConverter);
        assertNotNull("Result should not be null for a valid zone ID string", result);
        assertEquals("TimeZone ID should match the supplied string", expected.getID(), result.getID());

        // 3. When the input is a GMT offset string, the conversion should honour the offset.
        String offset = "GMT+02:00";
        expected = TimeZone.getTimeZone(offset);
        result = MapConversions.toTimeZone(offset, mockConverter);
        assertEquals("TimeZone ID should match the GMT offset string", expected.getID(), result.getID());

        // 4. When the input is null, the method should return null.
        result = MapConversions.toTimeZone(null, mockConverter);
        assertNull("Result should be null when input is null", result);
    }
}
