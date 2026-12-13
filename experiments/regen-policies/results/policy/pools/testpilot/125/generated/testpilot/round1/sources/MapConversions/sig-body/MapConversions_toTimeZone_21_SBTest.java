package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.TimeZone;

import static org.junit.Assert.*;

public class MapConversions_toTimeZone_21_SBTest {

    @Test
    public void testToTimeZone() {
        // Arrange: create a map that contains the zone identifier under the expected key.
        CompactMap<String, Object> map = new CompactMap<>();
        map.put("zone", "America/New_York");

        // Mock a Converter that knows how to turn a String into a TimeZone.
        Converter mockConverter = Mockito.mock(Converter.class);
        TimeZone expected = TimeZone.getTimeZone("America/New_York");
        Mockito.when(mockConverter.convert("America/New_York", TimeZone.class)).thenReturn(expected);

        // Act: invoke the method under test.
        TimeZone result = MapConversions.toTimeZone(map, mockConverter);

        // Assert: the result should be the TimeZone produced by the mock converter.
        assertNotNull("Resulting TimeZone should not be null", result);
        assertEquals("The TimeZone returned does not match the expected value", expected, result);

        // Verify that the converter was called exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("America/New_York", TimeZone.class);
    }
}
