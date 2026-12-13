package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toStringBuilder(Object, Converter)}.
 */
public class CharArrayConversions_toStringBuilder_5_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange: a simple char array and a mock Converter (not used by the method under test)
        char[] source = new char[] { 'J', 'u', 'n', 'i', 't', '4' };
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the char array to a StringBuilder
        StringBuilder result = CharArrayConversions.toStringBuilder(source, mockConverter);

        // Assert: the result is a non‑null StringBuilder containing the expected characters
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("StringBuilder content should match the char array", "JUnit4", result.toString());

        // Additionally verify that the mock Converter was never interacted with,
        // because CharArrayConversions does not need it for char[] → StringBuilder conversion.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
