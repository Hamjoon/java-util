package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;

public class ByteBufferConversions_toStringBuilder_7_STest {

    @Test
    public void testToStringBuilder() {
        // Prepare a ByteBuffer containing the ASCII characters "ABC"
        byte[] data = new byte[] { 65, 66, 67 }; // 'A', 'B', 'C'
        ByteBuffer buffer = ByteBuffer.wrap(data);

        // Use a real Converter instance (non‑null) – the default constructor provides
        // a usable object whose getOptions() method will not throw NPE.
        Converter converter = new Converter();

        // Call the method under test.
        StringBuilder result = ByteBufferConversions.toStringBuilder(buffer, converter);

        // Verify that a non‑null StringBuilder is returned
        assertNotNull("Resulting StringBuilder should not be null", result);

        // Verify that the content of the StringBuilder matches the original byte data interpreted as characters
        assertEquals("ABC", result.toString());

        // Ensure that the original buffer's position has not been altered (method should be non‑destructive)
        assertEquals(0, buffer.position());
        assertEquals(data.length, buffer.remaining());
    }
}
