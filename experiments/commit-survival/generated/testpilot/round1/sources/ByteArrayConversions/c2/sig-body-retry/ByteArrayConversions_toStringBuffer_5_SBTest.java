package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ByteArrayConversions.toStringBuffer(Object, Converter)} method.
 */
public class ByteArrayConversions_toStringBuffer_5_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a mock Converter and define its behaviour
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("hello", String.class)).thenReturn("HELLO");
        Mockito.when(mockConverter.convert(null, String.class)).thenReturn("null");

        // Act – invoke the method under test with a non‑null value
        StringBuffer sb = ByteArrayConversions.toStringBuffer("hello", mockConverter);

        // Assert – the returned StringBuffer contains the converted string
        assertEquals("HELLO", sb.toString());

        // Verify – the mock Converter was called exactly once with the expected argument
        Mockito.verify(mockConverter, Mockito.times(1)).convert("hello", String.class);

        // Act – invoke the method under test with a null value
        StringBuffer sbNull = ByteArrayConversions.toStringBuffer(null, mockConverter);

        // Assert – the returned StringBuffer contains the string representation of null
        assertEquals("null", sbNull.toString());

        // Verify – the mock Converter was called exactly once with null
        Mockito.verify(mockConverter, Mockito.times(1)).convert(null, String.class);
    }
}
