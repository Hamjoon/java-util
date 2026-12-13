package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ByteConversionsTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from ByteConversions
     * ----------------------------------------------------------------------
     *
     * static Character toCharacter(Object from, Converter converter)
     *
     * ---------------------------------------------------------------------- */

    /**
     * Basic happy‑path test: a positive Byte value should be converted to the
     * corresponding ASCII character.
     */
    @Test
    public void testToCharacter_HappyPath_PositiveByte() {
        Byte b = 65;                     // ASCII 'A'
        Converter converter = new Converter(new ConverterOptions());

        Character result = ByteConversions.toCharacter(b, converter);

        assertNotNull("Result must not be null", result);
        assertEquals("Byte 65 should become character 'A'", Character.valueOf('A'), result);
    }

    /**
     * Verify that the method works when the {@code Converter} argument is {@code null}.
     * The implementation does not use the converter, so no exception should be thrown.
     */
    @Test
    public void testToCharacter_NullConverter() {
        Byte b = 48;                     // ASCII '0'
        Character result = ByteConversions.toCharacter(b, null);
        assertEquals(Character.valueOf('0'), result);
    }

    /**
     * Edge case: the smallest byte value (-128).  After casting to {@code char}
     * the value becomes 0xFF80 (65408).  This test confirms the unsigned widening
     * semantics of the cast.
     */
    @Test
    public void testToCharacter_EdgeCase_MinByte() {
        Byte b = Byte.MIN_VALUE;         // -128
        Converter converter = new Converter(new ConverterOptions());

        Character result = ByteConversions.toCharacter(b, converter);
        // Expected char value is (char) -128 == 0xFF80 == 65408
        assertEquals((int) (char) -128, (int) result.charValue());
    }

    /**
     * Edge case: the largest byte value (127).  This should map directly to the
     * Unicode code point 127.
     */
    @Test
    public void testToCharacter_EdgeCase_MaxByte() {
        Byte b = Byte.MAX_VALUE;         // 127
        Character result = ByteConversions.toCharacter(b, null);
        assertEquals(127, (int) result.charValue());
    }

    /**
     * Verify that a {@code null} source object triggers a {@code NullPointerException}
     * because the method casts the argument to {@code Byte} before any null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testToCharacter_NullSourceThrowsNPE() {
        ByteConversions.toCharacter(null, new Converter(new ConverterOptions()));
    }

    /**
     * Verify that passing an object that is not a {@code Byte} results in a
     * {@code ClassCastException}.  The method performs an unchecked cast.
     */
    @Test(expected = ClassCastException.class)
    public void testToCharacter_NonByteSourceThrowsClassCastException() {
        String notAByte = "not a byte";
        ByteConversions.toCharacter(notAByte, null);
    }

    /**
     * Additional sanity test: ensure the returned type is {@link Character}
     * (the wrapper) and not a primitive {@code char}.
     */
    @Test
    public void testToCharacter_ReturnsCharacterWrapper() {
        Byte b = 1;
        Character result = ByteConversions.toCharacter(b, null);
        assertTrue("Result should be an instance of Character", result instanceof Character);
    }
}
