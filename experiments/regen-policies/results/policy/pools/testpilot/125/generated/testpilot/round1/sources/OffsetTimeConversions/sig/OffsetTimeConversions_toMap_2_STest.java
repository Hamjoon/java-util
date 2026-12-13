package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class OffsetTimeConversions_toMap_2_STest {

    @Test
    public void testToMap() {
        // Arrange – create a sample OffsetTime
        ZoneOffset zoneOffset = ZoneOffset.ofHoursMinutes(2, 0); // +02:00
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, zoneOffset);

        // Mock a Converter that will be used for the ZoneOffset conversion
        @SuppressWarnings("unchecked")
        Converter<Object> converter = (Converter<Object>) Mockito.mock(Converter.class);
        // When the converter is asked to convert the ZoneOffset, return its string representation
        Mockito.when(converter.convert(zoneOffset, String.class)).thenReturn(zoneOffset.getId());

        // Act – invoke the method under test
        Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, converter);

        // Assert – the map contains the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertThat(result.keySet(), containsInAnyOrder("hour", "minute", "second", "nano", "offset"));

        assertEquals(13, result.get("hour"));
        assertEquals(45, result.get("minute"));
        assertEquals(30, result.get("second"));
        assertEquals(123_456_789, result.get("nano"));
        assertEquals(zoneOffset.getId(), result.get("offset"));

        // Verify that the converter was used exactly once for the offset conversion
        Mockito.verify(converter, Mockito.times(1)).convert(zoneOffset, String.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}
