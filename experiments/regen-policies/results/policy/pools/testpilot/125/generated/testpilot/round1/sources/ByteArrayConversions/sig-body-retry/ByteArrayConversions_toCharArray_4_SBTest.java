package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

/**
 * Fixed test for {@link ByteArrayConversions#toCharArray(Object, Converter)}.
 *
 * The original test passed a {@link String} directly to {@code toCharArray},
 * which caused a {@code ClassCastException} because the implementation
 * expects a {@code byte[]} (or a conversion to {@code byte[]}) as the source.
 *
 * This version supplies {@code byte[]} values for the first two cases and
 * configures the mock {@link Converter} to return a {@code byte[]} for the
 * custom object case.
 */
public class ByteArrayConversions_toCharArray_4_SBTest {

    @Test
    public void testToCharArray() {
        // 1. Direct String input – provide its UTF‑8 bytes
        byte[] stringBytes = "abc".getBytes(StandardCharsets.UTF_8);
        char[] fromString = ByteArrayConversions.toCharArray(stringBytes, null);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, fromString);

        // 2. byte[] input – the method should treat the bytes as a UTF‑8 string
        byte[] bytes = "xyz".getBytes(StandardCharsets.UTF_8);
        char[] fromBytes = ByteArrayConversions.toCharArray(bytes, null);
        assertArrayEquals(new char[]{'x', 'y', 'z'}, fromBytes);

        // 3. Arbitrary object with a mocked Converter – the mock supplies the byte[]
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, byte[].class))
               .thenReturn("mocked".getBytes(StandardCharsets.UTF_8));

        char[] fromCustom = ByteArrayConversions.toCharArray(custom, mockConverter);
        assertArrayEquals(new char[]{'m', 'o', 'c', 'k', 'e', 'd'}, fromCustom);

        // Verify that the converter was actually invoked with the expected target type
        Mockito.verify(mockConverter).convert(custom, byte[].class);
    }
}
