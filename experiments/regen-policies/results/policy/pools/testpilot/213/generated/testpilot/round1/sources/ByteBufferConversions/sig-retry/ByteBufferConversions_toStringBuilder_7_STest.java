package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.ByteBuffer;

/**
 * Tests for {@link ByteBufferConversions#toStringBuilder(Object, Converter)}.
 */
public class ByteBufferConversions_toStringBuilder_7_STest {

    @Test
    public void testToStringBuilder() {
        // Prepare a ByteBuffer containing the ASCII bytes for "ABC"
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{65, 66, 67}); // 'A','B','C'

        // Use the standard Converter with default options.
        Converter converter = new Converter(new ConverterOptions());

        // Invoke the method under test
        StringBuilder result = ByteBufferConversions.toStringBuilder(buffer, converter);

        // Verify that the resulting StringBuilder contains the expected string
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("ABC", result.toString());

        // Also verify that the method works when a raw byte[] is supplied instead of a ByteBuffer
        byte[] bytes = new byte[]{68, 69, 70}; // 'D','E','F'
        StringBuilder resultFromArray = ByteBufferConversions.toStringBuilder(bytes, converter);
        assertNotNull("Resulting StringBuilder for byte[] should not be null", resultFromArray);
        assertEquals("DEF", resultFromArray.toString());
    }
}
