package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ByteConversionsTest {

    /** Helper to create a Converter instance – the method under test does not use it,
     *  but the API requires a non‑null object for some test cases. */
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToCharacterPositiveByte() {
        Byte b = Byte.valueOf((byte) 65); // ASCII 'A'
        Character result = ByteConversions.toCharacter(b, createConverter());
        assertEquals('A', (char) result);
    }

    @Test
    public void testToCharacterZeroByte() {
        Byte b = Byte.valueOf((byte) 0);
        Character result = ByteConversions.toCharacter(b, createConverter());
        assertEquals('\0', (char) result);
    }

    @Test
    public void testToCharacterMaxByte() {
        Byte b = Byte.valueOf(Byte.MAX_VALUE); // 127
        Character result = ByteConversions.toCharacter(b, createConverter());
        assertEquals((char) 127, (char) result);
    }

    @Test
    public void testToCharacterMinByte() {
        Byte b = Byte.valueOf(Byte.MIN_VALUE); // -128
        Character result = ByteConversions.toCharacter(b, createConverter());
        // Casting -128 to char yields 0xFF80 (65408)
        assertEquals((char) 0xFF80, (char) result);
    }

    @Test
    public void testToCharacterNegativeByte() {
        Byte b = Byte.valueOf((byte) -1);
        Character result = ByteConversions.toCharacter(b, createConverter());
        // -1 as a byte becomes 0xFFFF when cast to char (65535)
        assertEquals((char) 0xFFFF, (char) result);
    }

    @Test
    public void testToCharacterWithNullConverter() {
        Byte b = Byte.valueOf((byte) 42);
        // Converter argument is ignored – passing null should still work
        Character result = ByteConversions.toCharacter(b, null);
        assertEquals((char) 42, (char) result);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacterFromNonByteThrowsClassCastException() {
        Integer notAByte = Integer.valueOf(10);
        ByteConversions.toCharacter(notAByte, createConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacterFromNullThrowsNullPointerException() {
        ByteConversions.toCharacter(null, createConverter());
    }
}
