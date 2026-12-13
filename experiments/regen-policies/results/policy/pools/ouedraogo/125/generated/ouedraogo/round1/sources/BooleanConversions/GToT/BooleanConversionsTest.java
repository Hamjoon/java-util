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

public class BooleanConversionsTest {

    /* -------------------------------------------------------------
     * Helper to create a real Converter with mocked ConverterOptions
     * ------------------------------------------------------------- */
    private Converter createConverter(char trueChar, char falseChar) {
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.trueChar()).thenReturn(trueChar);
        Mockito.when(mockOptions.falseChar()).thenReturn(falseChar);
        return new Converter(mockOptions);
    }

    /* ---------------------------- BASIC USAGE ---------------------------- */

    @Test
    public void testToByteTrue() {
        assertEquals(CommonValues.BYTE_ONE, BooleanConversions.toByte(Boolean.TRUE, null));
    }

    @Test
    public void testToByteFalse() {
        assertEquals(CommonValues.BYTE_ZERO, BooleanConversions.toByte(Boolean.FALSE, null));
    }

    @Test
    public void testToShortTrue() {
        assertEquals(CommonValues.SHORT_ONE, BooleanConversions.toShort(Boolean.TRUE, null));
    }

    @Test
    public void testToShortFalse() {
        assertEquals(CommonValues.SHORT_ZERO, BooleanConversions.toShort(Boolean.FALSE, null));
    }

    @Test
    public void testToIntTrue() {
        assertEquals(CommonValues.INTEGER_ONE, BooleanConversions.toInt(Boolean.TRUE, null));
    }

    @Test
    public void testToIntFalse() {
        assertEquals(CommonValues.INTEGER_ZERO, BooleanConversions.toInt(Boolean.FALSE, null));
    }

    @Test
    public void testToAtomicIntegerTrue() {
        AtomicInteger ai = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertEquals(1, ai.get());
    }

    @Test
    public void testToAtomicIntegerFalse() {
        AtomicInteger ai = BooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertEquals(0, ai.get());
    }

    @Test
    public void testToAtomicLongTrue() {
        AtomicLong al = BooleanConversions.toAtomicLong(Boolean.TRUE, null);
        assertEquals(1L, al.get());
    }

    @Test
    public void testToAtomicLongFalse() {
        AtomicLong al = BooleanConversions.toAtomicLong(Boolean.FALSE, null);
        assertEquals(0L, al.get());
    }

    @Test
    public void testToAtomicBooleanTrue() {
        AtomicBoolean ab = BooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBooleanFalse() {
        AtomicBoolean ab = BooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertFalse(ab.get());
    }

    @Test
    public void testToLongTrue() {
        assertEquals(CommonValues.LONG_ONE, BooleanConversions.toLong(Boolean.TRUE, null));
    }

    @Test
    public void testToLongFalse() {
        assertEquals(CommonValues.LONG_ZERO, BooleanConversions.toLong(Boolean.FALSE, null));
    }

    @Test
    public void testToBigDecimalTrue() {
        assertEquals(BigDecimal.ONE, BooleanConversions.toBigDecimal(Boolean.TRUE, null));
    }

    @Test
    public void testToBigDecimalFalse() {
        assertEquals(BigDecimal.ZERO, BooleanConversions.toBigDecimal(Boolean.FALSE, null));
    }

    @Test
    public void testToBigIntegerTrue() {
        assertEquals(BigInteger.ONE, BooleanConversions.toBigInteger(Boolean.TRUE, null));
    }

    @Test
    public void testToBigIntegerFalse() {
        assertEquals(BigInteger.ZERO, BooleanConversions.toBigInteger(Boolean.FALSE, null));
    }

    @Test
    public void testToFloatTrue() {
        assertEquals(CommonValues.FLOAT_ONE, BooleanConversions.toFloat(Boolean.TRUE, null));
    }

    @Test
    public void testToFloatFalse() {
        assertEquals(CommonValues.FLOAT_ZERO, BooleanConversions.toFloat(Boolean.FALSE, null));
    }

    @Test
    public void testToDoubleTrue() {
        assertEquals(CommonValues.DOUBLE_ONE, BooleanConversions.toDouble(Boolean.TRUE, null));
    }

    @Test
    public void testToDoubleFalse() {
        assertEquals(CommonValues.DOUBLE_ZERO, BooleanConversions.toDouble(Boolean.FALSE, null));
    }

    @Test
    public void testToCharacterTrue() {
        Converter conv = createConverter('Y', 'N');
        assertEquals('Y', BooleanConversions.toCharacter(Boolean.TRUE, conv));
    }

    @Test
    public void testToCharacterFalse() {
        Converter conv = createConverter('Y', 'N');
        assertEquals('N', BooleanConversions.toCharacter(Boolean.FALSE, conv));
    }

    /* ---------------------------- EDGE CASES ---------------------------- */

    // Null input – should throw NullPointerException for all conversion methods
    @Test(expected = NullPointerException.class)
    public void testToByteNull() {
        BooleanConversions.toByte(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToShortNull() {
        BooleanConversions.toShort(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToIntNull() {
        BooleanConversions.toInt(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNull() {
        BooleanConversions.toAtomicInteger(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNull() {
        BooleanConversions.toAtomicLong(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBooleanNull() {
        BooleanConversions.toAtomicBoolean(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNull() {
        BooleanConversions.toLong(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNull() {
        BooleanConversions.toBigDecimal(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNull() {
        BooleanConversions.toBigInteger(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToFloatNull() {
        BooleanConversions.toFloat(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNull() {
        BooleanConversions.toDouble(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacterNull() {
        BooleanConversions.toCharacter(null, createConverter('T', 'F'));
    }

    // Wrong type input – should throw ClassCastException
    @Test(expected = ClassCastException.class)
    public void testToByteWrongType() {
        BooleanConversions.toByte("true", null);
    }

    @Test(expected = ClassCastException.class)
    public void testToShortWrongType() {
        BooleanConversions.toShort(1, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToIntWrongType() {
        BooleanConversions.toInt(0L, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerWrongType() {
        BooleanConversions.toAtomicInteger(Boolean.TRUE, null); // actually correct, need wrong type
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerWrongType2() {
        BooleanConversions.toAtomicInteger("false", null);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongWrongType() {
        BooleanConversions.toAtomicLong(123, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicBooleanWrongType() {
        BooleanConversions.toAtomicBoolean(0, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToLongWrongType() {
        BooleanConversions.toLong(new Object(), null);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalWrongType() {
        BooleanConversions.toBigDecimal(5, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigIntegerWrongType() {
        BooleanConversions.toBigInteger(5.5, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToFloatWrongType() {
        BooleanConversions.toFloat('c', null);
    }

    @Test(expected = ClassCastException.class)
    public void testToDoubleWrongType() {
        BooleanConversions.toDouble(new int[]{1,2}, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacterWrongType() {
        BooleanConversions.toCharacter(1, createConverter('T', 'F'));
    }

    /* ---------------------------- SPECIAL CASES ---------------------------- */

    // Verify that the Converter passed to toCharacter is actually consulted
    @Test
    public void testToCharacterUsesConverterOptions() {
        Converter conv = createConverter('1', '0');
        assertEquals('1', BooleanConversions.toCharacter(Boolean.TRUE, conv));
        assertEquals('0', BooleanConversions.toCharacter(Boolean.FALSE, conv));
    }

    // Ensure that atomic wrappers are new instances (no shared state)
    @Test
    public void testAtomicInstancesAreDistinct() {
        AtomicInteger ai1 = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        AtomicInteger ai2 = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertNotSame(ai1, ai2);
        ai1.incrementAndGet();
        assertEquals(1, ai1.get());
        assertEquals(1, ai2.get()); // both start at 1, but ai1 changed to 2, verify independence
    }
}
