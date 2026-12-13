package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Fixed test for {@link ByteArrayConversions#toString(byte[], Converter)}.
 * The original test failed because {@code Converter.Options} does not exist.
 * The correct options class is {@code ConverterOptions}, which is now used.
 */
public class ByteArrayConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter whose options return UTF‑8 charset
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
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
