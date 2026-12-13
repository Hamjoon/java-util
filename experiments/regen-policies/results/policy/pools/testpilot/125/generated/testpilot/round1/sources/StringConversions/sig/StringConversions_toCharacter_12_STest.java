package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCharacter(Object, Converter)}.
 */
public class StringConversions_toCharacter_12_STest {

    @Test
    public void testToCharacter() {
        // Create a mock Converter – the implementation of toCharacter should not invoke it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Direct Character instance
        assertEquals('x', StringConversions.toCharacter(Character.valueOf('x'), mockConverter));

        // 2. Single‑character String
        assertEquals('A', StringConversions.toCharacter("A", mockConverter));

        // 3. Empty String → should return the null‑character
        assertEquals('\0', StringConversions.toCharacter("", mockConverter));

        // 4. Null input → should return the null‑character
        assertEquals('\0', StringConversions.toCharacter(null, mockConverter));

        // 5. Numeric input (int) – converted via its int value
        assertEquals('A', StringConversions.toCharacter(Integer.valueOf(65), mockConverter));

        // 6. Numeric input (long) – same conversion rule applies
        assertEquals('A', StringConversions.toCharacter(Long.valueOf(65L), mockConverter));

        // 7. String longer than one character – first character is used
        assertEquals('H', StringConversions.toCharacter("Hello", mockConverter));

        // 8. Primitive char (auto‑boxed to Character)
        assertEquals('Z', StringConversions.toCharacter('Z', mockConverter));

        // Verify that the mock Converter was never used.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
