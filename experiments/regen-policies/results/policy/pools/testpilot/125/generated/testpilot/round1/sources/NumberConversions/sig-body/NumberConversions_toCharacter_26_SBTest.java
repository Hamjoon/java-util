package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toCharacter_26_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Valid conversions within the char range
        Object intVal = Integer.valueOf(65);          // 'A'
        Object longVal = Long.valueOf(0L);            // null character
        Object shortVal = Short.valueOf((short) 97);  // 'a'

        // Act & Assert
        assertEquals('A', NumberConversions.toCharacter(intVal, mockConverter));
        assertEquals('\0', NumberConversions.toCharacter(longVal, mockConverter));
        assertEquals('a', NumberConversions.toCharacter(shortVal, mockConverter));

        // Out‑of‑range positive value (greater than Character.MAX_VALUE)
        Object tooBig = Integer.valueOf(Character.MAX_VALUE + 1);
        try {
            NumberConversions.toCharacter(tooBig, mockConverter);
            fail("Expected IllegalArgumentException for value out of char range (too big)");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("out of range"));
        }

        // Out‑of‑range negative value
        Object negative = Integer.valueOf(-1);
        try {
            NumberConversions.toCharacter(negative, mockConverter);
            fail("Expected IllegalArgumentException for negative value");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("out of range"));
        }
    }
}
