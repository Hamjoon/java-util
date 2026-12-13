package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class ByteConversionsTest {

    // Helper method to obtain a simple Converter instance.
    private static Converter getConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testPositiveByteToCharacter() {
        Byte b = Byte.valueOf((byte) 65); // ASCII 'A'
        Character result = ByteConversions.toCharacter(b, getConverter());
        assertEquals('A', (char) result);
    }

    @Test
    public void testZeroByteToCharacter() {
        Byte b = Byte.valueOf((byte) 0);
        Character result = ByteConversions.toCharacter(b, getConverter());
        assertEquals('\u0000', (char) result);
    }

    @Test
    public void testMaximumByteToCharacter() {
        Byte b = Byte.valueOf(Byte.MAX_VALUE); // 127
        Character result = ByteConversions.toCharacter(b, getConverter());
        assertEquals((char) 127, (char) result);
    }

    @Test
    public void testNegativeByteToCharacter() {
        Byte b = Byte.valueOf((byte) -1);
        Character result = ByteConversions.toCharacter(b, getConverter());
        // (char) -1 == 0xFFFF == '\uffff'
        assertEquals('\uffff', (char) result);
    }

    @Test
    public void testMinimumByteToCharacter() {
        Byte b = Byte.valueOf(Byte.MIN_VALUE); // -128
        Character result = ByteConversions.toCharacter(b, getConverter());
        // (char) -128 == 0xFF80 == '\uFF80'
        assertEquals('\uFF80', (char) result);
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidSourceTypeThrowsClassCastException() {
        Integer notAByte = Integer.valueOf(10);
        ByteConversions.toCharacter(notAByte, getConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testNullSourceThrowsNullPointerException() {
        ByteConversions.toCharacter(null, getConverter());
    }

    @Test
    public void testNullConverterIsIgnored() {
        // The method does not use the Converter instance, so passing null is allowed.
        Byte b = Byte.valueOf((byte) 100);
        Character result = ByteConversions.toCharacter(b, null);
        assertEquals((char) 100, (char) result);
    }
}
