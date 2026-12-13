package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

public class ByteArrayConversions_toCharArray_4_SBTest {

    @Test
    public void testToCharArray() {
        // 1. Direct String input – should return the same characters
        char[] fromString = ByteArrayConversions.toCharArray("abc", null);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, fromString);

        // 2. byte[] input – the method should treat the bytes as a UTF‑8 string
        byte[] bytes = "xyz".getBytes(StandardCharsets.UTF_8);
        char[] fromBytes = ByteArrayConversions.toCharArray(bytes, null);
        assertArrayEquals(new char[]{'x', 'y', 'z'}, fromBytes);

        // 3. Arbitrary object with a mocked Converter – the mock supplies the String
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, String.class)).thenReturn("mocked");
        char[] fromCustom = ByteArrayConversions.toCharArray(custom, mockConverter);
        assertArrayEquals(new char[]{'m', 'o', 'c', 'k', 'e', 'd'}, fromCustom);
        // Verify that the converter was actually invoked
        Mockito.verify(mockConverter).convert(custom, String.class);
    }
}
