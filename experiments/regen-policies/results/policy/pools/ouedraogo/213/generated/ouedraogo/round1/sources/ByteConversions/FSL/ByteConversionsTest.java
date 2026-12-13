package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class ByteConversionsTest {

    // Helper to call the package‑private method via reflection is NOT needed
    // because the test class is in the same package (com.cedarsoftware.util.convert).

    @Test
    public void testPositiveByteConversion() {
        Byte b = Byte.valueOf((byte) 65); // ASCII 'A'
        Character result = ByteConversions.toCharacter(b, null);
        assertEquals(Character.valueOf('A'), result);
    }

    @Test
    public void testZeroByteConversion() {
        Byte b = Byte.valueOf((byte) 0);
        Character result = ByteConversions.toCharacter(b, null);
        assertEquals(Character.valueOf('\u0000'), result);
    }

    @Test
    public void testNegativeByteConversion() {
        Byte b = Byte.valueOf((byte) -1);
        Character result = ByteConversions.toCharacter(b, null);
        // (char)-1 == 0xFFFF == 65535
        assertEquals(Character.valueOf('\uFFFF'), result);
    }

    @Test
    public void testMaxByteConversion() {
        Byte b = Byte.valueOf(Byte.MAX_VALUE); // 127
        Character result = ByteConversions.toCharacter(b, null);
        assertEquals(Character.valueOf((char) 127), result);
    }

    @Test
    public void testMinByteConversion() {
        Byte b = Byte.valueOf(Byte.MIN_VALUE); // -128
        Character result = ByteConversions.toCharacter(b, null);
        // (char)-128 == 0xFF80 == 65408
        assertEquals(Character.valueOf('\uFF80'), result);
    }

    @Test(expected = NullPointerException.class)
    public void testNullFromThrowsNullPointerException() {
        // The method casts the null to Byte and then calls byteValue(),
        // which triggers a NullPointerException.
        ByteConversions.toCharacter(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidTypeThrowsClassCastException() {
        // Passing an object that is not a Byte should cause a ClassCastException
        Integer notAByte = Integer.valueOf(42);
        ByteConversions.toCharacter(notAByte, null);
    }

    @Test
    public void testConverterParameterIsIgnored() {
        // Provide a non‑null Converter instance to prove it is not used.
        Converter dummy = new Converter(new ConverterOptions());
        Byte b = Byte.valueOf((byte) 100);
        Character result = ByteConversions.toCharacter(b, dummy);
        assertEquals(Character.valueOf((char) 100), result);
    }
}
