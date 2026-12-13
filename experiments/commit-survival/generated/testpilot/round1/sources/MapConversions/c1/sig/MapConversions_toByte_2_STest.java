package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toByte(Object, Converter)}.
 */
public class MapConversions_toByte_2_STest {

    @Test
    public void testToByte() {
        // Arrange – create a mock Converter that knows how to convert an Integer to a Byte
        Converter converter = Mockito.mock(Converter.class);
        Integer source = 123;
        Byte expected = Byte.valueOf((byte) 123);
        Mockito.when(converter.convert(Mockito.eq(source), Mockito.eq(Byte.class)))
               .thenReturn(expected);

        // Act – convert a non‑null Integer
        Byte actual = MapConversions.toByte(source, converter);

        // Assert – the conversion result matches the mock's return value
        assertEquals("Conversion of Integer to Byte should return the mocked value", expected, actual);
        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1)).convert(source, Byte.class);

        // Act – convert a null source
        Byte nullResult = MapConversions.toByte(null, converter);

        // Assert – a null source yields null without invoking the converter
        assertNull("Conversion of null should return null", nullResult);
        Mockito.verify(converter, Mockito.never()).convert(Mockito.isNull(), Mockito.any());
    }
}
