package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayConversions#toCharBuffer(Object, Converter)}.
 */
public class ByteArrayConversions_toCharBuffer_3_SBTest {

    @Test
    public void testToCharBuffer() {
        // Arrange – create a mock Converter that always returns a known String
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the conversion itself
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("mocked‑string");

        // Stub the options required by the implementation (charset must be non‑null)
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the method under test with an arbitrary object (a byte array in this case)
        byte[] source = new byte[] {0x01, 0x02, 0x03};
        CharBuffer result = ByteArrayConversions.toCharBuffer(source, mockConverter);

        // Assert – the CharBuffer should contain the string supplied by the mock Converter
        assertNotNull("Resulting CharBuffer must not be null", result);
        assertEquals("CharBuffer content must match the mocked string",
                     "mocked‑string", result.toString());

        // Verify that the Converter was asked to convert the original object to a String
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(source), Mockito.eq(String.class));
    }
}
