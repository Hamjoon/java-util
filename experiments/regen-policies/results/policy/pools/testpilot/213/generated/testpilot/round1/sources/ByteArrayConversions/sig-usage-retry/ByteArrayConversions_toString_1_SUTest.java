package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteArrayConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // -------------------------------------------------
        // Arrange – a mock Converter for the non‑byte cases
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer intInput = 42;
        Mockito.when(mockConverter.convert(intInput, String.class)).thenReturn("42");

        // -------------------------------------------------
        // 1. Null input should return an empty string (converter not used)
        // -------------------------------------------------
        assertEquals("", ByteArrayConversions.toString(null, mockConverter));

        // -------------------------------------------------
        // 2. Primitive byte[] – should be turned into a String
        // -------------------------------------------------
        byte[] primitiveBytes = new byte[] { 65, 66, 67 }; // "ABC"
        String expectedFromPrimitive = new String(primitiveBytes);
        assertEquals(expectedFromPrimitive,
                     ByteArrayConversions.toString(primitiveBytes, mockConverter));

        // -------------------------------------------------
        // 3. Wrapper Byte[] – should be turned into the same String
        // -------------------------------------------------
        Byte[] wrapperBytes = new Byte[] { 65, 66, 67 };
        assertEquals(expectedFromPrimitive,
                     ByteArrayConversions.toString(wrapperBytes, mockConverter));

        // -------------------------------------------------
        // 4. Already a String – should be returned unchanged
        // -------------------------------------------------
        String original = "hello world";
        assertEquals(original,
                     ByteArrayConversions.toString(original, mockConverter));

        // -------------------------------------------------
        // 5. Any other object – conversion delegated to Converter
        // -------------------------------------------------
        assertEquals("42",
                     ByteArrayConversions.toString(intInput, mockConverter));
        Mockito.verify(mockConverter).convert(intInput, String.class);
    }
}
