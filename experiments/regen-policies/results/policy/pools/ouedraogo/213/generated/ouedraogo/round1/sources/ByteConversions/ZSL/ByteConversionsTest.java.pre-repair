package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class ByteConversionsTest {

    /** A reusable Converter instance – the method under test does not use it,
     *  but the signature requires a non‑null value in most cases. */
    private final Converter defaultConverter = new Converter(new ConverterOptions());

    @Test
    public void testPositiveByteConversion() {
        Byte b = 65; // ASCII 'A'
        Character result = ByteConversions.toCharacter(b, defaultConverter);
        assertEquals(Character.valueOf('A'), result);
    }

    @Test
    public void testZeroByteConversion() {
        Byte b = 0;
        Character result = ByteConversions.toCharacter(b, defaultConverter);
        assertEquals(Character.valueOf('\0'), result);
    }

    @Test
    public void testNegativeByteConversion() {
        Byte b = -1;
        Character result = ByteConversions.toCharacter(b, defaultConverter);
        // -1 (0xFF) becomes 0xFFFF when widened to char
        assertEquals(Character.valueOf('\uFFFF'), result);
        assertEquals(65535, (int) result.charValue());
    }

    @Test
    public void testMinByteConversion() {
        Byte b = Byte.MIN_VALUE; // -128 -> 0x80 -> 0xFF80 as char
        Character result = ByteConversions.toCharacter(b, defaultConverter);
        assertEquals(65408, (int) result.charValue());
    }

    @Test(expected = NullPointerException.class)
    public void testNullFromThrowsNPE() {
        ByteConversions.toCharacter(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidTypeThrowsClassCastException() {
        Integer notAByte = 123;
        ByteConversions.toCharacter(notAByte, defaultConverter);
    }

    @Test
    public void testNullConverterIsIgnored() {
        Byte b = 5;
        // The method does not touch the Converter, so a null argument is acceptable.
        Character result = ByteConversions.toCharacter(b, null);
        assertEquals(Character.valueOf('\u0005'), result);
    }

    @Test
    public void testDifferentConverterInstanceIsIgnored() {
        Byte b = 10;
        Converter anotherConverter = new Converter(new ConverterOptions());
        Character result = ByteConversions.toCharacter(b, anotherConverter);
        assertEquals(Character.valueOf('\n'), result);
    }
}
