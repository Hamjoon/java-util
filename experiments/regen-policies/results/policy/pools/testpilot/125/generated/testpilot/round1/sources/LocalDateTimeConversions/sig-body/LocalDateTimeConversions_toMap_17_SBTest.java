package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.util.Map;
import org.mockito.Mockito;

public class LocalDateTimeConversions_toMap_17_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a known LocalDateTime instance
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 13, 45, 30, 123_456_789);
        // The converter is not used by the method, but we provide a mock to satisfy the signature
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<?, ?> result = LocalDateTimeConversions.toMap(ldt, converter);

        // Assert: verify the map structure and contents
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Expected string representations
        String expectedDate = "2023-05-17";
        String expectedTime = "13:45:30.123456789";

        assertEquals("Date entry should match LocalDate string", expectedDate, result.get(MapConversions.DATE));
        assertEquals("Time entry should match LocalTime string", expectedTime, result.get(MapConversions.TIME));
    }
}
