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
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link BooleanConversions}.
 * The test class is placed in the same package so it can access the
 * package‑private static methods.
 */
public class BooleanConversionsTest {

    /* -------------------------------------------------------------------- */
    /* Helper to create a Converter with mocked options for toCharacter()   */
    /* -------------------------------------------------------------------- */
    private static Converter converterWithChars(char trueChar, char falseChar) {
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.trueChar()).thenReturn(trueChar);
        Mockito.when(mockOptions.falseChar()).thenReturn(falseChar);
        return new Converter(mockOptions);
    }

    /* -------------------------------------------------------------------- */
    /* Basic functional tests – true value                                 */
    /* -------------------------------------------------------------------- */
    @Test
    public void testToByteTrue() {
        assertEquals(Byte.valueOf((byte)1), BooleanConversions.toByte(Boolean.TRUE, null));
    }

    @Test
    public void testToShortTrue() {
        assertEquals(Short.valueOf((short)1), BooleanConversions.toShort(Boolean.TRUE, null));
    }

    @Test
    public void testToIntTrue() {
        assertEquals(Integer.valueOf(1), BooleanConversions.toInt(Boolean.TRUE, null));
    }

    @Test
    public void testToAtomicIntegerTrue() {
        AtomicInteger ai = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertEquals(1, ai.get());
    }

    @Test
    public void testToAtomicLongTrue() {
        AtomicLong al = BooleanConversions.toAtomicLong(Boolean.TRUE, null);
        assertEquals(1L, al.get());
    }

    @Test
    public void testToAtomicBooleanTrue() {
        AtomicBoolean ab = BooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertTrue(ab.get());
    }

    @Test
    public void testToLongTrue() {
        assertEquals(Long.valueOf(1L), BooleanConversions.toLong(Boolean.TRUE, null));
    }

    @Test
    public void testToBigDecimalTrue() {
        assertEquals(BigDecimal.ONE, BooleanConversions.toBigDecimal(Boolean.TRUE, null));
    }

    @Test
    public void testToBigIntegerTrue() {
        assertEquals(BigInteger.ONE, BooleanConversions.toBigInteger(Boolean.TRUE, null));
    }

    @Test
    public void testToFloatTrue() {
        assertEquals(Float.valueOf(1.0f), BooleanConversions.toFloat(Boolean.TRUE, null));
    }

    @Test
    public void testToDoubleTrue() {
        assertEquals(Double.valueOf(1.0d), BooleanConversions.toDouble(Boolean.TRUE, null));
    }

    @Test
    public void testToCharacterTrue() {
        Converter conv = converterWithChars('Y', 'N');
        char c = BooleanConversions.toCharacter(Boolean.TRUE, conv);
        assertThat(c, is('Y'));
    }

    /* -------------------------------------------------------------------- */
    /* Basic functional tests – false value                                 */
    /* -------------------------------------------------------------------- */
    @Test
    public void testToByteFalse() {
        assertEquals(Byte.valueOf((byte)0), BooleanConversions.toByte(Boolean.FALSE, null));
    }

    @Test
    public void testToShortFalse() {
        assertEquals(Short.valueOf((short)0), BooleanConversions.toShort(Boolean.FALSE, null));
    }

    @Test
    public void testToIntFalse() {
        assertEquals(Integer.valueOf(0), BooleanConversions.toInt(Boolean.FALSE, null));
    }

    @Test
    public void testToAtomicIntegerFalse() {
        AtomicInteger ai = BooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertEquals(0, ai.get());
    }

    @Test
    public void testToAtomicLongFalse() {
        AtomicLong al = BooleanConversions.toAtomicLong(Boolean.FALSE, null);
        assertEquals(0L, al.get());
    }

    @Test
    public void testToAtomicBooleanFalse() {
        AtomicBoolean ab = BooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertFalse(ab.get());
    }

    @Test
    public void testToLongFalse() {
        assertEquals(Long.valueOf(0L), BooleanConversions.toLong(Boolean.FALSE, null));
    }

    @Test
    public void testToBigDecimalFalse() {
        assertEquals(BigDecimal.ZERO, BooleanConversions.toBigDecimal(Boolean.FALSE, null));
    }

    @Test
    public void testToBigIntegerFalse() {
        assertEquals(BigInteger.ZERO, BooleanConversions.toBigInteger(Boolean.FALSE, null));
    }

    @Test
    public void testToFloatFalse() {
        assertEquals(Float.valueOf(0.0f), BooleanConversions.toFloat(Boolean.FALSE, null));
    }

    @Test
    public void testToDoubleFalse() {
        assertEquals(Double.valueOf(0.0d), BooleanConversions.toDouble(Boolean.FALSE, null));
    }

    @Test
    public void testToCharacterFalse() {
        Converter conv = converterWithChars('Y', 'N');
        char c = BooleanConversions.toCharacter(Boolean.FALSE, conv);
        assertThat(c, is('N'));
    }

    /* -------------------------------------------------------------------- */
    /* Edge‑case tests – null source object                                 */
    /* -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToByte_NullSource() {
        BooleanConversions.toByte(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToShort_NullSource() {
        BooleanConversions.toShort(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToInt_NullSource() {
        BooleanConversions.toInt(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicInteger_NullSource() {
        BooleanConversions.toAtomicInteger(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullSource() {
        BooleanConversions.toAtomicLong(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBoolean_NullSource() {
        BooleanConversions.toAtomicBoolean(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullSource() {
        BooleanConversions.toLong(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullSource() {
        BooleanConversions.toBigDecimal(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullSource() {
        BooleanConversions.toBigInteger(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToFloat_NullSource() {
        BooleanConversions.toFloat(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullSource() {
        BooleanConversions.toDouble(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacter_NullSource() {
        Converter conv = converterWithChars('T', 'F');
        BooleanConversions.toCharacter(null, conv);
    }

    /* -------------------------------------------------------------------- */
    /* Edge‑case tests – source is not a Boolean                             */
    /* -------------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testToByte_NonBooleanSource() {
        BooleanConversions.toByte(Integer.valueOf(5), null);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacter_NonBooleanSource() {
        Converter conv = converterWithChars('T', 'F');
        BooleanConversions.toCharacter("notABool", conv);
    }

    /* -------------------------------------------------------------------- */
    /* Edge‑case test – converter is null for toCharacter()                */
    /* -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToCharacter_NullConverter() {
        BooleanConversions.toCharacter(Boolean.TRUE, null);
    }

    /* -------------------------------------------------------------------- */
    /* Verify that custom true/false characters are honoured               */
    /* -------------------------------------------------------------------- */
    @Test
    public void testToCharacter_CustomChars() {
        char trueChar = '✓';
        char falseChar = '✗';
        Converter conv = converterWithChars(trueChar, falseChar);

        assertThat(BooleanConversions.toCharacter(Boolean.TRUE, conv), is(trueChar));
        assertThat(BooleanConversions.toCharacter(Boolean.FALSE, conv), is(falseChar));
    }
}
