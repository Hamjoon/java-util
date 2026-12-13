package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.CompactLinkedMap;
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
 */
public class OffsetTimeConversions_toMap_2_STest {

    @Test
    public void testToMap() {
        // Arrange – create a concrete OffsetTime instance
        ZoneOffset zoneOffset = ZoneOffset.ofHoursMinutes(5, 30);
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, zoneOffset);

        // Arrange – mock a Converter that will be used by the conversion routine.
        // The conversion routine is expected to ask the Converter to turn the ZoneOffset
        // into a String representation.  We make the mock return the exact string that
        // OffsetTime#getOffset().toString() would produce.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(zoneOffset), Mockito.eq(String.class)))
               .thenReturn(zoneOffset.toString());

        // Act – invoke the method under test
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, mockConverter);

        // Assert – the result map must not be null and must contain the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertThat(result.keySet(), Matchers.containsInAnyOrder("hour", "minute", "second", "nano", "offset"));

        assertEquals("Hour field should match", 13, result.get("hour"));
        assertEquals("Minute field should match", 45, result.get("minute"));
        assertEquals("Second field should match", 30, result.get("second"));
        assertEquals("Nano field should match", 123_456_789, result.get("nano"));
        assertEquals("Offset field should be the string supplied by the mock converter",
                     zoneOffset.toString(), result.get("offset"));

        // Verify that the mock converter was actually consulted for the offset conversion
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(zoneOffset), Mockito.eq(String.class));
    }
}
