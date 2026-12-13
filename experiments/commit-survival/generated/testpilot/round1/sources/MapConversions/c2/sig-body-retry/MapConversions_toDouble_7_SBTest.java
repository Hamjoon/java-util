package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toDouble(Object, Converter)}.
 */
public class MapConversions_toDouble_7_SBTest {

    @Test
    public void testToDouble() {
        // Arrange – a mock Converter that knows how to turn a numeric String into a Double
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123.45", Double.class)).thenReturn(123.45);
        Mockito.when(mockConverter.convert(5.5, Double.class)).thenReturn(5.5);

        // 1) Converting a map that contains a numeric String value
        CompactLinkedMap mapWithString = new CompactLinkedMap();
        mapWithString.put("value", "123.45");   // MapConversions looks for a single entry or a "value" key

        Double fromStringMap = MapConversions.toDouble(mapWithString, mockConverter);
        assertEquals(Double.valueOf(123.45), fromStringMap);

        // 2) Converting a map that contains a plain Double value (should bypass the Converter)
        CompactLinkedMap mapWithDouble = new CompactLinkedMap();
        mapWithDouble.put("value", 5.5);

        Double fromDoubleMap = MapConversions.toDouble(mapWithDouble, mockConverter);
        assertEquals(Double.valueOf(5.5), fromDoubleMap);
    }
}
