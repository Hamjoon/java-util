package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class MapConversions_toTimeZone_23_STest {

    @Test
    public void testToTimeZone() {
        // The Converter argument is not used by the current implementation, but it is required by the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a map that contains a TimeZone ID – should return the corresponding TimeZone.
        Map<String, Object> utcMap = new HashMap<>();
        utcMap.put("id", "UTC");
        TimeZone result = MapConversions.toTimeZone(utcMap, mockConverter);
        assertNotNull("Result should not be null for a valid map with ID 'UTC'", result);
        assertEquals("TimeZone ID should be 'UTC'", "UTC", result.getID());

        // 2. Convert a map with a valid zone‑ID string.
        Map<String, Object> nyMap = new HashMap<>();
        nyMap.put("id", "America/New_York");
        result = MapConversions.toTimeZone(nyMap, mockConverter);
        assertNotNull("Result should not be null for a valid map with ID 'America/New_York'", result);
        assertEquals("TimeZone ID should match the supplied string",
                TimeZone.getTimeZone("America/New_York").getID(),
                result.getID());

        // 3. Convert a map that contains a GMT offset string.
        Map<String, Object> offsetMap = new HashMap<>();
        offsetMap.put("id", "GMT+02:00");
        result = MapConversions.toTimeZone(offsetMap, mockConverter);
        assertNotNull("Result should not be null for a valid map with GMT offset", result);
        assertEquals("TimeZone ID should match the GMT offset string",
                TimeZone.getTimeZone("GMT+02:00").getID(),
                result.getID());

        // 4. When the input is null, the method should return null.
        result = MapConversions.toTimeZone(null, mockConverter);
        assertNull("Result should be null when input is null", result);
    }
}
