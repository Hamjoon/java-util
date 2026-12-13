package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link ByteArrayConversions#toStringBuilder(Object, Converter)}.
 */
public class ByteArrayConversions_toStringBuilder_6_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a simple UTF‑8 byte array and a mock Converter
        byte[] bytes = "hello world".getBytes(StandardCharsets.UTF_8);
        String expected = new String(bytes, StandardCharsets.UTF_8);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        StringBuilder result = ByteArrayConversions.toStringBuilder(bytes, mockConverter);

        // Assert – the result must be a non‑null StringBuilder containing the expected text
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("StringBuilder content does not match expected conversion", expected, result.toString());

        // Verify – the Converter should not have been used for a raw byte[] conversion
        Mockito.verifyNoInteractions(mockConverter);
    }
}
