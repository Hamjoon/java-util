package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toMonthDay_35_STest {

    @Test
    public void testToMonthDay() {
        // Arrange – a map that contains a key the conversion logic recognises.
        // MapConversions.toMonthDay expects one of the keys: "monthDay", "value" or "_v".
        // Supplying the ISO‑8601 representation of a MonthDay under the "value" key works.
        Map<String, Object> source = new HashMap<>();
        source.put("value", "--12-25");   // ISO‑8601 MonthDay string (December 25)

        // Mock a Converter – the conversion routine may call converter.convert(...)
        // for the map entry, but we simply return the supplied argument unchanged.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Integer.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        MonthDay result = MapConversions.toMonthDay(source, converter);

        // Assert – the result must be the expected MonthDay instance
        assertNotNull("Result should not be null", result);
        assertEquals("Month should be December (12)", 12, result.getMonthValue());
        assertEquals("Day should be 25", 25, result.getDayOfMonth());
    }
}
