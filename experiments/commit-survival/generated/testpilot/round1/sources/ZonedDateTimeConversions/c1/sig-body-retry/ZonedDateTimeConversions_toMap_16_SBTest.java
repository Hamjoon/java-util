package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toMap_16_SBTest {

    @Test
    public void testToMap() {
        // Arrange – a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 17,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneId.of("America/New_York")
        );

        // Act – invoke the static conversion method (converter argument is unused)
        Map<String, Object> result = ZonedDateTimeConversions.toMap(zdt, null);

        // Assert – map contains exactly the three expected entries with correct values
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly three entries", 3, result.size());

        // The conversion method uses literal keys "date", "time", and "zone"
        assertEquals("2023-05-17", result.get("date"));
        assertEquals("15:30:45.123456789", result.get("time"));
        assertEquals("America/New_York", result.get("zone"));
    }
}
