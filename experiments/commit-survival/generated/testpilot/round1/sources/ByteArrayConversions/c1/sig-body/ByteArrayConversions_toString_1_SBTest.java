package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteArrayConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Mock the Converter and its Options to return a known charset (UTF‑8)
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // 1. Verify that a null byte array returns the empty string constant
        String nullResult = ByteArrayConversions.toString(null, converter);
        assertEquals(StringUtilities.EMPTY, nullResult);

        // 2. Verify that a non‑null byte array is converted using the supplied charset
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloResult = ByteArrayConversions.toString(helloBytes, converter);
        assertEquals("hello", helloResult);
    }
}
