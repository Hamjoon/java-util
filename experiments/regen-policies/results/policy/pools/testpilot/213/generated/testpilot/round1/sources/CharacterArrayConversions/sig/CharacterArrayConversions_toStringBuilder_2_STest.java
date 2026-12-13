package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

public class CharacterArrayConversions_toStringBuilder_2_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange: a simple char array and a mock Converter (which should not be used)
        char[] source = new char[] { 'J', 'u', 'n', 'i', 't' };
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        StringBuilder result = CharacterArrayConversions.toStringBuilder(source, mockConverter);

        // Assert: the result is a non‑null StringBuilder containing the expected characters
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("StringBuilder content should match the char array", "JUnit", result.toString());

        // Verify: the Converter was never interacted with (the conversion should be direct)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
