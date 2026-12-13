package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConversionOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

public class StringConversions_toByteArray_42_SBTest {

    @Test
    public void testToByteArray() {
        // Arrange – create a mock Converter that returns UTF‑8 charset
        Converter converter = Mockito.mock(Converter.class);
        ConversionOptions options = Mockito.mock(ConversionOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act & Assert – null input should yield the EMPTY_BYTE_ARRAY (zero‑length)
        byte[] resultNull = StringConversions.toByteArray(null, converter);
        assertNotNull("Result must not be null", resultNull);
        assertEquals("Empty input should produce zero‑length array", 0, resultNull.length);

        // Act & Assert – empty string input should also yield zero‑length array
        byte[] resultEmpty = StringConversions.toByteArray("", converter);
        assertNotNull("Result must not be null", resultEmpty);
        assertEquals("Empty string should produce zero‑length array", 0, resultEmpty.length);

        // Act & Assert – normal string conversion respects the charset
        String testString = "Café"; // contains a non‑ASCII character
        byte[] expected = testString.getBytes(StandardCharsets.UTF_8);
        byte[] actual = StringConversions.toByteArray(testString, converter);
        assertArrayEquals("Byte array should match UTF‑8 encoding of the string", expected, actual);

        // Act & Assert – object with custom toString()
        Object customObj = new Object() {
            @Override
            public String toString() {
                return "Hello World";
            }
        };
        byte[] expectedObj = "Hello World".getBytes(StandardCharsets.UTF_8);
        byte[] actualObj = StringConversions.toByteArray(customObj, converter);
        assertArrayEquals("Byte array should be derived from object's toString()", expectedObj, actualObj);
    }
}
