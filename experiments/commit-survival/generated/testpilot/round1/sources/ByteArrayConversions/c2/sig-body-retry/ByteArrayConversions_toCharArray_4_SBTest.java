package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayConversions#toCharArray(Object, Converter)}.
 */
public class ByteArrayConversions_toCharArray_4_SBTest {

    @Test
    public void testToCharArray() {
        // Arrange – a mock Converter that knows how to turn an Integer into a String
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.eq(123), Mockito.eq(String.class)))
               .thenReturn("one two three");

        // Act & Assert – passing a byte[] should return its char[] without invoking the converter
        byte[] byteArray = new byte[] {'a', 'b', 'c'};
        char[] fromBytes = ByteArrayConversions.toCharArray(byteArray, converter);
        assertArrayEquals(new char[] {'a', 'b', 'c'}, fromBytes);
        Mockito.verify(converter, Mockito.never()).convert(Mockito.any(), Mockito.eq(String.class));

        // Act & Assert – passing a non‑String (Integer) should use the converter and return its char[]
        char[] fromInt = ByteArrayConversions.toCharArray(123, converter);
        assertArrayEquals("one two three".toCharArray(), fromInt);
        Mockito.verify(converter, Mockito.times(1)).convert(123, String.class);
    }
}
