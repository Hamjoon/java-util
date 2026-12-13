package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toCharacter(Object, Converter)}.
 */
public class NumberConversions_toCharacter_26_SDTest {

    @Test
    public void testToCharacter() {
        // a mock Converter – the current implementation of toCharacter does not use it,
        // but the method signature requires it.
        Converter converter = Mockito.mock(Converter.class);

        // Integer within char range
        char fromInt = NumberConversions.toCharacter(65, converter);
        assertEquals('A', fromInt);

        // Long within char range
        char fromLong = NumberConversions.toCharacter(0L, converter);
        assertEquals('\u0000', fromLong);

        // Double that represents a whole number within range
        char fromDouble = NumberConversions.toCharacter(97.0, converter);
        assertEquals('a', fromDouble);

        // BigDecimal within range
        char fromBigDecimal = NumberConversions.toCharacter(new java.math.BigDecimal("66"), converter);
        assertEquals('B', fromBigDecimal);

        // String representing a single character – should be converted to that character
        char fromString = NumberConversions.toCharacter("Z", converter);
        assertEquals('Z', fromString);

        // Values outside the char range must cause IllegalArgumentException
        try {
            NumberConversions.toCharacter(70000, converter);
            fail("Expected IllegalArgumentException for value > Character.MAX_VALUE");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        try {
            NumberConversions.toCharacter(-5, converter);
            fail("Expected IllegalArgumentException for negative value");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
