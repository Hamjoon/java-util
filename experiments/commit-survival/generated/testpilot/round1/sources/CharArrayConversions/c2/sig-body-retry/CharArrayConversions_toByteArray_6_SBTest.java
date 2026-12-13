package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link CharArrayConversions#toByteArray(Object, Converter)}.
 */
public class CharArrayConversions_toByteArray_6_SBTest {

    @Test
    public void testToByteArray() {
        // Arrange – a simple char array and a String that should produce the same byte representation
        char[] charArray = new char[] { 'J', 'u', 'n', 'i', 't', '4' };
        String string = new String(charArray);
        // The Converter now requires a ConverterOptions instance; using default options.
        Converter converter = new Converter(new ConverterOptions());

        // Act – convert both inputs to byte arrays
        byte[] bytesFromArray = CharArrayConversions.toByteArray(charArray, converter);
        byte[] bytesFromString = CharArrayConversions.toByteArray(string, converter);

        // Expected byte representation using UTF‑8 (the charset used by CharArrayConversions)
        byte[] expected = string.getBytes(StandardCharsets.UTF_8);

        // Assert – both conversions must match the expected UTF‑8 bytes and each other
        assertArrayEquals("Byte array from char[] does not match expected UTF‑8 bytes", expected, bytesFromArray);
        assertArrayEquals("Byte array from String does not match expected UTF‑8 bytes", expected, bytesFromString);
        assertArrayEquals("Byte arrays from char[] and String differ", bytesFromArray, bytesFromString);
    }
}
