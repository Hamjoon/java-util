package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BooleanConversionsTest {

    // ----------------------------------------------------------------------
    // Helper methods
    // ----------------------------------------------------------------------
    private Converter buildConverterWithChars(char trueChar, char falseChar) {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.trueChar()).thenReturn(trueChar);
        Mockito.when(options.falseChar()).thenReturn(falseChar);
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    // ----------------------------------------------------------------------
    // Basic functional tests – true value
    // ----------------------------------------------------------------------
    @Test
    public void testToByteTrue() {
        Byte result = BooleanConversions.toByte(Boolean.TRUE, new Converter(null));
        assertEquals(Byte.valueOf((byte)1), result);
    }

    @Test
    public void testToShortTrue() {
        Short result = BooleanConversions.toShort(Boolean.TRUE, new Converter(null));
        assertEquals(Short.valueOf((short)1), result);
    }

    @Test
    public void testToIntTrue() {
        Integer result = BooleanConversions.toInt(Boolean.TRUE, new Converter(null));
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testToAtomicIntegerTrue() {
        AtomicInteger result = BooleanConversions.toAtomicInteger(Boolean.TRUE, new Converter(null));
        assertEquals(1, result.get());
    }

    @Test
    public void testToAtomicLongTrue() {
        AtomicLong result = BooleanConversions.toAtomicLong(Boolean.TRUE, new Converter(null));
        assertEquals(1L, result.get());
    }

    @Test
    public void testToAtomicBooleanTrue() {
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(Boolean.TRUE, new Converter(null));
        assertTrue(result.get());
    }

    @Test
    public void testToLongTrue() {
        Long result = BooleanConversions.toLong(Boolean.TRUE, new Converter(null));
        assertEquals(Long.valueOf(1L), result);
    }

    @Test
    public void testToBigDecimalTrue() {
        BigDecimal result = BooleanConversions.toBigDecimal(Boolean.TRUE, new Converter(null));
        assertEquals(BigDecimal.ONE, result);
    }

    @Test
    public void testToBigIntegerTrue() {
        BigInteger result = BooleanConversions.toBigInteger(Boolean.TRUE, new Converter(null));
        assertEquals(BigInteger.ONE, result);
    }

    @Test
    public void testToFloatTrue() {
        Float result = BooleanConversions.toFloat(Boolean.TRUE, new Converter(null));
        assertEquals(Float.valueOf(1.0f), result);
    }

    @Test
    public void testToDoubleTrue() {
        Double result = BooleanConversions.toDouble(Boolean.TRUE, new Converter(null));
        assertEquals(Double.valueOf(1.0), result);
    }

    @Test
    public void testToCharacterTrue() {
        Converter converter = buildConverterWithChars('Y', 'N');
        char result = BooleanConversions.toCharacter(Boolean.TRUE, converter);
        assertEquals('Y', result);
    }

    // ----------------------------------------------------------------------
    // Basic functional tests – false value
    // ----------------------------------------------------------------------
    @Test
    public void testToByteFalse() {
        Byte result = BooleanConversions.toByte(Boolean.FALSE, new Converter(null));
        assertEquals(Byte.valueOf((byte)0), result);
    }

    @Test
    public void testToShortFalse() {
        Short result = BooleanConversions.toShort(Boolean.FALSE, new Converter(null));
        assertEquals(Short.valueOf((short)0), result);
    }

    @Test
    public void testToIntFalse() {
        Integer result = BooleanConversions.toInt(Boolean.FALSE, new Converter(null));
        assertEquals(Integer.valueOf(0), result);
    }

    @Test
    public void testToAtomicIntegerFalse() {
        AtomicInteger result = BooleanConversions.toAtomicInteger(Boolean.FALSE, new Converter(null));
        assertEquals(0, result.get());
    }

    @Test
    public void testToAtomicLongFalse() {
        AtomicLong result = BooleanConversions.toAtomicLong(Boolean.FALSE, new Converter(null));
        assertEquals(0L, result.get());
    }

    @Test
    public void testToAtomicBooleanFalse() {
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(Boolean.FALSE, new Converter(null));
        assertFalse(result.get());
    }

    @Test
    public void testToLongFalse() {
        Long result = BooleanConversions.toLong(Boolean.FALSE, new Converter(null));
        assertEquals(Long.valueOf(0L), result);
    }

    @Test
    public void testToBigDecimalFalse() {
        BigDecimal result = BooleanConversions.toBigDecimal(Boolean.FALSE, new Converter(null));
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    public void testToBigIntegerFalse() {
        BigInteger result = BooleanConversions.toBigInteger(Boolean.FALSE, new Converter(null));
        assertEquals(BigInteger.ZERO, result);
    }

    @Test
    public void testToFloatFalse() {
        Float result = BooleanConversions.toFloat(Boolean.FALSE, new Converter(null));
        assertEquals(Float.valueOf(0.0f), result);
    }

    @Test
    public void testToDoubleFalse() {
        Double result = BooleanConversions.toDouble(Boolean.FALSE, new Converter(null));
        assertEquals(Double.valueOf(0.0), result);
    }

    @Test
    public void testToCharacterFalse() {
        Converter converter = buildConverterWithChars('Y', 'N');
        char result = BooleanConversions.toCharacter(Boolean.FALSE, converter);
        assertEquals('N', result);
    }

    // ----------------------------------------------------------------------
    // Edge case tests – null input
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToByteNull() {
        BooleanConversions.toByte(null, new Converter(null));
    }

    @Test(expected = NullPointerException.class)
    public void testToShortNull() {
        BooleanConversions.toShort(null, new Converter(null));
    }

    @Test(expected = NullPointerException.class)
    public void testToIntNull() {
        BooleanConversions.toInt(null, new Converter(null));
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNull() {
        BooleanConversions.toAtomicInteger(null, new Converter(null));
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNull() {
        BooleanConversions.toAtomicLong(null, new Converter(null));
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBooleanNull() {
        BooleanConversions.toAtomicBoolean(null, new Converter(null));
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNull() {
        BooleanConversions.toLong(null, new Converter(null));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNull() {
        BooleanConversions.toBigDecimal(null, new Converter(null));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNull() {
        BooleanConversions.toBigInteger(null, new Converter(null));
    }

    @Test(expected = NullPointerException.class)
    public void testToFloatNull() {
        BooleanConversions.toFloat(null, new Converter(null));
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNull() {
        BooleanConversions.toDouble(null, new Converter(null));
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacterNull() {
        BooleanConversions.toCharacter(null, new Converter(null));
    }

    // ----------------------------------------------------------------------
    // Edge case tests – non‑Boolean input (should throw ClassCastException)
    // ----------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToByteWithString() {
        BooleanConversions.toByte("not a boolean", new Converter(null));
    }

    @Test(expected = ClassCastException.class)
    public void testToShortWithInteger() {
        BooleanConversions.toShort(123, new Converter(null));
    }

    @Test(expected = ClassCastException.class)
    public void testToIntWithDouble() {
        BooleanConversions.toInt(3.14, new Converter(null));
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerWithArray() {
        BooleanConversions.toAtomicInteger(new int[]{1,2}, new Converter(null));
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongWithObject() {
        BooleanConversions.toAtomicLong(new Object(), new Converter(null));
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicBooleanWithList() {
        BooleanConversions.toAtomicBoolean(java.util.Collections.emptyList(), new Converter(null));
    }

    @Test(expected = ClassCastException.class)
    public void testToLongWithChar() {
        BooleanConversions.toLong('c', new Converter(null));
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalWithByte() {
        BooleanConversions.toBigDecimal((byte)5, new Converter(null));
    }

    @Test(expected = ClassCastException.class)
    public void testToBigIntegerWithFloat() {
        BooleanConversions.toBigInteger(2.5f, new Converter(null));
    }

    @Test(expected = ClassCastException.class)
    public void testToFloatWithLong() {
        BooleanConversions.toFloat(100L, new Converter(null));
    }

    @Test(expected = ClassCastException.class)
    public void testToDoubleWithShort() {
        BooleanConversions.toDouble((short)2, new Converter(null));
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacterWithBooleanArray() {
        BooleanConversions.toCharacter(new Boolean[]{true}, new Converter(null));
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks – ensure the Converter instance is actually used for toCharacter
    // ----------------------------------------------------------------------
    @Test
    public void testToCharacterUsesConverterOptions() {
        Converter converter = buildConverterWithChars('T', 'F');
        char trueChar = BooleanConversions.toCharacter(Boolean.TRUE, converter);
        char falseChar = BooleanConversions.toCharacter(Boolean.FALSE, converter);
        assertThat(trueChar, is('T'));
        assertThat(falseChar, is('F'));
        // Verify that the same ConverterOptions instance was queried twice
        Mockito.verify(converter.getOptions(), Mockito.times(2)).trueChar();
        Mockito.verify(converter.getOptions(), Mockito.times(2)).falseChar();
    }
}
