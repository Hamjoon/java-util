package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.ByteBuffer;

public class ByteArrayConversions_toByteBuffer_2_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a simple byte array and a mock Converter (which should be ignored)
        byte[] source = new byte[] { 10, 20, 30, 40 };
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the byte array to a ByteBuffer
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(source, mockConverter);

        // Assert – the buffer wraps the original array correctly
        assertNotNull("Returned ByteBuffer should not be null", buffer);
        assertEquals("ByteBuffer should have the same remaining bytes as the source array length",
                source.length, buffer.remaining());

        // Verify the content of the buffer matches the source array
        byte[] extracted = new byte[source.length];
        buffer.get(extracted);
        assertArrayEquals("ByteBuffer content must match the original byte array", source, extracted);

        // The mock Converter must not have been interacted with (the method ignores it)
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional negative test – passing a non‑byte[] should throw ClassCastException
        try {
            ByteArrayConversions.toByteBuffer("not a byte array", mockConverter);
            fail("Expected ClassCastException when passing a non‑byte[] argument");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
