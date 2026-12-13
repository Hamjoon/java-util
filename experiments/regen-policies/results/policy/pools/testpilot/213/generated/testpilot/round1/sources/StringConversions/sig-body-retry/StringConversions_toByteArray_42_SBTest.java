package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toByteArray(Object, Converter)}.
 */
public class StringConversions_toByteArray_42_SBTest {

    @Test
    public void testToByteArray() {
        // -----------------------------------------------------------------
        // Arrange – create a mock Converter that returns UTF‑8 as the charset
        // -----------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getCharset()).thenReturn(StandardCharsets.UTF_8);

        // -----------------------------------------------------------------
        // 1️⃣  Null input → should return the EMPTY_BYTE_ARRAY (zero‑length)
        // -----------------------------------------------------------------
        assertArrayEquals(new byte[0], StringConversions.toByteArray(null, converter));

        // -----------------------------------------------------------------
        // 2️⃣  Empty string → also returns zero‑length array
        // -----------------------------------------------------------------
        assertArrayEquals(new byte[0], StringConversions.toByteArray("", converter));

        // -----------------------------------------------------------------
        // 3️⃣  Normal string with UTF‑8 charset (the default supplied by the mock)
        // -----------------------------------------------------------------
        String sample = "hello";
        byte[] expectedUtf8 = sample.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expectedUtf8, StringConversions.toByteArray(sample, converter));
    }
}
