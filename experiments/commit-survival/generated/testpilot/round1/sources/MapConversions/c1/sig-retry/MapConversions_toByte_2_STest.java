package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toByte(Object, Converter)}.
 */
public class MapConversions_toByte_2_STest {

    @Test
    public void testToByte_WithMapSource() {
        // Arrange – create a mock Converter that knows how to convert an Integer to a Byte
        Converter converter = Mockito.mock(Converter.class);
        Integer sourceValue = 123;
        Byte expected = Byte.valueOf((byte) 123);
        Mockito.when(converter.convert(sourceValue, Byte.class)).thenReturn(expected);

        // The source object for MapConversions.toByte must be a Map (per its implementation)
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("value", sourceValue);   // the key used by MapConversions is "value"

        // Act – convert a non‑null Map containing an Integer
        Byte actual = MapConversions.toByte(sourceMap, converter);

        // Assert – the conversion result matches the mock's return value
        assertEquals("Conversion of Integer (wrapped in a Map) to Byte should return the mocked value",
                     expected, actual);
        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1)).convert(sourceValue, Byte.class);
    }

    @Test
    public void testToByte_WithNullSource() {
        // Arrange – a mock Converter (should never be used)
        Converter converter = Mockito.mock(Converter.class);

        // Act – convert a null source
        Byte nullResult = MapConversions.toByte(null, converter);

        // Assert – a null source yields null without invoking the converter
        assertNull("Conversion of null should return null", nullResult);
        Mockito.verifyNoInteractions(converter);
    }
}
