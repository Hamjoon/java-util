package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Period;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class MapConversions_toPeriod_35_SBTest {

    @Test
    public void testToPeriod() {
        // Arrange: create a map with year, month and day entries
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("years", "5");
        map.put("months", "2");
        map.put("days", "10");

        // Mock a Converter that simply parses the incoming value to an Integer
        Converter converter = Mockito.mock(Converter.class);
        when(converter.convert(eq("5"), eq(int.class))).thenReturn(5);
        when(converter.convert(eq("2"), eq(int.class))).thenReturn(2);
        when(converter.convert(eq("10"), eq(int.class))).thenReturn(10);
        // Default values (when key is missing) are numbers, we also need to handle those
        when(converter.convert(eq(0), eq(int.class))).thenReturn(0);

        // Act: invoke the method under test
        Period result = MapConversions.toPeriod(map, converter);

        // Assert: the Period should reflect the values from the map
        assertEquals(Period.of(5, 2, 10), result);

        // Verify that the converter was called exactly three times with the expected arguments
        verify(converter, times(1)).convert(eq("5"), eq(int.class));
        verify(converter, times(1)).convert(eq("2"), eq(int.class));
        verify(converter, times(1)).convert(eq("10"), eq(int.class));
        // No other interactions should have occurred
        verifyNoMoreInteractions(converter);
    }
}
