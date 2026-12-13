package com.cedarsoftware.util.convert;

import java.time.Duration;
import java.util.Map;
import java.util.Iterator;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class DurationConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: a Duration with known seconds and nanos
        Duration duration = Duration.ofSeconds(5, 123_456_789L);

        // Act: invoke the static toMap method (converter is not used)
        Map<String, Object> result = DurationConversions.toMap(duration, null);

        // Assert: result is a CompactMap with insertion order
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify the values
        assertEquals("Seconds value is incorrect", 5L, result.get("seconds"));
        assertEquals("Nanos value is incorrect", 123_456_789, result.get("nanos"));

        // Verify insertion order: seconds first, then nanos
        Iterator<Map.Entry<String, Object>> it = result.entrySet().iterator();
        assertTrue("Map should have a first entry", it.hasNext());
        Map.Entry<String, Object> first = it.next();
        assertEquals("First key should be 'seconds'", "seconds", first.getKey());
        assertEquals("First value should be 5L", 5L, first.getValue());

        assertTrue("Map should have a second entry", it.hasNext());
        Map.Entry<String, Object> second = it.next();
        assertEquals("Second key should be 'nanos'", "nanos", second.getKey());
        assertEquals("Second value should be 123456789", 123_456_789, second.getValue());

        assertFalse("Map should not have more than two entries", it.hasNext());
    }
}
