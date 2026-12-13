package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.Duration;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DurationConversions#toMap(Object, Converter)}.
 */
public class DurationConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: a Duration with both seconds and nanos
        Duration duration = Duration.ofSeconds(5, 123_456_789L);
        // The Converter argument is not used by DurationConversions#toMap, but we provide a mock anyway
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Duration to a Map
        Map<?, ?> result = DurationConversions.toMap(duration, mockConverter);

        // Assert: result is non‑null, of the expected type and contains the correct entries
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be a CompactMap", result instanceof CompactMap);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // The map keys are defined by DurationConversions – they are "seconds" and "nanos"
        // Use Number to handle possible Integer/Long return types
        Number seconds = (Number) result.get("seconds");
        Number nanos   = (Number) result.get("nanos");

        assertNotNull("Map should contain a 'seconds' entry", seconds);
        assertNotNull("Map should contain a 'nanos' entry", nanos);

        assertEquals("Seconds value should match the Duration", 5L, seconds.longValue());
        assertEquals("Nanos value should match the Duration", 123_456_789L, nanos.longValue());
    }
}
