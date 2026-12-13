package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteArrayConversions_toStringBuilder_6_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange: a byte array that represents a simple ASCII string
        byte[] data = "Hello World".getBytes(StandardCharsets.UTF_8);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        StringBuilder result = ByteArrayConversions.toStringBuilder(data, mockConverter);

        // Assert: the returned StringBuilder contains the expected text
        assertNotNull("Result should not be null for non‑null input", result);
        assertEquals("Hello World", result.toString());

        // Verify: the Converter should not be consulted for a byte[] input
        verifyNoInteractions(mockConverter);

        // Additional check: a null source should yield null without touching the converter
        assertNull("Result should be null when source is null",
                ByteArrayConversions.toStringBuilder(null, mockConverter));
        verifyNoInteractions(mockConverter);
    }
}
