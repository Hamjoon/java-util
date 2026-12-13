package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;

public class CharBufferConversions_toByteBuffer_3_STest {

    @Test
    public void testToByteBuffer() {
        // Arrange: create a mock Converter that returns a known byte array for a given input
        Converter mockConverter = Mockito.mock(Converter.class);
        String input = "sample";
        byte[] expectedBytes = new byte[] { 10, 20, 30, 40, 50 };
        Mockito.when(mockConverter.convert(input, byte[].class)).thenReturn(expectedBytes);

        // Act: invoke the method under test
        ByteBuffer result = CharBufferConversions.toByteBuffer(input, mockConverter);

        // Assert: the returned ByteBuffer should contain exactly the bytes supplied by the mock
        assertNotNull("Resulting ByteBuffer should not be null", result);
        assertEquals("ByteBuffer should have the same remaining bytes as the expected array length",
                expectedBytes.length, result.remaining());

        byte[] actualBytes = new byte[expectedBytes.length];
        result.get(actualBytes);
        assertArrayEquals("ByteBuffer contents should match the expected byte array", expectedBytes, actualBytes);

        // Verify that the mock Converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(input, byte[].class);
    }
}
