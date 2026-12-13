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
        Map<String, Object> periodComponents = new HashMap<>();
        periodComponents.put("years", 2);
        periodComponents.put("months", 3);
        periodComponents.put("days", 5);

        // The MapConversions implementation expects the map to contain a
        // top‑level key named "period", "value", or "_v".  We wrap the
        // component map under the required key.
        Map<String, Object> source = new HashMap<>();
        source.put("period", periodComponents);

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
