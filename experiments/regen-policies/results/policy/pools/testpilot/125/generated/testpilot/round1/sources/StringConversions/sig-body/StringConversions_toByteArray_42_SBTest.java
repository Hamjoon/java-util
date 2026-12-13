package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.mockito.Mockito.*;

public class StringConversions_toByteArray_42_SBTest {

    @Test
    public void testToByteArray() {
        // Arrange – create a mock Converter that returns a ConverterOptions with a known charset
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // 1. Null input should yield an empty byte array
        byte[] resultNull = StringConversions.toByteArray(null, mockConverter);
        assertNotNull("Result should not be null", resultNull);
        assertEquals("Null input should produce empty array", 0, resultNull.length);

        // 2. Empty string input should also yield an empty byte array
        byte[] resultEmpty = StringConversions.toByteArray("", mockConverter);
        assertNotNull("Result should not be null", resultEmpty);
        assertEquals("Empty string should produce empty array", 0, resultEmpty.length);

        // 3. Regular ASCII string conversion
        String ascii = "Hello, World!";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        byte[] resultAscii = StringConversions.toByteArray(ascii, mockConverter);
        assertArrayEquals("ASCII string conversion failed", expectedAscii, resultAscii);

        // 4. String with non‑ASCII characters (e.g., accented characters)
        String unicode = "café ☕";
        byte[] expectedUnicode = unicode.getBytes(StandardCharsets.UTF_8);
        byte[] resultUnicode = StringConversions.toByteArray(unicode, mockConverter);
        assertArrayEquals("Unicode string conversion failed", expectedUnicode, resultUnicode);
    }
}
