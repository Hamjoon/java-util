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
        // Arrange – create a mock Converter that returns a predictable String
        Converter mockConverter = Mockito.mock(Converter.class);
        byte[] input = new byte[] { 65, 66, 67 }; // corresponds to "ABC"

        // Stub the ConverterOptions so that ByteArrayConversions can obtain a charset
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // The ByteArrayConversions implementation ultimately calls
        // converter.convert(from, String.class).  We stub that call.
        Mockito.when(mockConverter.convert(Mockito.eq(input), Mockito.eq(String.class)))
               .thenReturn("ABC");

        // Act – invoke the method under test
        CharBuffer result = ByteArrayConversions.toCharBuffer(input, mockConverter);

        // Assert – the CharBuffer should wrap the String returned by the mock
        assertNotNull("Resulting CharBuffer must not be null", result);
        assertEquals("CharBuffer content must match the mocked String", "ABC", result.toString());

        // Verify that the mock was used exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(input), Mockito.eq(String.class));
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verify(mockOptions, Mockito.times(1)).getCharset();
    }
}
