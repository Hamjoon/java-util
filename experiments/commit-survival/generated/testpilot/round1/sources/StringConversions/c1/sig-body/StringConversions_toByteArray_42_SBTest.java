package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;

public class StringConversions_toByteArray_42_SBTest {

    @Test
    public void testToByteArray() {
        // Create a mock Converter that returns UTF‑8 as the charset via deep stubs.
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getCharset()).thenReturn(StandardCharsets.UTF_8);

        // 1. Normal, non‑empty string – should be converted using the supplied charset.
        String nonEmpty = "Café";
        byte[] expectedNonEmpty = nonEmpty.getBytes(StandardCharsets.UTF_8);
        byte[] actualNonEmpty = StringConversions.toByteArray(nonEmpty, converter);
        assertArrayEquals("Byte array for a normal string must match UTF‑8 bytes", expectedNonEmpty, actualNonEmpty);

        // 2. Empty string – should return the library's EMPTY_BYTE_ARRAY (an empty array).
        byte[] expectedEmpty = new byte[0];
        byte[] actualEmpty = StringConversions.toByteArray("", converter);
        assertArrayEquals("Empty string must produce an empty byte array", expectedEmpty, actualEmpty);

        // 3. Null input – should also return an empty byte array.
        byte[] actualNull = StringConversions.toByteArray(null, converter);
        assertArrayEquals("Null input must produce an empty byte array", expectedEmpty, actualNull);
    }
}
