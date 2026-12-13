package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayConversions#toCharBuffer(Object, Converter)}.
 */
public class ByteArrayConversions_toCharBuffer_3_SBTest {

    @Test
    public void testToCharBuffer() {
        // Arrange – create a mock Converter that will return a predictable String
        Converter mockConverter = Mockito.mock(Converter.class);

        // Provide a non‑null ConverterOptions with a charset to avoid NPE inside the method under test
        ConverterOptions options = new ConverterOptions();
        options.setCharset(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // First scenario: a byte[] input
        byte[] byteInput = new byte[]{65, 66, 67}; // represents "ABC"
        Mockito.when(mockConverter.convert(Mockito.eq(byteInput), Mockito.eq(String.class)))
               .thenReturn("XYZ");

        // Act
        CharBuffer resultFromBytes = ByteArrayConversions.toCharBuffer(byteInput, mockConverter);

        // Assert
        assertNotNull("Resulting CharBuffer should not be null", resultFromBytes);
        assertEquals("CharBuffer should contain the string returned by the mock converter",
                     "XYZ", resultFromBytes.toString());

        // Second scenario: a plain String input
        String stringInput = "hello";
        Mockito.when(mockConverter.convert(Mockito.eq(stringInput), Mockito.eq(String.class)))
               .thenReturn("world");

        CharBuffer resultFromString = ByteArrayConversions.toCharBuffer(stringInput, mockConverter);
        assertNotNull("Resulting CharBuffer should not be null for String input", resultFromString);
        assertEquals("CharBuffer should contain the string returned by the mock converter for String input",
                     "world", resultFromString.toString());

        // Verify that the mock converter was invoked exactly twice (once per call)
        Mockito.verify(mockConverter, Mockito.times(2))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }
}
