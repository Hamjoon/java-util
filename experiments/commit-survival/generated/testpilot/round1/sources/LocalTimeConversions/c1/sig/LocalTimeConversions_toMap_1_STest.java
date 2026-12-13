package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import java.util.Map;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: a LocalTime instance with known values
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = LocalTimeConversions.toMap(time, converter);

        // Assert: result is a non‑null CompactLinkedMap containing the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly four entries", 4, result.size());

        assertEquals("Hour value is incorrect", 13, result.get("hour"));
        assertEquals("Minute value is incorrect", 45, result.get("minute"));
        assertEquals("Second value is incorrect", 30, result.get("second"));
        assertEquals("Nano value is incorrect", 123_456_789, result.get("nano"));

        // Verify that the Converter was not used (LocalTime conversion is self‑contained)
        Mockito.verifyZeroInteractions(converter);
    }
}
