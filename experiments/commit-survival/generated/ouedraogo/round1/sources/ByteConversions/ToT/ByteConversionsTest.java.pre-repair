package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteConversionsTest {

    /**
     * Typical conversion: positive byte value that maps to an ASCII character.
     */
    @Test
    public void testToCharacterWithPositiveByte() {
        Byte from = 65; // ASCII 'A'
        Character result = ByteConversions.toCharacter(from, null);
        assertEquals(Character.valueOf('A'), result);
    }

    /**
     * Edge case: zero byte should become the null character.
     */
    @Test
    public void testToCharacterWithZeroByte() {
        Byte from = 0;
        Character result = ByteConversions.toCharacter(from, null);
        assertEquals(Character.valueOf('\u0000'), result);
    }

    /**
     * Edge case: negative byte values are sign‑extended before the cast to char.
     * -1 as a byte is 0xFF, which becomes '\uFFFF' after casting.
     */
    @Test
    public void testToCharacterWithNegativeByte() {
        Byte from = -1;
        Character result = ByteConversions.toCharacter(from, null);
        assertEquals(Character.valueOf('\uFFFF'), result);
    }

    /**
     * Edge case: the minimum and maximum byte values.
     */
    @Test
    public void testToCharacterWithByteMinAndMax() {
        // Byte.MAX_VALUE = 127 -> '\u007F'
        Byte max = Byte.MAX_VALUE;
        Character maxResult = ByteConversions.toCharacter(max, null);
        assertEquals(Character.valueOf('\u007F'), maxResult);

        // Byte.MIN_VALUE = -128 -> 0xFF80 -> '\uFF80'
        Byte min = Byte.MIN_VALUE;
        Character minResult = ByteConversions.toCharacter(min, null);
        assertEquals(Character.valueOf('\uFF80'), minResult);
    }

    /**
     * Error scenario: the supplied object is not a Byte.
     * The method should throw a ClassCastException.
     */
    @Test(expected = ClassCastException.class)
    public void testToCharacterWithNonByteThrowsClassCastException() {
        Integer notAByte = 42;
        ByteConversions.toCharacter(notAByte, null);
    }

    /**
     * Error scenario: the supplied object is null.
     * The cast succeeds (produces null) but the subsequent call to byteValue()
     * triggers a NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void testToCharacterWithNullFromThrowsNullPointerException() {
        ByteConversions.toCharacter(null, null);
    }

    /**
     * Verify that the Converter argument is ignored.
     * The method does not use the Converter, so passing a real instance
     * must produce the same result as passing null.
     */
    @Test
    public void testToCharacterIgnoresConverterArgument() {
        // Build a real Converter instance (options can be default/null as they are unused)
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        Byte from = 100; // some arbitrary byte
        Character withNull = ByteConversions.toCharacter(from, null);
        Character withConverter = ByteConversions.toCharacter(from, converter);
        assertEquals(withNull, withConverter);
    }
}
