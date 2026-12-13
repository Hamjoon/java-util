package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;

public class ByteArrayConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = mock(Converter.class);
        byte[] data = "Test".getBytes(StandardCharsets.UTF_8);

        // Act
        // Pass `null` for the Converter so that ByteArrayConversions uses the default charset
        String result = ByteArrayConversions.toString(data, null);
        String nullResult = ByteArrayConversions.toString(null, null);

        // Assert
        assertEquals("Test", result);
        assertNull(nullResult);

        // Verify that the mock Converter was never used
        verifyNoInteractions(mockConverter);
    }
}
