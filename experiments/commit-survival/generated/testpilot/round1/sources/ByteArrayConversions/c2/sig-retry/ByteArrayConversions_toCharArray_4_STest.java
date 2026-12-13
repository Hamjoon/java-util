package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Tests for {@link ByteArrayConversions#toCharArray(Object, Converter)}.
 */
public class ByteArrayConversions_toCharArray_4_STest {

    @Test
    public void testToCharArray() {
        // -----------------------------------------------------------------
        // 1. Verify that a provided Converter is used when the source object is a byte[]
        // -----------------------------------------------------------------
        byte[] sourceBytes = new byte[]{65, 66, 67}; // 'A','B','C'
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the options/charset chain that ByteArrayConversions expects
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        char[] convertedChars = new char[]{'X', 'Y', 'Z'};
        // The mock should be asked to convert the exact byte[] instance to a char[]
        Mockito.when(mockConverter.convert(sourceBytes, char[].class)).thenReturn(convertedChars);

        char[] result = ByteArrayConversions.toCharArray(sourceBytes, mockConverter);
        // The method should return exactly what the mock supplied
        assertSame("Result should be the array returned by the mock converter", convertedChars, result);
        // Verify that the mock was called once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sourceBytes, char[].class);

        // -----------------------------------------------------------------
        // 2. Verify that a char[] input is returned unchanged (no conversion)
        // -----------------------------------------------------------------
        char[] originalCharArray = new char[]{'p', 'q', 'r'};
        result = ByteArrayConversions.toCharArray(originalCharArray, mockConverter);
        assertSame("When the source is already a char[], the same instance should be returned", originalCharArray, result);

        // -----------------------------------------------------------------
        // 3. Verify that a String input is converted to a char[] via its toCharArray()
        // -----------------------------------------------------------------
        String sourceString = "hello";
        result = ByteArrayConversions.toCharArray(sourceString, mockConverter);
        assertArrayEquals("String should be converted to its char[] representation", sourceString.toCharArray(), result);

        // -----------------------------------------------------------------
        // 4. Verify that a null input yields null (regardless of the converter)
        // -----------------------------------------------------------------
        result = ByteArrayConversions.toCharArray(null, mockConverter);
        assertNull("Null input should result in null output", result);
    }
}
