package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConversionOptions;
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
        // Arrange – create a mock Converter that returns a mock ConversionOptions
        // -----------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        ConversionOptions options = Mockito.mock(ConversionOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // -----------------------------------------------------------------
        // 1️⃣  Null input → should return the EMPTY_BYTE_ARRAY (zero‑length)
        // -----------------------------------------------------------------
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        assertArrayEquals(new byte[0], StringConversions.toByteArray(null, converter));

        // -----------------------------------------------------------------
        // 2️⃣  Empty string → also returns zero‑length array
        // -----------------------------------------------------------------
        assertArrayEquals(new byte[0], StringConversions.toByteArray("", converter));

        // -----------------------------------------------------------------
        // 3️⃣  Normal string with UTF‑8 charset
        // -----------------------------------------------------------------
        String sample = "hello";
        byte[] expectedUtf8 = sample.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expectedUtf8, StringConversions.toByteArray(sample, converter));

        // -----------------------------------------------------------------
        // 4️⃣  Same string with a different charset (UTF‑16) – verifies that
        //     the charset supplied by the Converter is honoured.
        // -----------------------------------------------------------------
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_16);
        byte[] expectedUtf16 = sample.getBytes(StandardCharsets.UTF_16);
        assertArrayEquals(expectedUtf16, StringConversions.toByteArray(sample, converter));
    }
}
