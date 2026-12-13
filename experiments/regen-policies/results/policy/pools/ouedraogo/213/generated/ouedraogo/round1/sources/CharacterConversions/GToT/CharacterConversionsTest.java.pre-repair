/****************************************************************************************
 *  CharacterConversionsTest.java
 *
 *  Comprehensive JUnit‑4 test suite for {@link com.cedarsoftware.util.convert.CharacterConversions}.
 *
 *  The tests cover:
 *   • Basic functionality of each public (package‑private) static conversion method.
 *   • Typical use cases (normal characters, numeric limits, etc.).
 *   • Edge‑case handling such as null arguments, unsupported source types and overflow.
 *   • Verification of the returned object types for atomic and big number conversions.
 *
 *  The test class is placed in the same package as the class under test so that the
 *  package‑private static methods are directly accessible.
 *
 *  Author:  OpenAI ChatGPT
 *  Date:    2026‑12‑12
 ****************************************************************************************/

package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class CharacterConversionsTest {

    /* -------------------------------------------------------------------------
     *  Helper – a dummy Converter instance.
     *  The conversion methods do not actually use the Converter argument, but the
     *  signature requires a non‑null value for the overloads that delegate to it.
     * ------------------------------------------------------------------------- */
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /* -------------------------------------------------------------------------
     *  1. toString
     * ------------------------------------------------------------------------- */
    @Test
    public void testToString_WithNonNullObject() {
        Character ch = 'A';
        String result = CharacterConversions.toString(ch, DUMMY_CONVERTER);
        assertEquals("A", result);
    }

    @Test
    public void testToString_WithNull() {
        // The implementation concatenates "" + from → "null"
        String result = CharacterConversions.toString(null, DUMMY_CONVERTER);
        assertEquals("null", result);
    }

    /* -------------------------------------------------------------------------
     *  2. toBoolean
     * ------------------------------------------------------------------------- */
    @Test
    public void testToBoolean_TrueValues() {
        // true for: 1, 't', 'T', '1', 'y', 'Y'
        assertTrue(CharacterConversions.toBoolean((char) 1, DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('t', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('T', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('1', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('y', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('Y', DUMMY_CONVERTER));
    }

    @Test
    public void testToBoolean_FalseValues() {
        // any other character should be false
        assertFalse(CharacterConversions.toBoolean('0', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('f', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('F', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('n', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('N', DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToBoolean_NullArgument() {
        // (char) null causes NPE during unboxing
        CharacterConversions.toBoolean(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToBoolean_WrongType() {
        // Passing an Integer triggers a ClassCastException because it cannot be cast to char
        CharacterConversions.toBoolean(Integer.valueOf(5), DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------------------
     *  3. toByte
     * ------------------------------------------------------------------------- */
    @Test
    public void testToByte_NormalRange() {
        assertEquals((byte) 'A', CharacterConversions.toByte('A', DUMMY_CONVERTER));
    }

    @Test
    public void testToByte_Overflow() {
        // char value 0x1234 = 4660 decimal → low 8 bits = 0x34 = 52
        char bigChar = (char) 0x1234;
        assertEquals((byte) 0x34, CharacterConversions.toByte(bigChar, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToByte_NullArgument() {
        CharacterConversions.toByte(null, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------------------
     *  4. toShort
     * ------------------------------------------------------------------------- */
    @Test
    public void testToShort_NormalRange() {
        assertEquals((short) 'z', CharacterConversions.toShort('z', DUMMY_CONVERTER));
    }

    @Test
    public void testToShort_MaxChar() {
        char maxChar = Character.MAX_VALUE; // 0xFFFF = 65535
        assertEquals((short) maxChar, CharacterConversions.toShort(maxChar, DUMMY_CONVERTER));
        // The short value will be -1 because 0xFFFF interpreted as signed short
        assertEquals((short) -1, CharacterConversions.toShort(maxChar, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToShort_NullArgument() {
        CharacterConversions.toShort(null, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------------------
     *  5. toInt
     * ------------------------------------------------------------------------- */
    @Test
    public void testToInt_NormalRange() {
        assertEquals((int) '0', CharacterConversions.toInt('0', DUMMY_CONVERTER));
    }

    @Test
    public void testToInt_MaxChar() {
        assertEquals((int) Character.MAX_VALUE, CharacterConversions.toInt(Character.MAX_VALUE, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToInt_NullArgument() {
        CharacterConversions.toInt(null, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------------------
     *  6. toLong
     * ------------------------------------------------------------------------- */
    @Test
    public void testToLong_NormalRange() {
        assertEquals((long) 'x', CharacterConversions.toLong('x', DUMMY_CONVERTER));
    }

    @Test
    public void testToLong_MaxChar() {
        assertEquals((long) Character.MAX_VALUE, CharacterConversions.toLong(Character.MAX_VALUE, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullArgument() {
        CharacterConversions.toLong(null, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------------------
     *  7. toFloat
     * ------------------------------------------------------------------------- */
    @Test
    public void testToFloat_NormalRange() {
        assertEquals((float) 'c', CharacterConversions.toFloat('c', DUMMY_CONVERTER), 0.0f);
    }

    @Test
    public void testToFloat_MaxChar() {
        assertEquals((float) Character.MAX_VALUE, CharacterConversions.toFloat(Character.MAX_VALUE, DUMMY_CONVERTER), 0.0f);
    }

    @Test(expected = NullPointerException.class)
    public void testToFloat_NullArgument() {
        CharacterConversions.toFloat(null, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------------------
     *  8. toDouble
     * ------------------------------------------------------------------------- */
    @Test
    public void testToDouble_NormalRange() {
        assertEquals((double) 'd', CharacterConversions.toDouble('d', DUMMY_CONVERTER), 0.0);
    }

    @Test
    public void testToDouble_MaxChar() {
        assertEquals((double) Character.MAX_VALUE, CharacterConversions.toDouble(Character.MAX_VALUE, DUMMY_CONVERTER), 0.0);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullArgument() {
        CharacterConversions.toDouble(null, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------------------
     *  9. toAtomicInteger
     * ------------------------------------------------------------------------- */
    @Test
    public void testToAtomicInteger_NormalChar() {
        AtomicInteger ai = CharacterConversions.toAtomicInteger('A', DUMMY_CONVERTER);
        assertEquals((int) 'A', ai.get());
    }

    @Test
    public void testToAtomicInteger_MaxChar() {
        AtomicInteger ai = CharacterConversions.toAtomicInteger(Character.MAX_VALUE, DUMMY_CONVERTER);
        assertEquals((int) Character.MAX_VALUE, ai.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicInteger_NullArgument() {
        CharacterConversions.toAtomicInteger(null, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------------------
     * 10. toAtomicLong
     * ------------------------------------------------------------------------- */
    @Test
    public void testToAtomicLong_NormalChar() {
        AtomicLong al = CharacterConversions.toAtomicLong('b', DUMMY_CONVERTER);
        assertEquals((long) 'b', al.get());
    }

    @Test
    public void testToAtomicLong_MaxChar() {
        AtomicLong al = CharacterConversions.toAtomicLong(Character.MAX_VALUE, DUMMY_CONVERTER);
        assertEquals((long) Character.MAX_VALUE, al.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullArgument() {
        CharacterConversions.toAtomicLong(null, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------------------
     * 11. toAtomicBoolean
     * ------------------------------------------------------------------------- */
    @Test
    public void testToAtomicBoolean_TrueValues() {
        AtomicBoolean ab = CharacterConversions.toAtomicBoolean('y', DUMMY_CONVERTER);
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBoolean_FalseValues() {
        AtomicBoolean ab = CharacterConversions.toAtomicBoolean('n', DUMMY_CONVERTER);
        assertFalse(ab.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBoolean_NullArgument() {
        CharacterConversions.toAtomicBoolean(null, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------------------
     * 12. toBigInteger
     * ------------------------------------------------------------------------- */
    @Test
    public void testToBigInteger_NormalChar() {
        BigInteger bi = CharacterConversions.toBigInteger('5', DUMMY_CONVERTER);
        assertEquals(BigInteger.valueOf((int) '5'), bi);
    }

    @Test
    public void testToBigInteger_MaxChar() {
        BigInteger bi = CharacterConversions.toBigInteger(Character.MAX_VALUE, DUMMY_CONVERTER);
        assertEquals(BigInteger.valueOf((int) Character.MAX_VALUE), bi);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullArgument() {
        CharacterConversions.toBigInteger(null, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------------------
     * 13. toBigDecimal
     * ------------------------------------------------------------------------- */
    @Test
    public void testToBigDecimal_NormalChar() {
        BigDecimal bd = CharacterConversions.toBigDecimal('3', DUMMY_CONVERTER);
        assertEquals(BigDecimal.valueOf((int) '3'), bd);
    }

    @Test
    public void testToBigDecimal_MaxChar() {
        BigDecimal bd = CharacterConversions.toBigDecimal(Character.MAX_VALUE, DUMMY_CONVERTER);
        assertEquals(BigDecimal.valueOf((int) Character.MAX_VALUE), bd);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullArgument() {
        CharacterConversions.toBigDecimal(null, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------------------------------
     *  Summary of public (package‑private) methods extracted from CharacterConversions:
     *
     *  static String  toString(Object, Converter)
     *  static boolean toBoolean(Object, Converter)
     *  static byte    toByte(Object, Converter)
     *  static short   toShort(Object, Converter)
     *  static int     toInt(Object, Converter)
     *  static long    toLong(Object, Converter)
     *  static float   toFloat(Object, Converter)
     *  static double  toDouble(Object, Converter)
     *  static AtomicInteger toAtomicInteger(Object, Converter)
     *  static AtomicLong    toAtomicLong(Object, Converter)
     *  static AtomicBoolean toAtomicBoolean(Object, Converter)
     *  static BigInteger   toBigInteger(Object, Converter)
     *  static BigDecimal   toBigDecimal(Object, Converter)
     *
     *  The tests above cover typical values, maximum char value, overflow
     *  behavior for primitive narrowing, and exception paths for null or
     *  incompatible source objects.
     * ------------------------------------------------------------------------- */
}
