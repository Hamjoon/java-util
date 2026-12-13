package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ByteArrayConversions#toString(Object, Converter)}.
 */
public class ByteArrayConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter that returns a mock Options with UTF‑8 charset
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act & Assert – null input should yield the empty string constant
        String nullResult = ByteArrayConversions.toString(null, converter);
        assertEquals(StringUtilities.EMPTY, nullResult);

        // Act & Assert – a non‑null byte array should be converted using the supplied charset
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloResult = ByteArrayConversions.toString(helloBytes, converter);
        assertEquals("hello", helloResult);
    }
}
