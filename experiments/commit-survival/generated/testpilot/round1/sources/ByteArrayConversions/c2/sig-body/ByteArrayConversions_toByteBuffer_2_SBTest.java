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
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        byte[] data = new byte[] { 10, 20, 30, 40 };

        // Act
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, mockConverter);

        // Assert – correct wrapping
        assertNotNull("ByteBuffer should not be null", buffer);
        assertEquals("ByteBuffer limit should match array length", data.length, buffer.limit());
        assertEquals("ByteBuffer position should start at 0", 0, buffer.position());

        // Verify content
        for (byte expected : data) {
            assertEquals("ByteBuffer should contain the same bytes as the source array", expected, buffer.get());
        }
        assertEquals("ByteBuffer should be exhausted after reading all bytes", 0, buffer.remaining());

        // Assert – ClassCastException for non‑byte[] input
        try {
            ByteArrayConversions.toByteBuffer("not a byte array", mockConverter);
            fail("Expected ClassCastException when passing a non‑byte[] object");
        } catch (ClassCastException ignored) {
            // Expected exception
        }

        // Assert – NullPointerException for null input
        try {
            ByteArrayConversions.toByteBuffer(null, mockConverter);
            fail("Expected NullPointerException when passing null as the source object");
        } catch (NullPointerException ignored) {
            // Expected exception
        }
    }
}
