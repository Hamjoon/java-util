package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toDouble(Object, Converter)}.
 */
public class MapConversions_toDouble_7_SBTest {

    @Test
    public void testToDouble() {
        // Arrange – create a mock Converter that knows how to turn a String into a Double
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.eq("123.45"), Mockito.eq(Double.class)))
               .thenReturn(123.45);
        Mockito.when(converter.convert(Mockito.isNull(), Mockito.eq(Double.class)))
               .thenReturn(null);

        // Act – convert a valid numeric string wrapped in a Map
        Map<String, Object> map = new HashMap<>();
        map.put("value", "123.45");               // MapConversions expects a Map, not a raw String
        Double fromMap = MapConversions.toDouble(map, converter);

        // Assert – the mock should have been used and the correct Double returned
        assertEquals(Double.valueOf(123.45), fromMap);

        // Act – convert a null reference
        Double fromNull = MapConversions.toDouble(null, converter);

        // Assert – null input yields null output
        assertNull(fromNull);
    }
}
