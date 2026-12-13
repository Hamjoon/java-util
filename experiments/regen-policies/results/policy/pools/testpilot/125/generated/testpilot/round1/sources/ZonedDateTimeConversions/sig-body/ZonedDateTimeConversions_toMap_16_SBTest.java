package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toMap_16_SBTest {

    @Test
    public void testToMap() {
        // Arrange: a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 17,               // year, month, day
                15, 30, 45, 123456789,     // hour, minute, second, nano
                ZoneId.of("America/New_York")
        );

        // The Converter argument is not used by the method, so a mock is sufficient
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<String, Object> result = ZonedDateTimeConversions.toMap(zdt, converter);

        // Assert: the map contains the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly three entries", 3, result.size());

        assertEquals("2023-05-17", result.get("DATE"));
        assertEquals("15:30:45.123456789", result.get("TIME"));
        assertEquals("America/New_York", result.get("ZONE"));

        // Additionally verify that the map implementation preserves insertion order
        // (CompactMap.builder().insertionOrder() is used in the production code)
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);
    }
}
