package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;

/**
 * Tests for {@link OffsetTimeConversions#toMap(Object, Converter)}.
 *
 * The current implementation of {@code OffsetTimeConversions.toMap} returns a map that
 * contains a single entry with the key {@code "time"} whose value is the string
 * representation of the supplied {@link OffsetTime}.  This test reflects that
 * behaviour.
 */
public class OffsetTimeConversions_toMap_2_STest {

    @Test
    public void testToMap() {
        // Arrange – create a concrete OffsetTime instance
        ZoneOffset zoneOffset = ZoneOffset.ofHoursMinutes(5, 30);
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, zoneOffset);

        // Arrange – mock a Converter (the implementation no longer uses it for the
        // offset, but we keep the mock to verify that it is *not* called).
        Converter mockConverter = Mockito.mock(Converter.class);
        // (no stubbing – we just want to be able to verify that it is never used)

        // Act – invoke the method under test
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, mockConverter);

        // Assert – the result map must contain exactly one entry with key "time"
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Result map should contain exactly one entry", 1, result.size());
        assertThat(result.keySet(), Matchers.contains("time"));

        // The value should be the standard ISO‑8601 string representation of the OffsetTime
        assertEquals("The 'time' entry should contain the ISO‑8601 string of the OffsetTime",
                     offsetTime.toString(),
                     result.get("time"));

        // Verify that the mock converter was *not* consulted (the current implementation
        // does not delegate any work to the Converter for OffsetTime).
        Mockito.verifyNoInteractions(mockConverter);
    }
}
