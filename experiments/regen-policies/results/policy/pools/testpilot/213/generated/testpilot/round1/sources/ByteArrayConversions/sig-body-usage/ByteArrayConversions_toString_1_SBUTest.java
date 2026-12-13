package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteArrayConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange – mock a Converter that returns an Options object with a known charset
        Converter mockConverter = mock(Converter.class);
        Converter.Options mockOptions = mock(Converter.Options.class);
        Charset testCharset = StandardCharsets.UTF_8;

        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(testCharset);

        // Act & Assert – null byte array should yield an empty string
        String resultNull = ByteArrayConversions.toString(null, mockConverter);
        assertEquals(StringUtilities.EMPTY, resultNull);

        // Act & Assert – non‑null byte array should be converted using the provided charset
        byte[] helloBytes = "hello".getBytes(testCharset);
        String resultHello = ByteArrayConversions.toString(helloBytes, mockConverter);
        assertEquals("hello", resultHello);
    }
}
