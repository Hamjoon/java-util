package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteArrayConversions_toCharBuffer_3_STest {

    @Test
    public void testToCharBuffer() {
        // Arrange – a string that contains both ASCII and non‑ASCII characters
        String original = "Hello, 世界";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);

        // Mock a Converter that supplies the UTF‑8 charset used by the conversion routine
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act – invoke the method under test
        CharBuffer buffer = ByteArrayConversions.toCharBuffer(utf8Bytes, mockConverter);

        // Assert – the CharBuffer should contain exactly the original characters
        assertNotNull("Resulting CharBuffer must not be null", buffer);
        assertEquals("CharBuffer content must match the original string", original, buffer.toString());

        // The buffer should be positioned at the start and its remaining characters should equal the string length
        assertEquals("Buffer position should be at the start", 0, buffer.position());
        assertEquals("Remaining characters should equal the original length",
                original.length(), buffer.remaining());
    }
}
