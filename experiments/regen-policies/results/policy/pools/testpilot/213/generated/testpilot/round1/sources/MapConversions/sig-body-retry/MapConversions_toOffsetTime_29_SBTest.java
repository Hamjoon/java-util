package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toOffsetTime_29_SBTest {

    @Test
    public void testToOffsetTime_WithMapInput() {
        // Arrange – create a mock Converter that knows how to convert the offset string to ZoneOffset
        Converter mockConverter = Mockito.mock(Converter.class);
        String offsetString = "+02:00";
        ZoneOffset zoneOffset = ZoneOffset.ofHours(2);
        Mockito.when(mockConverter.convert(offsetString, ZoneOffset.class)).thenReturn(zoneOffset);

        // Build the source map that MapConversions.toOffsetTime expects
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("hour", 12);
        sourceMap.put("minute", 34);
        sourceMap.put("second", 56);
        sourceMap.put("offset", offsetString);   // the value that will be handed to the mock converter

        OffsetTime expected = OffsetTime.of(12, 34, 56, 0, zoneOffset);

        // Act – invoke the method under test
        OffsetTime actual = MapConversions.toOffsetTime(sourceMap, mockConverter);

        // Assert – the result should be the OffsetTime built from the map values
        assertEquals("Converted OffsetTime does not match expected value", expected, actual);

        // Verify that the converter was called exactly once for the offset conversion
        Mockito.verify(mockConverter).convert(offsetString, ZoneOffset.class);
    }

    @Test
    public void testToOffsetTime_NullInput() {
        // A null source should result in null (dispatch returns null for null input)
        Converter mockConverter = Mockito.mock(Converter.class);
        assertNull("Null input should produce null output",
                MapConversions.toOffsetTime(null, mockConverter));
    }
}
