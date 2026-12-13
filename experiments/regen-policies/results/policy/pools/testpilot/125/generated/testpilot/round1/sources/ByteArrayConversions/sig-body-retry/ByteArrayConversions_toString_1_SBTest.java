package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

public class ByteArrayConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter that returns UTF‑8 charset from its options
        // Use deep stubs so we can stub getOptions().getCharset() without needing the concrete Options class
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act & Assert – null byte array should yield the empty constant
        String resultNull = ByteArrayConversions.toString(null, converter);
        assertEquals(StringUtilities.EMPTY, resultNull);

        // Act & Assert – non‑null byte array should be converted using the supplied charset
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String resultHello = ByteArrayConversions.toString(helloBytes, converter);
        assertEquals("hello", resultHello);
    }
}
