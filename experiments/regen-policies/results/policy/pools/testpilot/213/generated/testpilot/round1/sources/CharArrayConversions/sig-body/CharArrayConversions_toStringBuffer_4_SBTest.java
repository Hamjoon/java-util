package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toStringBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toStringBuffer_4_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange: a mock Converter that should not be invoked for a plain String input
        Converter mockConverter = Mockito.mock(Converter.class);

        String input = "hello world";

        // Act: convert the String to a StringBuffer
        StringBuffer result = CharArrayConversions.toStringBuffer(input, mockConverter);

        // Assert: the result is a non‑null StringBuffer with the same content as the input
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("StringBuffer content should match the original string", input, result.toString());

        // The returned StringBuffer must be a distinct object (not the original String)
        assertNotSame("Result should be a new StringBuffer instance", input, result);

        // Verify that the mock Converter was never used for this conversion path
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
