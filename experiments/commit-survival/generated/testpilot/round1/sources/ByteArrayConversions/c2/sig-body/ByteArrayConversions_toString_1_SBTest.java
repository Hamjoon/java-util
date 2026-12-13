package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ByteArrayConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter whose Options return UTF‑8 charset
        Converter converter = Mockito.mock(Converter.class);
        Converter.Options options = Mockito.mock(Converter.Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act & Assert – null input should yield the empty string constant
        String resultNull = ByteArrayConversions.toString(null, converter);
        assertThat("Null byte array should produce empty string",
                resultNull, is(StringUtilities.EMPTY));

        // Act – non‑null byte array
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String resultHello = ByteArrayConversions.toString(helloBytes, converter);

        // Assert – the returned string must match the original content
        assertThat("Byte array should be converted using the converter's charset",
                resultHello, is("hello"));
    }
}
