package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class MapConversions_toMonthDay_33_SBTest {

    @Test
    public void testToMonthDay() {
        // Arrange: create a map that contains the expected keys
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.MONTH, "5");   // month as a String
        map.put(MapConversions.DAY, "15");   // day as a String

        // Mock a Converter that will convert the String values to ints
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(eq("5"), eq(int.class))).thenReturn(5);
        Mockito.when(converter.convert(eq("15"), eq(int.class))).thenReturn(15);

        // Act: invoke the method under test
        MonthDay result = MapConversions.toMonthDay(map, converter);

        // Assert: the result should be the correct MonthDay instance
        assertEquals(MonthDay.of(5, 15), result);

        // Verify that the converter was called exactly twice with the expected arguments
        verify(converter, times(1)).convert(eq("5"), eq(int.class));
        verify(converter, times(1)).convert(eq("15"), eq(int.class));
    }
}
