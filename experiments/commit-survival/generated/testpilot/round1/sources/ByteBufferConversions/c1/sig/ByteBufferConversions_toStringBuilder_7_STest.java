package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversions_toStringBuilder_7_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange: a ByteBuffer containing the UTF‑8 bytes for "Hello World"
        byte[] data = "Hello World".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(data);

        // A mock Converter – the conversion of a ByteBuffer to a StringBuilder
        // should not need to delegate to the Converter, so we verify it is never used.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        StringBuilder result = ByteBufferConversions.toStringBuilder(buffer, mockConverter);

        // Assert: the result must be a non‑null StringBuilder with the expected content
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("StringBuilder content should match the original bytes",
                "Hello World", result.toString());

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
