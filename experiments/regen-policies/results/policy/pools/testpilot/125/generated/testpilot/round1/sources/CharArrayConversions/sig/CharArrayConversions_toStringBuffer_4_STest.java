package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toStringBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toStringBuffer_4_STest {

    @Test
    public void testToStringBuffer() {
        // Arrange: a mock Converter that should NOT be used for a char[] input
        Converter mockConverter = Mockito.mock(Converter.class);

        // A simple char array to be converted
        char[] source = new char[] { 'J', 'U', 'N', 'I', 'T' };

        // Act: invoke the method under test
        StringBuffer result = CharArrayConversions.toStringBuffer(source, mockConverter);

        // Assert: the result must be a non‑null StringBuffer with the expected content
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("StringBuffer content does not match the source char array",
                     "JUNIT", result.toString());

        // Verify that the mock Converter was never consulted – the conversion should be
        // performed directly by CharArrayConversions for a char[] argument.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
