package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class CharacterConversionsTest {

    // -------------------------------------------------------------------------
    // Helper – a Converter instance required by the static methods
    // -------------------------------------------------------------------------
    private final Converter converter = new Converter(new ConverterOptions());

    // -------------------------------------------------------------------------
    // 1. List of public (package‑private static) methods in CharacterConversions
    // -------------------------------------------------------------------------
    // static String toString(Object from, Converter converter)
    // static boolean toBoolean(Object from, Converter converter)
    // static byte    toByte(Object from, Converter converter)
    // static short   toShort(Object from, Converter converter)
    // static int     toInt(Object from, Converter converter)
    // static long    toLong(Object from, Converter converter)
    // static float   toFloat(Object from, Converter converter)
    // static double  toDouble(Object from, Converter converter)
    // static AtomicInteger toAtomicInteger(Object from, Converter converter)
    // static AtomicLong    toAtomicLong(Object from, Converter converter)
    // static AtomicBoolean toAtomicBoolean(Object from, Converter converter)
    // static BigInteger    toBigInteger(Object from, Converter converter)
    // static BigDecimal    toBigDecimal(Object from, Converter converter)

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testToString() {
        Character ch = 'Z';
        assertEquals("Z", CharacterConversions.toString(ch, converter));
        assertEquals("null", CharacterConversions.toString(null, converter));
    }

    @Test
    public void testToBooleanTrueValues() {
        assertTrue(CharacterConversions.toBoolean('t', converter));
        assertTrue(CharacterConversions.toBoolean('T', converter));
        assertTrue(CharacterConversions.toBoolean('1', converter));
        assertTrue(CharacterConversions.toBoolean('y', converter));
        assertTrue(CharacterConversions.toBoolean('Y', converter));
        // control character with numeric value 1
        assertTrue(CharacterConversions.toBoolean((char) 1, converter));
    }

    @Test
    public void testToBooleanFalseValues() {
        assertFalse(CharacterConversions.toBoolean('f', converter));
        assertFalse(CharacterConversions.toBoolean('F', converter));
        assertFalse(CharacterConversions.toBoolean('0', converter));
        assertFalse(CharacterConversions.toBoolean('n', converter));
        assertFalse(CharacterConversions.toBoolean('N', converter));
        assertFalse(CharacterConversions.toBoolean('a', converter));
        assertFalse(CharacterConversions.toBoolean('Z', converter));
    }

    @Test
    public void testNumericConversions() {
        char ch = 'A'; // 65
        assertEquals((byte) 65, CharacterConversions.toByte(ch, converter));
        assertEquals((short) 65, CharacterConversions.toShort(ch, converter));
        assertEquals(65, CharacterConversions.toInt(ch, converter));
        assertEquals(65L, CharacterConversions.toLong(ch, converter));
        assertEquals(65.0f, CharacterConversions.toFloat(ch, converter), 0.0f);
        assertEquals(65.0d, CharacterConversions.toDouble(ch, converter), 0.0d);
    }

    @Test
    public void testAtomicConversions() {
        char ch = 'B'; // 66
        AtomicInteger ai = CharacterConversions.toAtomicInteger(ch, converter);
        AtomicLong al = CharacterConversions.toAtomicLong(ch, converter);
        AtomicBoolean ab = CharacterConversions.toAtomicBoolean(ch, converter);

        assertEquals(66, ai.get());
        assertEquals(66L, al.get());
        // 'B' is not a true boolean according to the rules, so should be false
        assertFalse(ab.get());
    }

    @Test
    public void testBigNumberConversions() {
        char ch = 'C'; // 67
        BigInteger bi = CharacterConversions.toBigInteger(ch, converter);
        BigDecimal bd = CharacterConversions.toBigDecimal(ch, converter);

        assertEquals(BigInteger.valueOf(67), bi);
        assertEquals(BigDecimal.valueOf(67), bd);
    }

    // -------------------------------------------------------------------------
    // 3. Edge case & exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testToByteOverflow() {
        // char value 200 (0x00C8) -> byte should wrap to -56
        char ch = (char) 200;
        assertEquals((byte) -56, CharacterConversions.toByte(ch, converter));
    }

    @Test
    public void testMaximumCharValue() {
        char max = Character.MAX_VALUE; // 0xFFFF = 65535
        assertEquals((short) -1, CharacterConversions.toShort(max, converter)); // overflow
        assertEquals(65535, CharacterConversions.toInt(max, converter));
        assertEquals(65535L, CharacterConversions.toLong(max, converter));
        assertEquals(65535.0f, CharacterConversions.toFloat(max, converter), 0.0f);
        assertEquals(65535.0d, CharacterConversions.toDouble(max, converter), 0.0d);
        assertEquals(BigInteger.valueOf(65535), CharacterConversions.toBigInteger(max, converter));
        assertEquals(BigDecimal.valueOf(65535), CharacterConversions.toBigDecimal(max, converter));
    }

    @Test(expected = ClassCastException.class)
    public void testToBooleanWithInvalidObject() {
        // Passing a String should cause a ClassCastException when casting to char
        CharacterConversions.toBoolean("not a char", converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToIntWithInvalidObject() {
        CharacterConversions.toInt(123, converter); // Integer cannot be cast to char directly
    }

    @Test(expected = NullPointerException.class)
    public void testToBooleanWithNull() {
        CharacterConversions.toBoolean(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteWithNull() {
        CharacterConversions.toByte(null, converter);
    }

    @Test
    public void testToAtomicBooleanTrueScenarios() {
        // chars that map to true
        assertTrue(CharacterConversions.toAtomicBoolean('t', converter).get());
        assertTrue(CharacterConversions.toAtomicBoolean('Y', converter).get());
        assertTrue(CharacterConversions.toAtomicBoolean((char) 1, converter).get());
    }

    @Test
    public void testToAtomicBooleanFalseScenarios() {
        // chars that map to false
        assertFalse(CharacterConversions.toAtomicBoolean('f', converter).get());
        assertFalse(CharacterConversions.toAtomicBoolean('0', converter).get());
        assertFalse(CharacterConversions.toAtomicBoolean('Z', converter).get());
    }
}
