package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class BooleanConversionsTest {

    // Helper method to create a Converter with default options.
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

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

    @Test
    public void testToAtomicIntegerTrue() {
        AtomicInteger result = BooleanConversions.toAtomicInteger(Boolean.TRUE, defaultConverter());
        assertEquals(1, result.get());
    }

    @Test
    public void testToAtomicIntegerFalse() {
        AtomicInteger result = BooleanConversions.toAtomicInteger(Boolean.FALSE, defaultConverter());
        assertEquals(0, result.get());
    }

    @Test
    public void testToAtomicLongTrue() {
        AtomicLong result = BooleanConversions.toAtomicLong(Boolean.TRUE, defaultConverter());
        assertEquals(1L, result.get());
    }

    @Test
    public void testToAtomicLongFalse() {
        AtomicLong result = BooleanConversions.toAtomicLong(Boolean.FALSE, defaultConverter());
        assertEquals(0L, result.get());
    }

    @Test
    public void testToAtomicBooleanTrue() {
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(Boolean.TRUE, defaultConverter());
        assertTrue(result.get());
    }

    @Test
    public void testToAtomicBooleanFalse() {
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(Boolean.FALSE, defaultConverter());
        assertFalse(result.get());
    }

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

    @Test
    public void testToBigDecimalTrue() {
        BigDecimal result = BooleanConversions.toBigDecimal(Boolean.TRUE, defaultConverter());
        assertEquals(BigDecimal.ONE, result);
    }

    @Test
    public void testToBigDecimalFalse() {
        BigDecimal result = BooleanConversions.toBigDecimal(Boolean.FALSE, defaultConverter());
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    public void testToBigIntegerTrue() {
        BigInteger result = BooleanConversions.toBigInteger(Boolean.TRUE, defaultConverter());
        assertEquals(BigInteger.ONE, result);
    }

    @Test
    public void testToBigIntegerFalse() {
        BigInteger result = BooleanConversions.toBigInteger(Boolean.FALSE, defaultConverter());
        assertEquals(BigInteger.ZERO, result);
    }

    @Test
    public void testToFloatTrue() {
        Float result = BooleanConversions.toFloat(Boolean.TRUE, defaultConverter());
        assertEquals(Float.valueOf(1.0f), result);
    }

    @Test
    public void testToFloatFalse() {
        Float result = BooleanConversions.toFloat(Boolean.FALSE, defaultConverter());
        assertEquals(Float.valueOf(0.0f), result);
    }

    @Test
    public void testToDoubleTrue() {
        Double result = BooleanConversions.toDouble(Boolean.TRUE, defaultConverter());
        assertEquals(Double.valueOf(1.0), result);
    }

    @Test
    public void testToDoubleFalse() {
        Double result = BooleanConversions.toDouble(Boolean.FALSE, defaultConverter());
        assertEquals(Double.valueOf(0.0), result);
    }

    @Test
    public void testToCharacterTrueUsesOptionsTrueChar() {
        ConverterOptions options = new ConverterOptions(); // assume default trueChar/falseChar are defined
        Converter converter = new Converter(options);
        char result = BooleanConversions.toCharacter(Boolean.TRUE, converter);
        assertEquals(options.trueChar(), result);
    }

    @Test
    public void testToCharacterFalseUsesOptionsFalseChar() {
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);
        char result = BooleanConversions.toCharacter(Boolean.FALSE, converter);
        assertEquals(options.falseChar(), result);
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidInputThrowsClassCastException() {
        // Passing a non‑Boolean object should cause a ClassCastException inside the conversion method.
        BooleanConversions.toInt("not a boolean", defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testNullInputThrowsNullPointerException() {
        // The implementation dereferences the cast value, so a null argument leads to NPE.
        BooleanConversions.toLong(null, defaultConverter());
    }
}
