package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class MapConversions_toOffsetTime_29_SBTest {

    @Test
    public void testToOffsetTime() {
        // Arrange – create a mock Converter that knows how to convert a String to OffsetTime
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "12:34:56+02:00";
        OffsetTime expected = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2));

        // Stub the convert method for the exact arguments we expect
        Mockito.when(mockConverter.convert(source, OffsetTime.class)).thenReturn(expected);

        // Act – invoke the method under test
        OffsetTime actual = MapConversions.toOffsetTime(source, mockConverter);

        // Assert – the result should be the OffsetTime we stubbed
        assertEquals("Converted OffsetTime does not match expected value", expected, actual);
        // Verify that the converter was called exactly once with the correct parameters
        Mockito.verify(mockConverter).convert(source, OffsetTime.class);

        // Additional check – a null source should result in null (dispatch returns null for null input)
        assertNull("Null input should produce null output", MapConversions.toOffsetTime(null, mockConverter));
    }
}
