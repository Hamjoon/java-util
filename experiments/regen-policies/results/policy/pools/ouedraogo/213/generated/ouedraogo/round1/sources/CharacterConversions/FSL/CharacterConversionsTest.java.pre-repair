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

    // Helper to obtain a non‑null Converter (the implementation does not use it,
    // but passing a real instance mirrors normal usage).
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    @Test
    public void testToStringWithNonNull() {
        Character ch = 'Z';
        String result = CharacterConversions.toString(ch, CONVERTER);
        assertEquals("Z", result);
    }

    @Test
    public void testToStringWithNull() {
        // "" + null yields the string "null"
        String result = CharacterConversions.toString(null, CONVERTER);
        assertEquals("null", result);
    }

    @Test
    public void testToBooleanTrueValues() {
        // control character with code 1
        assertTrue(CharacterConversions.toBoolean((char) 1, CONVERTER));
        // lower‑case and upper‑case variants
        assertTrue(CharacterConversions.toBoolean('t', CONVERTER));
        assertTrue(CharacterConversions.toBoolean('T', CONVERTER));
        assertTrue(CharacterConversions.toBoolean('1', CONVERTER));
        assertTrue(CharacterConversions.toBoolean('y', CONVERTER));
        assertTrue(CharacterConversions.toBoolean('Y', CONVERTER));
    }

    @Test
    public void testToBooleanFalseValues() {
        assertFalse(CharacterConversions.toBoolean('f', CONVERTER));
        assertFalse(CharacterConversions.toBoolean('0', CONVERTER));
        assertFalse(CharacterConversions.toBoolean('n', CONVERTER));
        assertFalse(CharacterConversions.toBoolean('N', CONVERTER));
        assertFalse(CharacterConversions.toBoolean('z', CONVERTER));
    }

    @Test
    public void testNumericConversionsWithinByteRange() {
        char ch = 'A'; // 65
        assertEquals((byte) 65, CharacterConversions.toByte(ch, CONVERTER));
        assertEquals((short) 65, CharacterConversions.toShort(ch, CONVERTER));
        assertEquals(65, CharacterConversions.toInt(ch, CONVERTER));
        assertEquals(65L, CharacterConversions.toLong(ch, CONVERTER));
        assertEquals(65.0f, CharacterConversions.toFloat(ch, CONVERTER), 0.0f);
        assertEquals(65.0, CharacterConversions.toDouble(ch, CONVERTER), 0.0);
    }

    @Test
    public void testNumericConversionsOverflowByte() {
        char ch = (char) 200; // value 200, exceeds signed byte range
        byte expected = (byte) 200; // -56 due to overflow
        assertEquals(expected, CharacterConversions.toByte(ch, CONVERTER));
        // other numeric conversions should retain the full int value
        assertEquals(200, CharacterConversions.toInt(ch, CONVERTER));
        assertEquals(200L, CharacterConversions.toLong(ch, CONVERTER));
    }

    @Test
    public void testAtomicIntegerAndLong() {
        char ch = 'b'; // 98
        AtomicInteger ai = CharacterConversions.toAtomicInteger(ch, CONVERTER);
        AtomicLong al = CharacterConversions.toAtomicLong(ch, CONVERTER);
        assertEquals(98, ai.get());
        assertEquals(98L, al.get());
    }

    @Test
    public void testAtomicBoolean() {
        // true case
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean('Y', CONVERTER);
        assertTrue(abTrue.get());

        // false case
        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean('n', CONVERTER);
        assertFalse(abFalse.get());
    }

    @Test
    public void testBigIntegerAndBigDecimal() {
        char ch = 'C'; // 67
        BigInteger bi = CharacterConversions.toBigInteger(ch, CONVERTER);
        BigDecimal bd = CharacterConversions.toBigDecimal(ch, CONVERTER);
        assertEquals(BigInteger.valueOf(67), bi);
        assertEquals(BigDecimal.valueOf(67), bd);
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidObjectThrowsClassCastException() {
        // Passing an Integer should cause a ClassCastException when cast to char
        CharacterConversions.toInt(Integer.valueOf(10), CONVERTER);
    }

    @Test
    public void testAllConversionsWithSameCharacter() {
        char ch = 'x'; // 120
        // Verify that every conversion method yields a value consistent with the char code
        assertEquals("x", CharacterConversions.toString(ch, CONVERTER));
        assertEquals(120, CharacterConversions.toByte(ch, CONVERTER));
        assertEquals(120, CharacterConversions.toShort(ch, CONVERTER));
        assertEquals(120, CharacterConversions.toInt(ch, CONVERTER));
        assertEquals(120L, CharacterConversions.toLong(ch, CONVERTER));
        assertEquals(120.0f, CharacterConversions.toFloat(ch, CONVERTER), 0.0f);
        assertEquals(120.0, CharacterConversions.toDouble(ch, CONVERTER), 0.0);
        assertEquals(BigInteger.valueOf(120), CharacterConversions.toBigInteger(ch, CONVERTER));
        assertEquals(BigDecimal.valueOf(120), CharacterConversions.toBigDecimal(ch, CONVERTER));
        assertEquals(new AtomicInteger(120), CharacterConversions.toAtomicInteger(ch, CONVERTER));
        assertEquals(new AtomicLong(120L), CharacterConversions.toAtomicLong(ch, CONVERTER));
        // Boolean conversion: 'x' is not a true value
        assertFalse(CharacterConversions.toAtomicBoolean(ch, CONVERTER).get());
    }
}
