package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetTimeConversions#toMap(Object, Converter)}.
 */
public class OffsetTimeConversions_toMap_2_STest {

    @Test
    public void testToMap() {
        // Arrange: create a known OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789,
                ZoneOffset.ofHoursMinutes(-4, 0)); // -04:00

        // A mock Converter is supplied – the implementation of toMap does not use it for primitive fields,
        // but we provide it to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the OffsetTime to a Map
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, mockConverter);

        // Assert: the map contains the expected keys and values
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Hour should be 13", 13, result.get("hour"));
        assertEquals("Minute should be 45", 45, result.get("minute"));
        assertEquals("Second should be 30", 30, result.get("second"));
        assertEquals("Nano should be 123456789", 123_456_789, result.get("nano"));
        // The offset is represented as a string in ISO‑8601 format
        assertEquals("Offset should be \"-04:00\"", "-04:00", result.get("offset"));
    }
}
