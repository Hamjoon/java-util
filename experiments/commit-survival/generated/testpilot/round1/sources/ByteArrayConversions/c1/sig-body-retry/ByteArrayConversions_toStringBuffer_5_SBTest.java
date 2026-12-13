package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayConversions_toStringBuffer_5_SBTest {

    @Test
    public void testToStringBuffer() {
        // Provide a non‑null Converter instance – the conversion utilities expect it.
        Converter converter = new Converter();

        // Test with a byte array – the conversion should produce the original string.
        byte[] bytes = "sample".getBytes();
        StringBuffer sbFromBytes = ByteArrayConversions.toStringBuffer(bytes, converter);
        assertNotNull("Resulting StringBuffer must not be null", sbFromBytes);
        assertEquals("Byte array should be converted to its string representation",
                     "sample", sbFromBytes.toString());

        // Test with a plain String – the method should simply wrap the string.
        String original = "plain text";
        StringBuffer sbFromString = ByteArrayConversions.toStringBuffer(original, converter);
        assertNotNull("Resulting StringBuffer must not be null", sbFromString);
        assertEquals("String should be wrapped unchanged",
                     original, sbFromString.toString());
    }
}
