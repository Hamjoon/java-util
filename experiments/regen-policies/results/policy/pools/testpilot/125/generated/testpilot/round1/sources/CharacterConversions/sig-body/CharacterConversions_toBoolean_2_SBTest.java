package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toBoolean_2_SBTest {

    @Test
    public void testToBoolean() {
        // Arrange: a mock Converter – the method under test should ignore it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: characters that should evaluate to true.
        char[] trueChars = { (char) 1, 't', 'T', '1', 'y', 'Y' };
        for (char c : trueChars) {
            assertTrue("Character '" + (c == 1 ? "\\u0001" : c) + "' should be true",
                    CharacterConversions.toBoolean(c, mockConverter));
        }

        // Act & Assert: characters that should evaluate to false.
        char[] falseChars = { '0', 'f', 'F', 'n', 'N', 'a', 'b', 'c', ' ', '\n' };
        for (char c : falseChars) {
            assertFalse("Character '" + c + "' should be false",
                    CharacterConversions.toBoolean(c, mockConverter));
        }

        // Verify that the mock Converter was never used.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
