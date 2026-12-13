package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class ByteConversionsTest {

    // Helper method to obtain a dummy Converter instance (the method does not use it)
    private Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    // ------------------------------------------------------------------------
    //  Public method extraction
    // ------------------------------------------------------------------------
    // static Character toCharacter(Object from, Converter converter)

    // ------------------------------------------------------------------------
    //  Basic functionality tests
    // ------------------------------------------------------------------------
    @Test
    public void testToCharacterPositiveValue() {
        Byte input = Byte.valueOf((byte) 65); // ASCII 'A'
        Character result = ByteConversions.toCharacter(input, dummyConverter());
        assertEquals(Character.valueOf('A'), result);
    }

    @Test
    public void testToCharacterZeroValue() {
        Byte input = Byte.valueOf((byte) 0);
        Character result = ByteConversions.toCharacter(input, dummyConverter());
        assertEquals(Character.valueOf('\u0000'), result);
    }

    @Test
    public void testToCharacterNegativeValue() {
        Byte input = Byte.valueOf((byte) -1); // 0xFF -> char 0xFFFF (65535)
        Character result = ByteConversions.toCharacter(input, dummyConverter());
        assertEquals(Character.valueOf('\uFFFF'), result);
    }

    // ------------------------------------------------------------------------
    //  Edge‑case / exception tests
    // ------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToCharacterNullFromThrowsNPE() {
        // The cast succeeds (null -> null) but the subsequent .byteValue() triggers NPE
        ByteConversions.toCharacter(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacterInvalidTypeThrowsClassCastException() {
        // Passing an Integer instead of a Byte should cause a ClassCastException
        Integer notAByte = Integer.valueOf(123);
        ByteConversions.toCharacter(notAByte, dummyConverter());
    }

    @Test
    public void testToCharacterNullConverterDoesNotAffectResult() {
        // The method never uses the Converter argument, so null is acceptable.
        Byte input = Byte.valueOf((byte) 42);
        Character result = ByteConversions.toCharacter(input, null);
        assertEquals(Character.valueOf((char) 42), result);
    }
}
