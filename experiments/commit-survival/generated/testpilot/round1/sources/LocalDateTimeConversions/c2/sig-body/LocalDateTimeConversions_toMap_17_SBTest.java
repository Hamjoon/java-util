package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Map;

public class LocalDateTimeConversions_toMap_17_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a known LocalDateTime instance
        LocalDateTime dateTime = LocalDateTime.of(2023, 5, 17, 13, 45, 30);

        // The converter argument is not used by the method, but we provide a mock for completeness
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<?, ?> result = LocalDateTimeConversions.toMap(dateTime, mockConverter);

        // Assert: verify the map structure and contents
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify keys
        assertTrue("Map should contain DATE key", result.containsKey(MapConversions.DATE));
        assertTrue("Map should contain TIME key", result.containsKey(MapConversions.TIME));

        // Verify values
        assertEquals("Date string should match LocalDate part", "2023-05-17", result.get(MapConversions.DATE));
        assertEquals("Time string should match LocalTime part", "13:45:30", result.get(MapConversions.TIME));
    }
}
