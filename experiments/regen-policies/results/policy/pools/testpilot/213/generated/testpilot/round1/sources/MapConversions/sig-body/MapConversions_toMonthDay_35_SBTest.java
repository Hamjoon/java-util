package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class MapConversions_toMonthDay_35_SBTest {

    @Test
    public void testToMonthDay() {
        // Arrange – a map that contains the month and day keys expected by MapConversions
        Map<String, Object> source = new HashMap<>();
        source.put("month", 5);
        source.put("day", 10);

        // Mock a Converter – the real implementation is not needed for this unit test.
        // We simply make it return the supplied value for Integer conversion and act as an identity
        // for any other conversion request.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.eq(5), Mockito.eq(Integer.class))).thenReturn(5);
        Mockito.when(converter.convert(Mockito.eq(10), Mockito.eq(Integer.class))).thenReturn(10);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        MonthDay result = MapConversions.toMonthDay(source, converter);

        // Assert – the result should be a MonthDay representing May 10th
        assertEquals(MonthDay.of(5, 10), result);
    }
}
