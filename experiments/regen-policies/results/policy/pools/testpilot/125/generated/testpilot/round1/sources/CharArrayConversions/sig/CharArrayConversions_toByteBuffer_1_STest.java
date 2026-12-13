package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharArrayConversions_toByteBuffer_1_STest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a simple char array and the expected byte representation (UTF‑8)
        char[] source = new char[] { 'J', 'u', 'n', 'i', 't' };
        byte[] expectedBytes = new String(source).getBytes(StandardCharsets.UTF_8);

        // Mock a Converter that the CharArrayConversions class will delegate to.
        // The real implementation calls converter.convert(Object, Class<byte[]>)
        // – we stub that call to return the bytes we prepared above.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(source, byte[].class)).thenReturn(expectedBytes);

        // Act – invoke the method under test
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, mockConverter);

        // Assert – the ByteBuffer should contain exactly the expected bytes
        assertNotNull("Resulting ByteBuffer must not be null", result);
        assertEquals("ByteBuffer should have the same length as the expected byte array",
                     expectedBytes.length, result.remaining());

        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals("ByteBuffer contents must match the expected UTF‑8 bytes", expectedBytes, actual);

        // Verify that the mock was used exactly as we expect
        verify(mockConverter, times(1)).convert(source, byte[].class);
        verifyNoMoreInteractions(mockConverter);
    }
}
