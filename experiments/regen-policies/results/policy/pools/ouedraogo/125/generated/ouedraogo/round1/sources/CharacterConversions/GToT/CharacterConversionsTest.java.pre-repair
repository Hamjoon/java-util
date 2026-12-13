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

    // -----------------------------------------------------------------------
    // Helper – a dummy Converter instance required by all conversion methods.
    // -----------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // -----------------------------------------------------------------------
    // 1. toString(Object, Converter)
    // -----------------------------------------------------------------------
    @Test
    public void testToStringTypical() {
        Character c = 'A';
        String result = CharacterConversions.toString(c, DUMMY_CONVERTER);
        assertEquals("A", result);
    }

    @Test
    public void testToStringNull() {
        String result = CharacterConversions.toString(null, DUMMY_CONVERTER);
        assertEquals("null", result);
    }

    // -----------------------------------------------------------------------
    // 2. toBoolean(Object, Converter)
    // -----------------------------------------------------------------------
    @Test
    public void testToBooleanTrueValues() {
        assertTrue(CharacterConversions.toBoolean('t', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('T', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('1', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('y', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('Y', DUMMY_CONVERTER));
        // numeric 1 as a char (i.e., (char)1)
        assertTrue(CharacterConversions.toBoolean((char) 1, DUMMY_CONVERTER));
    }

    @Test
    public void testToBooleanFalseValues() {
        assertFalse(CharacterConversions.toBoolean('f', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('0', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('n', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('N', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('a', DUMMY_CONVERTER));
    }

    @Test(expected = ClassCastException.class)
    public void testToBooleanWithNonCharacter() {
        CharacterConversions.toBoolean(Integer.valueOf(1), DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToBooleanWithNull() {
        CharacterConversions.toBoolean(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // 3. toByte(Object, Converter)
    // -----------------------------------------------------------------------
    @Test
    public void testToByteNormalRange() {
        assertEquals((byte) 'A', CharacterConversions.toByte('A', DUMMY_CONVERTER));
    }

    @Test
    public void testToByteOverflow() {
        // char value 0xFF (255) -> byte -1
        assertEquals((byte) 0xFF, CharacterConversions.toByte((char) 0xFF, DUMMY_CONVERTER));
    }

    @Test(expected = ClassCastException.class)
    public void testToByteWithNonCharacter() {
        CharacterConversions.toByte("X", DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteWithNull() {
        CharacterConversions.toByte(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // 4. toShort(Object, Converter)
    // -----------------------------------------------------------------------
    @Test
    public void testToShortNormal() {
        assertEquals((short) 'A', CharacterConversions.toShort('A', DUMMY_CONVERTER));
    }

    @Test
    public void testToShortMaxChar() {
        assertEquals((short) 0xFFFF, CharacterConversions.toShort((char) 0xFFFF, DUMMY_CONVERTER));
    }

    @Test(expected = ClassCastException.class)
    public void testToShortWithNonCharacter() {
        CharacterConversions.toShort(Boolean.TRUE, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToShortWithNull() {
        CharacterConversions.toShort(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // 5. toInt(Object, Converter)
    // -----------------------------------------------------------------------
    @Test
    public void testToIntTypical() {
        assertEquals((int) 'Z', CharacterConversions.toInt('Z', DUMMY_CONVERTER));
    }

    @Test
    public void testToIntMaxChar() {
        assertEquals(0xFFFF, CharacterConversions.toInt((char) 0xFFFF, DUMMY_CONVERTER));
    }

    @Test(expected = ClassCastException.class)
    public void testToIntWithNonCharacter() {
        CharacterConversions.toInt(123, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToIntWithNull() {
        CharacterConversions.toInt(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // 6. toLong(Object, Converter)
    // -----------------------------------------------------------------------
    @Test
    public void testToLongTypical() {
        assertEquals((long) 'm', CharacterConversions.toLong('m', DUMMY_CONVERTER));
    }

    @Test
    public void testToLongMaxChar() {
        assertEquals(0xFFFFL, CharacterConversions.toLong((char) 0xFFFF, DUMMY_CONVERTER));
    }

    @Test(expected = ClassCastException.class)
    public void testToLongWithNonCharacter() {
        CharacterConversions.toLong(new Object(), DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongWithNull() {
        CharacterConversions.toLong(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // 7. toFloat(Object, Converter)
    // -----------------------------------------------------------------------
    @Test
    public void testToFloatTypical() {
        assertEquals((float) 'p', CharacterConversions.toFloat('p', DUMMY_CONVERTER), 0.0f);
    }

    @Test
    public void testToFloatMaxChar() {
        assertEquals((float) 0xFFFF, CharacterConversions.toFloat((char) 0xFFFF, DUMMY_CONVERTER), 0.0f);
    }

    @Test(expected = ClassCastException.class)
    public void testToFloatWithNonCharacter() {
        CharacterConversions.toFloat(Boolean.FALSE, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToFloatWithNull() {
        CharacterConversions.toFloat(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // 8. toDouble(Object, Converter)
    // -----------------------------------------------------------------------
    @Test
    public void testToDoubleTypical() {
        assertEquals((double) 'q', CharacterConversions.toDouble('q', DUMMY_CONVERTER), 0.0);
    }

    @Test
    public void testToDoubleMaxChar() {
        assertEquals((double) 0xFFFF, CharacterConversions.toDouble((char) 0xFFFF, DUMMY_CONVERTER), 0.0);
    }

    @Test(expected = ClassCastException.class)
    public void testToDoubleWithNonCharacter() {
        CharacterConversions.toDouble(new int[]{1,2}, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleWithNull() {
        CharacterConversions.toDouble(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // 9. toAtomicInteger(Object, Converter)
    // -----------------------------------------------------------------------
    @Test
    public void testToAtomicIntegerTypical() {
        AtomicInteger ai = CharacterConversions.toAtomicInteger('c', DUMMY_CONVERTER);
        assertEquals((int) 'c', ai.get());
    }

    @Test
    public void testToAtomicIntegerMaxChar() {
        AtomicInteger ai = CharacterConversions.toAtomicInteger((char) 0xFFFF, DUMMY_CONVERTER);
        assertEquals(0xFFFF, ai.get());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerWithNonCharacter() {
        CharacterConversions.toAtomicInteger(Boolean.TRUE, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerWithNull() {
        CharacterConversions.toAtomicInteger(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // 10. toAtomicLong(Object, Converter)
    // -----------------------------------------------------------------------
    @Test
    public void testToAtomicLongTypical() {
        AtomicLong al = CharacterConversions.toAtomicLong('d', DUMMY_CONVERTER);
        assertEquals((long) 'd', al.get());
    }

    @Test
    public void testToAtomicLongMaxChar() {
        AtomicLong al = CharacterConversions.toAtomicLong((char) 0xFFFF, DUMMY_CONVERTER);
        assertEquals(0xFFFFL, al.get());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongWithNonCharacter() {
        CharacterConversions.toAtomicLong(12345, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongWithNull() {
        CharacterConversions.toAtomicLong(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // 11. toAtomicBoolean(Object, Converter)
    // -----------------------------------------------------------------------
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

    @Test(expected = ClassCastException.class)
    public void testToAtomicBooleanWithNonCharacter() {
        CharacterConversions.toAtomicBoolean(new Object(), DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBooleanWithNull() {
        CharacterConversions.toAtomicBoolean(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // 12. toBigInteger(Object, Converter)
    // -----------------------------------------------------------------------
    @Test
    public void testToBigIntegerTypical() {
        BigInteger bi = CharacterConversions.toBigInteger('e', DUMMY_CONVERTER);
        assertEquals(BigInteger.valueOf((long) 'e'), bi);
    }

    @Test
    public void testToBigIntegerMaxChar() {
        BigInteger bi = CharacterConversions.toBigInteger((char) 0xFFFF, DUMMY_CONVERTER);
        assertEquals(BigInteger.valueOf(0xFFFFL), bi);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigIntegerWithNonCharacter() {
        CharacterConversions.toBigInteger(Boolean.FALSE, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerWithNull() {
        CharacterConversions.toBigInteger(null, DUMMY_CONVERTER);
    }

    // -----------------------------------------------------------------------
    // 13. toBigDecimal(Object, Converter)
    // -----------------------------------------------------------------------
    @Test
    public void testToBigDecimalTypical() {
        BigDecimal bd = CharacterConversions.toBigDecimal('f', DUMMY_CONVERTER);
        assertEquals(BigDecimal.valueOf((long) 'f'), bd);
    }

    @Test
    public void testToBigDecimalMaxChar() {
        BigDecimal bd = CharacterConversions.toBigDecimal((char) 0xFFFF, DUMMY_CONVERTER);
        assertEquals(BigDecimal.valueOf(0xFFFFL), bd);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalWithNonCharacter() {
        CharacterConversions.toBigDecimal(new int[]{1,2,3}, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalWithNull() {
        CharacterConversions.toBigDecimal(null, DUMMY_CONVERTER);
    }
}
