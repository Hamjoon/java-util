package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class MapConversions_toMonthDay_33_SBTest {

    @Test
    public void testToMonthDay() {
        // Arrange – create a map that contains both month and day entries
        Map<String, Object> map = new CompactMap<>();
        map.put("month", "5");   // values can be any type; the Converter will turn them into int
        map.put("day",   "10");

        // Mock the Converter – it should be asked to convert the two entries to int
        Converter converter = Mockito.mock(Converter.class);
        when(converter.convert(eq("5"), eq(int.class))).thenReturn(5);
        when(converter.convert(eq("10"), eq(int.class))).thenReturn(10);

        // Act – invoke the method under test
        MonthDay result = MapConversions.toMonthDay(map, converter);

        // Assert – the result must be the expected MonthDay
        assertEquals(MonthDay.of(5, 10), result);

        // Verify that the converter was called exactly twice with the expected arguments
        verify(converter, times(1)).convert(eq("5"), eq(int.class));
        verify(converter, times(1)).convert(eq("10"), eq(int.class));
        verifyNoMoreInteractions(converter);
    }
}
