package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.Instant;
import java.util.Map;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class InstantConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: a known Instant value
        Instant instant = Instant.ofEpochSecond(1622547805L, 123_456_789);

        // Act: convert the Instant to a Map using the static method
        Map<String, Object> result = InstantConversions.toMap(instant, null);

        // Assert: the result is a non‑null CompactLinkedMap with the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify the expected keys and values are present.
        // InstantConversions uses the keys "seconds" and "nanos".
        assertThat(result, Matchers.hasEntry("seconds", instant.getEpochSecond()));
        assertThat(result, Matchers.hasEntry("nanos", instant.getNano()));
    }
}
