package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toInt(Object, Converter)}.
 */
public class CharacterConversions_toInt_5_SBTest {

    @Test
    public void testToInt() {
        // Arrange: a mock Converter that should not be used for a Character input
        Converter mockConverter = Mockito.mock(Converter.class);
        Character input = 'Z'; // Unicode value 90

        // Act: invoke the method under test
        int result = CharacterConversions.toInt(input, mockConverter);

        // Assert: the result should be the numeric value of the character
        assertEquals((int) input.charValue(), result);

        // Verify that the converter was never consulted for a direct Character conversion
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
