package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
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
                2021, 5, 15,               // year, month, day
                13, 45, 30, 123456789,     // hour, minute, second, nano
                ZoneId.of("America/New_York")
        );

        // A mock Converter – the method under test does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<String, Object> result = ZonedDateTimeConversions.toMap(zdt, mockConverter);

        // Assert: map is correctly populated
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly three entries", 3, result.size());

        // The implementation uses lower‑case keys: "date", "time", "zone"
        assertEquals("2021-05-15", result.get("date"));
        assertEquals("13:45:30.123456789", result.get("time"));
        assertEquals("America/New_York", result.get("zone"));

        // Verify that the converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
