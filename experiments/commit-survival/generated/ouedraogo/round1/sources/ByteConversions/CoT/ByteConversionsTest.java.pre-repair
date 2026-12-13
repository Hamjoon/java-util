package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ByteConversionsTest {

    // ------------------------------------------------------------------------
    // 1. List of public (accessible) methods in ByteConversions
    // ------------------------------------------------------------------------
    // ByteConversions is package‑private, but the test resides in the same
    // package, therefore we can call its static method:
    //   static Character toCharacter(Object from, Converter converter)
    // ------------------------------------------------------------------------

    /**
     * Helper to create a minimal Converter instance – the Converter is not
     * used by ByteConversions.toCharacter, but the method signature requires it.
     */
    private Converter createDummyConverter() {
        return new Converter(new ConverterOptions());
    }

    // ------------------------------------------------------------------------
    // 2. Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testToCharacter_WithPositiveByte() {
        Byte input = 65; // ASCII 'A'
        Character result = ByteConversions.toCharacter(input, createDummyConverter());
        assertEquals(Character.valueOf('A'), result);
    }

    @Test
    public void testToCharacter_WithZeroByte() {
        Byte input = 0;
        Character result = ByteConversions.toCharacter(input, createDummyConverter());
        assertEquals(Character.valueOf('\u0000'), result);
    }

    @Test
    public void testToCharacter_WithMaximumByte() {
        Byte input = 127; // 0x7F
        Character result = ByteConversions.toCharacter(input, createDummyConverter());
        // 127 maps to the Unicode character with code point 127
        assertEquals(Character.valueOf((char)127), result);
    }

    @Test
    public void testToCharacter_WithNegativeByte() {
        Byte input = -1; // 0xFF
        Character result = ByteConversions.toCharacter(input, createDummyConverter());
        // -1 as a signed byte becomes 0xFFFF when cast to char (65535)
        assertEquals(Character.valueOf('\uFFFF'), result);
    }

    @Test
    public void testToCharacter_WithMinimumByte() {
        Byte input = -128; // 0x80
        Character result = ByteConversions.toCharacter(input, createDummyConverter());
        // -128 becomes 0xFF80 when widened to int then cast to char
        assertEquals(Character.valueOf('\uFF80'), result);
    }

    // ------------------------------------------------------------------------
    // 3. Edge‑case & exception handling tests
    // ------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToCharacter_NullFromArgument() {
        // Casting null to Byte yields null; calling byteValue() triggers NPE
        ByteConversions.toCharacter(null, createDummyConverter());
    }

    @Test
    public void testToCharacter_NullConverterArgument() {
        // The method does not use the converter, so passing null should work
        Byte input = 10;
        Character result = ByteConversions.toCharacter(input, null);
        assertEquals(Character.valueOf((char)10), result);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacter_WrongObjectType() {
        // Passing an Integer instead of a Byte should cause a ClassCastException
        Integer wrongType = 42;
        ByteConversions.toCharacter(wrongType, createDummyConverter());
    }

    // ------------------------------------------------------------------------
    // 4. Additional sanity checks using Hamcrest matchers
    // ------------------------------------------------------------------------

    @Test
    public void testToCharacter_HamcrestMatchers() {
        Byte input = 90; // 'Z'
        Character result = ByteConversions.toCharacter(input, createDummyConverter());
        assertThat(result, is('Z'));
        assertThat((int) result.charValue(), is(greaterThanOrEqualTo(0)));
        assertThat((int) result.charValue(), is(lessThan(65536)));
    }
}
