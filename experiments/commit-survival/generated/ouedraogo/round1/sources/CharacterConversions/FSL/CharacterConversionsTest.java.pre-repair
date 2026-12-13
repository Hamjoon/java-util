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

    // Helper to create a dummy Converter – the methods under test do not use it.
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToStringWithCharacter() {
        Converter conv = dummyConverter();
        Character ch = 'Z';
        assertEquals("Z", CharacterConversions.toString(ch, conv));
    }

    @Test
    public void testToStringWithNonCharacterObject() {
        Converter conv = dummyConverter();
        Integer i = 123;
        assertEquals("123", CharacterConversions.toString(i, conv));
    }

    @Test
    public void testToStringWithNull() {
        Converter conv = dummyConverter();
        assertEquals("null", CharacterConversions.toString(null, conv));
    }

    @Test
    public void testToBooleanTrueValues() {
        Converter conv = dummyConverter();
        assertTrue(CharacterConversions.toBoolean((char) 1, conv));
        assertTrue(CharacterConversions.toBoolean('t', conv));
        assertTrue(CharacterConversions.toBoolean('T', conv));
        assertTrue(CharacterConversions.toBoolean('1', conv));
        assertTrue(CharacterConversions.toBoolean('y', conv));
        assertTrue(CharacterConversions.toBoolean('Y', conv));
    }

    @Test
    public void testToBooleanFalseValues() {
        Converter conv = dummyConverter();
        assertFalse(CharacterConversions.toBoolean('0', conv));
        assertFalse(CharacterConversions.toBoolean('n', conv));
        assertFalse(CharacterConversions.toBoolean('N', conv));
        assertFalse(CharacterConversions.toBoolean('a', conv));
        assertFalse(CharacterConversions.toBoolean(' ', conv));
    }

    @Test
    public void testNumericConversions() {
        Converter conv = dummyConverter();
        char sample = 'A'; // Unicode 65

        assertEquals((byte) 65, CharacterConversions.toByte(sample, conv));
        assertEquals((short) 65, CharacterConversions.toShort(sample, conv));
        assertEquals(65, CharacterConversions.toInt(sample, conv));
        assertEquals(65L, CharacterConversions.toLong(sample, conv));
        assertEquals(65.0f, CharacterConversions.toFloat(sample, conv), 0.0f);
        assertEquals(65.0, CharacterConversions.toDouble(sample, conv), 0.0);
    }

    @Test
    public void testNumericConversionsOverflow() {
        Converter conv = dummyConverter();
        char high = (char) 0x1FF; // 511 decimal

        // byte overflow – 511 % 256 = 255, which as signed byte is -1
        assertEquals((byte) -1, CharacterConversions.toByte(high, conv));
        // short fits
        assertEquals((short) 511, CharacterConversions.toShort(high, conv));
        // int, long, float, double keep the value
        assertEquals(511, CharacterConversions.toInt(high, conv));
        assertEquals(511L, CharacterConversions.toLong(high, conv));
        assertEquals(511.0f, CharacterConversions.toFloat(high, conv), 0.0f);
        assertEquals(511.0, CharacterConversions.toDouble(high, conv), 0.0);
    }

    @Test
    public void testAtomicConversions() {
        Converter conv = dummyConverter();
        char sample = 'B'; // 66

        AtomicInteger ai = CharacterConversions.toAtomicInteger(sample, conv);
        assertEquals(66, ai.get());

        AtomicLong al = CharacterConversions.toAtomicLong(sample, conv);
        assertEquals(66L, al.get());

        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean('t', conv);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean('0', conv);
        assertFalse(abFalse.get());
    }

    @Test
    public void testBigIntegerAndBigDecimal() {
        Converter conv = dummyConverter();
        char sample = 'C'; // 67

        BigInteger bi = CharacterConversions.toBigInteger(sample, conv);
        assertEquals(BigInteger.valueOf(67), bi);

        BigDecimal bd = CharacterConversions.toBigDecimal(sample, conv);
        assertEquals(BigDecimal.valueOf(67), bd);
    }

    @Test
    public void testAllConversionsWithZeroChar() {
        Converter conv = dummyConverter();
        char zero = '\0';

        assertEquals("", CharacterConversions.toString(zero, conv));
        assertFalse(CharacterConversions.toBoolean(zero, conv));

        assertEquals((byte) 0, CharacterConversions.toByte(zero, conv));
        assertEquals((short) 0, CharacterConversions.toShort(zero, conv));
        assertEquals(0, CharacterConversions.toInt(zero, conv));
        assertEquals(0L, CharacterConversions.toLong(zero, conv));
        assertEquals(0.0f, CharacterConversions.toFloat(zero, conv), 0.0f);
        assertEquals(0.0, CharacterConversions.toDouble(zero, conv), 0.0);

        assertEquals(0, CharacterConversions.toAtomicInteger(zero, conv).get());
        assertEquals(0L, CharacterConversions.toAtomicLong(zero, conv).get());
        assertFalse(CharacterConversions.toAtomicBoolean(zero, conv).get());

        assertEquals(BigInteger.ZERO, CharacterConversions.toBigInteger(zero, conv));
        assertEquals(BigDecimal.ZERO, CharacterConversions.toBigDecimal(zero, conv));
    }
}
