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

    /** Helper to create a Converter with default options. */
    private Converter defaultConverter() {
        // The library provides a public constructor that accepts a ConverterOptions instance.
        // Using the no‑arg constructor of ConverterOptions (if available) gives the default true/false chars.
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
       1. toByte – typical true/false and error scenarios
       ------------------------------------------------- */
    @Test
    public void testToByteTrue() {
        Byte result = BooleanConversions.toByte(Boolean.TRUE, defaultConverter());
        assertEquals(Byte.valueOf((byte)1), result);
    }

    @Test
    public void testToByteFalse() {
        Byte result = BooleanConversions.toByte(Boolean.FALSE, defaultConverter());
        assertEquals(Byte.valueOf((byte)0), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteNull() {
        BooleanConversions.toByte(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToByteWrongType() {
        BooleanConversions.toByte("not a boolean", defaultConverter());
    }

    /* -------------------------------------------------
       2. toShort – typical true/false and error scenarios
       ------------------------------------------------- */
    @Test
    public void testToShortTrue() {
        Short result = BooleanConversions.toShort(Boolean.TRUE, defaultConverter());
        assertEquals(Short.valueOf((short)1), result);
    }

    @Test
    public void testToShortFalse() {
        Short result = BooleanConversions.toShort(Boolean.FALSE, defaultConverter());
        assertEquals(Short.valueOf((short)0), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToShortNull() {
        BooleanConversions.toShort(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToShortWrongType() {
        BooleanConversions.toShort(123, defaultConverter());
    }

    /* -------------------------------------------------
       3. toInt – typical true/false and error scenarios
       ------------------------------------------------- */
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

    @Test(expected = ClassCastException.class)
    public void testToIntWrongType() {
        BooleanConversions.toInt(new Object(), defaultConverter());
    }

    /* -------------------------------------------------
       4. toAtomicInteger – typical true/false and error scenarios
       ------------------------------------------------- */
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

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerWrongType() {
        BooleanConversions.toAtomicInteger(0L, defaultConverter());
    }

    /* -------------------------------------------------
       5. toAtomicLong – typical true/false and error scenarios
       ------------------------------------------------- */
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

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongWrongType() {
        BooleanConversions.toAtomicLong("true", defaultConverter());
    }

    /* -------------------------------------------------
       6. toAtomicBoolean – typical true/false and error scenarios
       ------------------------------------------------- */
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

    @Test(expected = ClassCastException.class)
    public void testToAtomicBooleanWrongType() {
        BooleanConversions.toAtomicBoolean(1, defaultConverter());
    }

    /* -------------------------------------------------
       7. toLong – typical true/false and error scenarios
       ------------------------------------------------- */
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

    @Test(expected = ClassCastException.class)
    public void testToLongWrongType() {
        BooleanConversions.toLong(new Object(), defaultConverter());
    }

    /* -------------------------------------------------
       8. toBigDecimal – typical true/false and error scenarios
       ------------------------------------------------- */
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

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalWrongType() {
        BooleanConversions.toBigDecimal(42, defaultConverter());
    }

    /* -------------------------------------------------
       9. toBigInteger – typical true/false and error scenarios
       ------------------------------------------------- */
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

    @Test(expected = ClassCastException.class)
    public void testToBigIntegerWrongType() {
        BooleanConversions.toBigInteger("false", defaultConverter());
    }

    /* -------------------------------------------------
       10. toFloat – typical true/false and error scenarios
       ------------------------------------------------- */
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

    @Test(expected = ClassCastException.class)
    public void testToFloatWrongType() {
        BooleanConversions.toFloat(3.14, defaultConverter());
    }

    /* -------------------------------------------------
       11. toDouble – typical true/false and error scenarios
       ------------------------------------------------- */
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

    @Test(expected = ClassCastException.class)
    public void testToDoubleWrongType() {
        BooleanConversions.toDouble(new Object(), defaultConverter());
    }

    /* -------------------------------------------------
       12. toCharacter – typical true/false, custom options, and error scenarios
       ------------------------------------------------- */
    @Test
    public void testToCharacterTrueDefaultOptions() {
        // Default ConverterOptions defines trueChar() as 'T' and falseChar() as 'F'
        char c = BooleanConversions.toCharacter(Boolean.TRUE, defaultConverter());
        assertEquals('T', c);
    }

    @Test
    public void testToCharacterFalseDefaultOptions() {
        char c = BooleanConversions.toCharacter(Boolean.FALSE, defaultConverter());
        assertEquals('F', c);
    }

    @Test
    public void testToCharacterCustomOptions() {
        // Create a ConverterOptions instance with custom true/false characters.
        ConverterOptions custom = new ConverterOptions() {
            @Override public char trueChar() { return 'Y'; }
            @Override public char falseChar() { return 'N'; }
        };
        Converter customConverter = new Converter(custom);
        assertEquals('Y', BooleanConversions.toCharacter(Boolean.TRUE, customConverter));
        assertEquals('N', BooleanConversions.toCharacter(Boolean.FALSE, customConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacterNull() {
        BooleanConversions.toCharacter(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacterWrongType() {
        BooleanConversions.toCharacter(123, defaultConverter());
    }
}
