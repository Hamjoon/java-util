package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;

public class ByteBufferConversions_toCharArray_5_STest {

    @Test
    public void testToCharArray() {
        // Arrange: create a ByteBuffer containing the UTF‑8 bytes for the string "hello"
        String original = "hello";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        // A mock Converter is supplied – the conversion of a ByteBuffer should not delegate to it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        char[] result = ByteBufferConversions.toCharArray(buffer, mockConverter);

        // Assert: the resulting char array matches the original characters
        char[] expected = original.toCharArray();
        assertArrayEquals("The char array produced from the ByteBuffer does not match the expected characters",
                expected, result);

        // Verify that the mock Converter was never used during this conversion
        Mockito.verifyNoInteractions(mockConverter);
    }
}
