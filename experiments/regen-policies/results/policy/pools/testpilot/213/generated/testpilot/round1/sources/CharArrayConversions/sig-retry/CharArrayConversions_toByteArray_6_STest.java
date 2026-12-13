package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;

/**
 * Tests for {@link CharArrayConversions#toByteArray(Object, Converter)}.
 */
public class CharArrayConversions_toByteArray_6_STest {

    @Test
    public void testToByteArray() {
        // Arrange – a mock Converter that must not be invoked for char[] or CharSequence inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the ConverterOptions to avoid NPE inside CharArrayConversions
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – convert a char[] to a byte[]
        char[] chars = new char[] { 'A', 'B', 'C' }; // 65, 66, 67
        byte[] bytesFromCharArray = CharArrayConversions.toByteArray(chars, mockConverter);

        // Assert – the resulting byte[] contains the same numeric values as the chars
        assertArrayEquals(new byte[] { 65, 66, 67 }, bytesFromCharArray);

        // Act – convert a String (CharSequence) to a byte[]
        String text = "XYZ"; // 88, 89, 90
        byte[] bytesFromString = CharArrayConversions.toByteArray(text, mockConverter);

        // Assert – the resulting byte[] contains the same numeric values as the characters
        assertArrayEquals(new byte[] { 88, 89, 90 }, bytesFromString);

        // Verify – the mock Converter was never used for these conversions
        Mockito.verifyNoInteractions(mockConverter);
    }
}
