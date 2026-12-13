package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.Instant;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class InstantConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a known Instant and a mock Converter (not used by the method)
        Instant instant = Instant.ofEpochSecond(1622548800L, 123_456_789);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = InstantConversions.toMap(instant, mockConverter);

        // Assert: verify the map type, size and contents
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        assertThat("Map should contain exactly two entries", result.entrySet(), hasSize(2));

        // Verify the "seconds" entry
        assertTrue("Map should contain key 'seconds'", result.containsKey("seconds"));
        Object seconds = result.get("seconds");
        assertThat("Seconds value should be a Long", seconds, instanceOf(Long.class));
        assertEquals("Seconds value should match the Instant's epoch second",
                Long.valueOf(1622548800L), seconds);

        // Verify the "nanos" entry
        assertTrue("Map should contain key 'nanos'", result.containsKey("nanos"));
        Object nanos = result.get("nanos");
        assertThat("Nanos value should be an Integer", nanos, instanceOf(Integer.class));
        assertEquals("Nanos value should match the Instant's nano part",
                Integer.valueOf(123_456_789), nanos);
    }
}
