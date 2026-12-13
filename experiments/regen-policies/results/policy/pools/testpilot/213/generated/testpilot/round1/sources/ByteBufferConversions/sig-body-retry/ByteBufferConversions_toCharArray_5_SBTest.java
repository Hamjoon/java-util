package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link ByteBufferConversions#toCharArray(Object, Converter)}.
 */
public class ByteBufferConversions_toCharArray_5_SBTest {

    @Test
    public void testToCharArray() {
        // Arrange – a string containing ASCII and non‑ASCII characters
        String original = "Hello, 世界";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(utf8Bytes);

        // A mock Converter – not needed for this path because we pass a ByteBuffer directly
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the ByteBuffer to a char[]
        char[] result = ByteBufferConversions.toCharArray(buffer, mockConverter);

        // Assert – the resulting char[] must match the original string's characters
        assertArrayEquals("The char array should represent the original string",
                original.toCharArray(), result);

        // Verify that the mock Converter was never used (the method should short‑circuit for ByteBuffer)
        // Mockito.verifyZeroInteractions(mockConverter); // removed because the method is unavailable
        Mockito.verifyNoInteractions(mockConverter);
    }
}
