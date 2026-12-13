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

    // a reusable dummy Converter – the implementation is irrelevant for the current class
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /* -------------------------------------------------
     *  toString()
     * ------------------------------------------------- */

    @Test
    public void testToStringWithNonNullObject() {
        Character ch = 'A';
        String result = CharacterConversions.toString(ch, DUMMY_CONVERTER);
        assertEquals("A", result);
    }

    @Test
    public void testToStringWithNull() {
        String result = CharacterConversions.toString(null, DUMMY_CONVERTER);
        assertEquals("null", result);
    }

    /* -------------------------------------------------
     *  toBoolean()
     * ------------------------------------------------- */

    @Test
    public void testToBooleanTrueValues() {
        assertTrue(CharacterConversions.toBoolean((char) 1, DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('t', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('T', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('1', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('y', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('Y', DUMMY_CONVERTER));
    }

    @Test
    public void testToBooleanFalseValues() {
        assertFalse(CharacterConversions.toBoolean('f', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('0', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('n', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('N', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean(' ', DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToBooleanWithNull() {
        CharacterConversions.toBoolean(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToBooleanWithNonCharacter() {
        CharacterConversions.toBoolean(Integer.valueOf(1), DUMMY_CONVERTER);
    }

    /* -------------------------------------------------
     *  toByte()
     * ------------------------------------------------- */

    @Test
    public void testToByteSimple() {
        assertEquals((byte) 'A', CharacterConversions.toByte('A', DUMMY_CONVERTER));
    }

    @Test
    public void testToByteOverflow() {
        char value = (char) 200; // 0xC8 -> -56 when cast to byte
        assertEquals((byte) value, CharacterConversions.toByte(value, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToByteWithNull() {
        CharacterConversions.toByte(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteWithNonCharacter() {
        CharacterConversions.toByte("A", DUMMY_CONVERTER);
    }

    /* -------------------------------------------------
     *  toShort()
     * ------------------------------------------------- */

    @Test
    public void testToShortSimple() {
        assertEquals((short) 'Z', CharacterConversions.toShort('Z', DUMMY_CONVERTER));
    }

    @Test
    public void testToShortLargeValue() {
        char value = (char) 60000;
        assertEquals((short) value, CharacterConversions.toShort(value, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToShortWithNull() {
        CharacterConversions.toShort(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToShortWithNonCharacter() {
        CharacterConversions.toShort(Boolean.TRUE, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------
     *  toInt()
     * ------------------------------------------------- */

    @Test
    public void testToIntSimple() {
        assertEquals((int) '0', CharacterConversions.toInt('0', DUMMY_CONVERTER));
    }

    @Test
    public void testToIntHighChar() {
        char value = (char) 50000;
        assertEquals((int) value, CharacterConversions.toInt(value, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToIntWithNull() {
        CharacterConversions.toInt(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToIntWithNonCharacter() {
        CharacterConversions.toInt(123, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------
     *  toLong()
     * ------------------------------------------------- */

    @Test
    public void testToLongSimple() {
        assertEquals((long) 'b', CharacterConversions.toLong('b', DUMMY_CONVERTER));
    }

    @Test
    public void testToLongHighChar() {
        char value = (char) 65535; // max char value
        assertEquals((long) value, CharacterConversions.toLong(value, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToLongWithNull() {
        CharacterConversions.toLong(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToLongWithNonCharacter() {
        CharacterConversions.toLong(new Object(), DUMMY_CONVERTER);
    }

    /* -------------------------------------------------
     *  toFloat()
     * ------------------------------------------------- */

    @Test
    public void testToFloatSimple() {
        assertEquals((float) 'c', CharacterConversions.toFloat('c', DUMMY_CONVERTER), 0.0f);
    }

    @Test
    public void testToFloatHighChar() {
        char value = (char) 40000;
        assertEquals((float) value, CharacterConversions.toFloat(value, DUMMY_CONVERTER), 0.0f);
    }

    @Test(expected = NullPointerException.class)
    public void testToFloatWithNull() {
        CharacterConversions.toFloat(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToFloatWithNonCharacter() {
        CharacterConversions.toFloat(Boolean.FALSE, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------
     *  toDouble()
     * ------------------------------------------------- */

    @Test
    public void testToDoubleSimple() {
        assertEquals((double) 'd', CharacterConversions.toDouble('d', DUMMY_CONVERTER), 0.0);
    }

    @Test
    public void testToDoubleHighChar() {
        char value = (char) 50000;
        assertEquals((double) value, CharacterConversions.toDouble(value, DUMMY_CONVERTER), 0.0);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleWithNull() {
        CharacterConversions.toDouble(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToDoubleWithNonCharacter() {
        CharacterConversions.toDouble(3.14, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------
     *  toAtomicInteger()
     * ------------------------------------------------- */

    @Test
    public void testToAtomicInteger() {
        char value = 'x';
        AtomicInteger ai = CharacterConversions.toAtomicInteger(value, DUMMY_CONVERTER);
        assertEquals((int) value, ai.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerWithNull() {
        CharacterConversions.toAtomicInteger(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerWithNonCharacter() {
        CharacterConversions.toAtomicInteger(42L, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------
     *  toAtomicLong()
     * ------------------------------------------------- */

    @Test
    public void testToAtomicLong() {
        char value = (char) 12345;
        AtomicLong al = CharacterConversions.toAtomicLong(value, DUMMY_CONVERTER);
        assertEquals((long) value, al.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongWithNull() {
        CharacterConversions.toAtomicLong(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongWithNonCharacter() {
        CharacterConversions.toAtomicLong("not a char", DUMMY_CONVERTER);
    }

    /* -------------------------------------------------
     *  toAtomicBoolean()
     * ------------------------------------------------- */

    @Test
    public void testToAtomicBooleanTrue() {
        AtomicBoolean ab = CharacterConversions.toAtomicBoolean('Y', DUMMY_CONVERTER);
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBooleanFalse() {
        AtomicBoolean ab = CharacterConversions.toAtomicBoolean('n', DUMMY_CONVERTER);
        assertFalse(ab.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBooleanWithNull() {
        CharacterConversions.toAtomicBoolean(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicBooleanWithNonCharacter() {
        CharacterConversions.toAtomicBoolean(0, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------
     *  toBigInteger()
     * ------------------------------------------------- */

    @Test
    public void testToBigInteger() {
        char value = 'z';
        BigInteger bi = CharacterConversions.toBigInteger(value, DUMMY_CONVERTER);
        assertEquals(BigInteger.valueOf((long) value), bi);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerWithNull() {
        CharacterConversions.toBigInteger(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigIntegerWithNonCharacter() {
        CharacterConversions.toBigInteger(new int[]{1,2}, DUMMY_CONVERTER);
    }

    /* -------------------------------------------------
     *  toBigDecimal()
     * ------------------------------------------------- */

    @Test
    public void testToBigDecimal() {
        char value = (char) 250;
        BigDecimal bd = CharacterConversions.toBigDecimal(value, DUMMY_CONVERTER);
        assertEquals(BigDecimal.valueOf((long) value), bd);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalWithNull() {
        CharacterConversions.toBigDecimal(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalWithNonCharacter() {
        CharacterConversions.toBigDecimal(Boolean.TRUE, DUMMY_CONVERTER);
    }
}
