package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterArrayConversions#toStringBuffer(Object, Converter)}.
 */
public class CharacterArrayConversions_toStringBuffer_3_STest {

    @Test
    public void testToStringBuffer() {
        // Arrange: a simple char array and a mock Converter (which should not be used)
        char[] source = new char[] {'J', 'u', 'n', 'i', 't'};
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        StringBuffer result = CharacterArrayConversions.toStringBuffer(source, mockConverter);

        // Assert: the result must be a non‑null StringBuffer containing the expected characters
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("StringBuffer content does not match expected value", "JUnit", result.toString());

        // Verify: the Converter should not have been interacted with for a plain char[] conversion
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
