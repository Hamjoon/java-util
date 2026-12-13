package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Iterator;
import java.util.Map;

/**
 * Tests for {@link InstantConversions#toMap(Object, Converter)}.
 */
public class InstantConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: a known Instant (seconds + nanos) and a mock Converter (not used by the method)
        long expectedSeconds = 1_622_547_805L;          // arbitrary epoch second
        int expectedNanos = 123_456_789;               // arbitrary nanosecond part
        Instant instant = Instant.ofEpochSecond(expectedSeconds, expectedNanos);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<String, Object> result = InstantConversions.toMap(instant, mockConverter);

        // Assert: result is a CompactMap (or at least a Map) with the correct size
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify the content of the map
        assertTrue("Map should contain key 'seconds'", result.containsKey("seconds"));
        assertTrue("Map should contain key 'nanos'", result.containsKey("nanos"));
        assertEquals("Seconds value must match the Instant's epoch second",
                expectedSeconds, result.get("seconds"));
        assertEquals("Nanos value must match the Instant's nanosecond part",
                expectedNanos, result.get("nanos"));

        // Verify insertion order: "seconds" first, then "nanos"
        Iterator<String> keyIter = result.keySet().iterator();
        assertTrue("Map must have at least one key", keyIter.hasNext());
        assertEquals("First key should be 'seconds'", "seconds", keyIter.next());
        assertTrue("Map must have a second key", keyIter.hasNext());
        assertEquals("Second key should be 'nanos'", "nanos", keyIter.next());

        // Additionally, use Hamcrest to assert the exact ordering in one statement
        assertThat("Key ordering must be [seconds, nanos]",
                result.keySet(),
                Matchers.contains("seconds", "nanos"));
    }
}
