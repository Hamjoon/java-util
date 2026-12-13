package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toAtomicLong(Object, Converter)}.
 */
public class CharacterConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong() {
        // Create a mock Converter – it is not expected to be used for the
        // supported source types in this test.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a numeric String.
        AtomicLong fromString = CharacterConversions.toAtomicLong("12345", mockConverter);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("String \"12345\" should convert to AtomicLong with value 12345",
                     12345L, fromString.get());

        // 2. Convert a Number (Long).
        AtomicLong fromLong = CharacterConversions.toAtomicLong(Long.valueOf(9876L), mockConverter);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("Long 9876L should convert to AtomicLong with value 9876",
                     9876L, fromLong.get());

        // 3. Convert a Character representing a digit.
        AtomicLong fromChar = CharacterConversions.toAtomicLong('7', mockConverter);
        assertNotNull("Conversion from Character should not be null", fromChar);
        assertEquals("Character '7' should convert to AtomicLong with value 7",
                     7L, fromChar.get());

        // 4. Convert a null reference – expected to return null.
        AtomicLong fromNull = CharacterConversions.toAtomicLong(null, mockConverter);
        assertNull("Conversion from null should return null", fromNull);
    }
}
