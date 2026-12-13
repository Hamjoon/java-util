package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class BooleanConversionsTest {

    // Helper to create a default Converter (uses default options)
    private Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /*-------------------- Boolean -> Byte --------------------*/

    @Test
    public void testToByteTrue() {
        Byte result = BooleanConversions.toByte(Boolean.TRUE, defaultConverter());
        assertEquals(Byte.valueOf((byte) 1), result);
    }

    @Test
    public void testToByteFalse() {
        Byte result = BooleanConversions.toByte(Boolean.FALSE, defaultConverter());
        assertEquals(Byte.valueOf((byte) 0), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteNull() {
        BooleanConversions.toByte(null, defaultConverter());
    }

    /*-------------------- Boolean -> Short --------------------*/

    @Test
    public void testToShortTrue() {
        Short result = BooleanConversions.toShort(Boolean.TRUE, defaultConverter());
        assertEquals(Short.valueOf((short) 1), result);
    }

    @Test
    public void testToShortFalse() {
        Short result = BooleanConversions.toShort(Boolean.FALSE, defaultConverter());
        assertEquals(Short.valueOf((short) 0), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToShortNull() {
        BooleanConversions.toShort(null, defaultConverter());
    }

    /*-------------------- Boolean -> Integer --------------------*/

    @Test
    public void testToIntTrue() {
        Integer result = BooleanConversions.toInt(Boolean.TRUE, defaultConverter());
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testToIntFalse() {
        Integer result = BooleanConversions.toInt(Boolean.FALSE, defaultConverter());
        assertEquals(Integer.valueOf(0), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToIntNull() {
        BooleanConversions.toInt(null, defaultConverter());
    }

    /*-------------------- Boolean -> AtomicInteger --------------------*/

    @Test
    public void testToAtomicIntegerTrue() {
        AtomicInteger ai = BooleanConversions.toAtomicInteger(Boolean.TRUE, defaultConverter());
        assertEquals(1, ai.get());
    }

    @Test
    public void testToAtomicIntegerFalse() {
        AtomicInteger ai = BooleanConversions.toAtomicInteger(Boolean.FALSE, defaultConverter());
        assertEquals(0, ai.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNull() {
        BooleanConversions.toAtomicInteger(null, defaultConverter());
    }

    /*-------------------- Boolean -> AtomicLong --------------------*/

    @Test
    public void testToAtomicLongTrue() {
        AtomicLong al = BooleanConversions.toAtomicLong(Boolean.TRUE, defaultConverter());
        assertEquals(1L, al.get());
    }

    @Test
    public void testToAtomicLongFalse() {
        AtomicLong al = BooleanConversions.toAtomicLong(Boolean.FALSE, defaultConverter());
        assertEquals(0L, al.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNull() {
        BooleanConversions.toAtomicLong(null, defaultConverter());
    }

    /*-------------------- Boolean -> AtomicBoolean --------------------*/

    @Test
    public void testToAtomicBooleanTrue() {
        AtomicBoolean ab = BooleanConversions.toAtomicBoolean(Boolean.TRUE, defaultConverter());
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBooleanFalse() {
        AtomicBoolean ab = BooleanConversions.toAtomicBoolean(Boolean.FALSE, defaultConverter());
        assertFalse(ab.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBooleanNull() {
        BooleanConversions.toAtomicBoolean(null, defaultConverter());
    }

    /*-------------------- Boolean -> Long --------------------*/

    @Test
    public void testToLongTrue() {
        Long result = BooleanConversions.toLong(Boolean.TRUE, defaultConverter());
        assertEquals(Long.valueOf(1L), result);
    }

    @Test
    public void testToLongFalse() {
        Long result = BooleanConversions.toLong(Boolean.FALSE, defaultConverter());
        assertEquals(Long.valueOf(0L), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNull() {
        BooleanConversions.toLong(null, defaultConverter());
    }

    /*-------------------- Boolean -> BigDecimal --------------------*/

    @Test
    public void testToBigDecimalTrue() {
        BigDecimal bd = BooleanConversions.toBigDecimal(Boolean.TRUE, defaultConverter());
        assertEquals(BigDecimal.ONE, bd);
    }

    @Test
    public void testToBigDecimalFalse() {
        BigDecimal bd = BooleanConversions.toBigDecimal(Boolean.FALSE, defaultConverter());
        assertEquals(BigDecimal.ZERO, bd);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNull() {
        BooleanConversions.toBigDecimal(null, defaultConverter());
    }

    /*-------------------- Boolean -> BigInteger --------------------*/

    @Test
    public void testToBigIntegerTrue() {
        BigInteger bi = BooleanConversions.toBigInteger(Boolean.TRUE, defaultConverter());
        assertEquals(BigInteger.ONE, bi);
    }

    @Test
    public void testToBigIntegerFalse() {
        BigInteger bi = BooleanConversions.toBigInteger(Boolean.FALSE, defaultConverter());
        assertEquals(BigInteger.ZERO, bi);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNull() {
        BooleanConversions.toBigInteger(null, defaultConverter());
    }

    /*-------------------- Boolean -> Float --------------------*/

    @Test
    public void testToFloatTrue() {
        Float f = BooleanConversions.toFloat(Boolean.TRUE, defaultConverter());
        assertEquals(Float.valueOf(1.0f), f);
    }

    @Test
    public void testToFloatFalse() {
        Float f = BooleanConversions.toFloat(Boolean.FALSE, defaultConverter());
        assertEquals(Float.valueOf(0.0f), f);
    }

    @Test(expected = NullPointerException.class)
    public void testToFloatNull() {
        BooleanConversions.toFloat(null, defaultConverter());
    }

    /*-------------------- Boolean -> Double --------------------*/

    @Test
    public void testToDoubleTrue() {
        Double d = BooleanConversions.toDouble(Boolean.TRUE, defaultConverter());
        assertEquals(Double.valueOf(1.0d), d);
    }

    @Test
    public void testToDoubleFalse() {
        Double d = BooleanConversions.toDouble(Boolean.FALSE, defaultConverter());
        assertEquals(Double.valueOf(0.0d), d);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNull() {
        BooleanConversions.toDouble(null, defaultConverter());
    }

    /*-------------------- Boolean -> Character --------------------*/

    @Test
    public void testToCharacterTrueUsesOption() {
        Converter converter = defaultConverter();
        char expected = converter.getOptions().trueChar();
        char result = BooleanConversions.toCharacter(Boolean.TRUE, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToCharacterFalseUsesOption() {
        Converter converter = defaultConverter();
        char expected = converter.getOptions().falseChar();
        char result = BooleanConversions.toCharacter(Boolean.FALSE, converter);
        assertEquals(expected, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacterNull() {
        BooleanConversions.toCharacter(null, defaultConverter());
    }
}
