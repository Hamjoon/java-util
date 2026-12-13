package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import org.mockito.Mockito;

public class ByteArrayConversions_toByteBuffer_2_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange: a valid byte array and a mock Converter (not used by the method)
        byte[] source = new byte[] { 10, 20, 30, 40 };
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the byte array to a ByteBuffer
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(source, mockConverter);

        // Assert: the buffer wraps the original array without copying
        assertNotNull("Returned ByteBuffer should not be null", buffer);
        assertTrue("ByteBuffer should expose its backing array", buffer.hasArray());
        assertSame("ByteBuffer should wrap the original byte array", source, buffer.array());
        assertEquals("ByteBuffer position should start at 0", 0, buffer.position());
        assertEquals("ByteBuffer limit should equal the length of the source array",
                     source.length, buffer.limit());

        // Additional scenario: passing a non‑byte[] should result in a ClassCastException
        Object notAByteArray = "I am not a byte array";
        try {
            ByteArrayConversions.toByteBuffer(notAByteArray, mockConverter);
            fail("Expected ClassCastException when passing a non‑byte[] argument");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
