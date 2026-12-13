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
        // Arrange – a map that contains a key that MapConversions recognises for MonthDay conversion.
        // According to the implementation the map must contain one of the keys: "monthDay", "value", or "_v".
        // We use the "value" key and store a MonthDay instance directly.
        Map<String, Object> source = new HashMap<>();
        MonthDay expected = MonthDay.of(5, 10);
        source.put("value", expected);

        // Mock a Converter – the real implementation is not needed for this unit test.
        // We simply make it act as an identity function for any conversion request.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        MonthDay result = MapConversions.toMonthDay(source, converter);

        // Assert – the result should be the MonthDay we placed in the map
        assertEquals(expected, result);
    }
}
