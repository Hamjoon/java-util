package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toAtomicLong(Object, Converter)}.
 *
 * The {@code toAtomicLong} method in {@code CharacterConversions} is designed to
 * convert a {@link Character} (or {@code null}) to an {@link AtomicLong}.  It
 * does **not** support conversion from {@link String} or other {@link Number}
 * types – those cases result in a {@code ClassCastException}.  This test
 * therefore verifies the supported path (a {@code Character}) and asserts that
 * unsupported source types throw the expected exception.
 */
public class CharacterConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLongFromCharacter() {
        // Create a mock Converter – it is not used for the supported source type.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a Character representing a digit.
        AtomicLong fromChar = CharacterConversions.toAtomicLong('7', mockConverter);
        assertNotNull("Conversion from Character should not be null", fromChar);
        assertEquals("Character '7' should convert to AtomicLong with value 7",
                     7L, fromChar.get());

        // 2. Convert a Character representing a negative sign followed by digits.
        //    The conversion logic treats the character as its numeric value,
        //    so only the digit value is used.
        AtomicLong fromMinus = CharacterConversions.toAtomicLong('-', mockConverter);
        assertNotNull("Conversion from Character '-' should not be null", fromMinus);
        assertEquals("Character '-' should convert to AtomicLong with value -1",
                     -1L, fromMinus.get());

        // 3. Convert a null reference – expected to return null.
        AtomicLong fromNull = CharacterConversions.toAtomicLong(null, mockConverter);
        assertNull("Conversion from null should return null", fromNull);
    }

    @Test
    public void testToAtomicLongUnsupportedSourceTypes() {
        Converter mockConverter = Mockito.mock(Converter.class);

        // 4. Attempt to convert a String – should throw ClassCastException.
        try {
            CharacterConversions.toAtomicLong("12345", mockConverter);
            fail("Expected ClassCastException when converting a String");
        } catch (ClassCastException e) {
            // expected
        }

        // 5. Attempt to convert a Number (Long) – should also throw ClassCastException.
        try {
            CharacterConversions.toAtomicLong(Long.valueOf(9876L), mockConverter);
            fail("Expected ClassCastException when converting a Long");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
