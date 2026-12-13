package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Period;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class MapConversions_toPeriod_37_SBTest {

    @Test
    public void testToPeriod() {
        // Arrange – a map that contains the period components
        Map<String, Object> source = new HashMap<>();
        source.put("years", 2);
        source.put("months", 3);
        source.put("days", 5);

        // A mock Converter that simply returns the supplied value unchanged.
        // This mimics the behaviour of the real Converter for simple numeric types.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Period result = MapConversions.toPeriod(source, mockConverter);

        // Assert – the resulting Period must match the values supplied in the map
        assertEquals(Period.of(2, 3, 5), result);
    }
}
