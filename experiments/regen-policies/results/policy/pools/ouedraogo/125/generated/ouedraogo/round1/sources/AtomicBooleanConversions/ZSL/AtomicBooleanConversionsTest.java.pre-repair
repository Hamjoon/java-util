package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicBooleanConversionsTest {

    private final Converter converter = new Converter(new ConverterOptions());

    /* ---------- Byte conversion ---------- */
    @Test
    public void testToByteTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        Byte result = AtomicBooleanConversions.toByte(source, converter);
        assertEquals(CommonValues.BYTE_ONE, result);
    }

    @Test
    public void testToByteFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        Byte result = AtomicBooleanConversions.toByte(source, converter);
        assertEquals(CommonValues.BYTE_ZERO, result);
    }

    /* ---------- Short conversion ---------- */
    @Test
    public void testToShortTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        Short result = AtomicBooleanConversions.toShort(source, converter);
        assertEquals(CommonValues.SHORT_ONE, result);
    }

    @Test
    public void testToShortFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        Short result = AtomicBooleanConversions.toShort(source, converter);
        assertEquals(CommonValues.SHORT_ZERO, result);
    }

    /* ---------- Integer conversion ---------- */
    @Test
    public void testToIntTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        Integer result = AtomicBooleanConversions.toInt(source, converter);
        assertEquals(CommonValues.INTEGER_ONE, result);
    }

    @Test
    public void testToIntFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        Integer result = AtomicBooleanConversions.toInt(source, converter);
        assertEquals(CommonValues.INTEGER_ZERO, result);
    }

    /* ---------- Long conversion ---------- */
    @Test
    public void testToLongTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        Long result = AtomicBooleanConversions.toLong(source, converter);
        assertEquals(CommonValues.LONG_ONE, result);
    }

    @Test
    public void testToLongFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        Long result = AtomicBooleanConversions.toLong(source, converter);
        assertEquals(CommonValues.LONG_ZERO, result);
    }

    /* ---------- Float conversion ---------- */
    @Test
    public void testToFloatTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        Float result = AtomicBooleanConversions.toFloat(source, converter);
        assertEquals(CommonValues.FLOAT_ONE, result);
    }

    @Test
    public void testToFloatFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        Float result = AtomicBooleanConversions.toFloat(source, converter);
        assertEquals(CommonValues.FLOAT_ZERO, result);
    }

    /* ---------- Double conversion ---------- */
    @Test
    public void testToDoubleTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        Double result = AtomicBooleanConversions.toDouble(source, converter);
        assertEquals(CommonValues.DOUBLE_ONE, result);
    }

    @Test
    public void testToDoubleFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        Double result = AtomicBooleanConversions.toDouble(source, converter);
        assertEquals(CommonValues.DOUBLE_ZERO, result);
    }

    /* ---------- Boolean conversion ---------- */
    @Test
    public void testToBooleanTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        boolean result = AtomicBooleanConversions.toBoolean(source, converter);
        assertTrue(result);
    }

    @Test
    public void testToBooleanFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        boolean result = AtomicBooleanConversions.toBoolean(source, converter);
        assertFalse(result);
    }

    /* ---------- AtomicBoolean conversion ---------- */
    @Test
    public void testToAtomicBooleanTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(source, converter);
        assertNotSame(source, result);
        assertTrue(result.get());
    }

    @Test
    public void testToAtomicBooleanFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(source, converter);
        assertNotSame(source, result);
        assertFalse(result.get());
    }

    /* ---------- AtomicInteger conversion ---------- */
    @Test
    public void testToAtomicIntegerTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, converter);
        assertEquals(1, result.get());
    }

    @Test
    public void testToAtomicIntegerFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, converter);
        assertEquals(0, result.get());
    }

    /* ---------- AtomicLong conversion ---------- */
    @Test
    public void testToAtomicLongTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, converter);
        assertEquals(1L, result.get());
    }

    @Test
    public void testToAtomicLongFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, converter);
        assertEquals(0L, result.get());
    }

    /* ---------- Character conversion ---------- */
    @Test
    public void testToCharacterTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        ConverterOptions options = converter.getOptions();
        char expected = options.trueChar();
        char result = AtomicBooleanConversions.toCharacter(source, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToCharacterFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        ConverterOptions options = converter.getOptions();
        char expected = options.falseChar();
        char result = AtomicBooleanConversions.toCharacter(source, converter);
        assertEquals(expected, result);
    }

    /* ---------- BigDecimal conversion ---------- */
    @Test
    public void testToBigDecimalTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(source, converter);
        assertEquals(BigDecimal.ONE, result);
    }

    @Test
    public void testToBigDecimalFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(source, converter);
        assertEquals(BigDecimal.ZERO, result);
    }

    /* ---------- BigInteger conversion ---------- */
    @Test
    public void testToBigIntegerTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        BigInteger result = AtomicBooleanConversions.toBigInteger(source, converter);
        assertEquals(BigInteger.ONE, result);
    }

    @Test
    public void testToBigIntegerFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        BigInteger result = AtomicBooleanConversions.toBigInteger(source, converter);
        assertEquals(BigInteger.ZERO, result);
    }
}
