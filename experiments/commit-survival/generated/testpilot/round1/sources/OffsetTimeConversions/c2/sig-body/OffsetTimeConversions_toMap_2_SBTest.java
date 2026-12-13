package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.util.Map;

/**
 * Tests for {@link OffsetTimeConversions#toMap(Object, Converter)}.
 */
public class OffsetTimeConversions_toMap_2_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a deterministic OffsetTime instance
        OffsetTime offsetTime = OffsetTime.parse("12:34:56.789+02:00");

        // The Converter argument is not used by the implementation, but we provide a mock
        // to verify that it is never interacted with.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, mockConverter);

        // Assert: result is a non‑null map with exactly one entry
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The map implementation should be CompactLinkedMap (as per the source)
        assertTrue("Map should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Verify the key and value
        assertTrue("Map should contain the TIME key",
                result.containsKey(MapConversions.TIME));
        assertEquals("Value should be the string representation of the OffsetTime",
                offsetTime.toString(),
                result.get(MapConversions.TIME));

        // Verify that the converter mock was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
