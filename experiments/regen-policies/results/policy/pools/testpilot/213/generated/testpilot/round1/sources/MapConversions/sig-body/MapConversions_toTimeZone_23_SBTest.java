package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;
import java.util.Map;
import java.util.HashMap;
import org.mockito.Mockito;

public class MapConversions_toTimeZone_23_SBTest {

    @Test
    public void testToTimeZone() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        // No specific behavior needed for the simple cases we test

        // 1. Pass a TimeZone instance – should be returned unchanged (same reference)
        TimeZone tzNY = TimeZone.getTimeZone("America/New_York");
        TimeZone resultFromTz = MapConversions.toTimeZone(tzNY, mockConverter);
        assertSame("When a TimeZone is supplied it should be returned unchanged", tzNY, resultFromTz);

        // 2. Pass a String ID – should be converted to the corresponding TimeZone
        String id = "UTC";
        TimeZone resultFromString = MapConversions.toTimeZone(id, mockConverter);
        assertEquals("String ID should be converted to the correct TimeZone", TimeZone.getTimeZone(id), resultFromString);

        // 3. Pass a Map with the key "id" – should be interpreted as a TimeZone ID
        Map<String, Object> map = new HashMap<>();
        map.put("id", "GMT+2");
        TimeZone resultFromMap = MapConversions.toTimeZone(map, mockConverter);
        assertEquals("Map with key 'id' should be converted to the correct TimeZone", TimeZone.getTimeZone("GMT+2"), resultFromMap);

        // 4. Pass null – should return null
        TimeZone resultFromNull = MapConversions.toTimeZone(null, mockConverter);
        assertNull("Null input should result in null output", resultFromNull);
    }
}
