package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class MapConversions_toUUID_1_STest {

    @Test
    public void testToUUID() {
        // Arrange – a mock Converter (not used by the current conversion logic)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull("Null input must produce null", MapConversions.toUUID(null, converter));

        // 2. Passing a UUID should return the same instance
        UUID original = UUID.randomUUID();
        assertSame("Passing a UUID should return the same instance",
                original, MapConversions.toUUID(original, converter));

        // 3. Passing a String representation of a UUID should be parsed correctly
        String uuidString = original.toString();
        UUID fromString = (UUID) MapConversions.toUUID(uuidString, converter);
        assertEquals("String UUID should be parsed to the same UUID value",
                original, fromString);

        // 4. Passing a Map with 'most' and 'least' keys should construct the correct UUID
        long most = original.getMostSignificantBits();
        long least = original.getLeastSignificantBits();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("most", most);
        map.put("least", least);
        UUID fromMap = (UUID) MapConversions.toUUID(map, converter);
        assertEquals("Map with most/least bits should produce the correct UUID",
                original, fromMap);
    }
}
