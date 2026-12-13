package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Unit tests for {@link BooleanConversions}. All static conversion methods are exercised for
 * both {@code true} and {@code false} Boolean values, as well as a few error‑handling
 * scenarios (e.g., {@code null} input).
 *
 * The {@link Converter} and {@link ConverterOptions} classes are part of the public API.
 * A real {@code Converter} instance is created using a default {@code ConverterOptions}
 * object – no mocking is performed, fulfilling the requirement to use concrete
 * implementations only.
 */
public class BooleanConversionsTest {

    /** Helper that creates a {@link Converter} with default options. */
    private static Converter defaultConverter() {
        ConverterOptions options = new ConverterOptions(); // assumes a public no‑arg ctor
        return new Converter(options);
    }

    // ----------------------------------------------------------------------
    //   Boolean → primitive wrapper types
    // ----------------------------------------------------------------------
    @Test
    public void testToByte() {
        Converter conv = defaultConverter();
        assertEquals(Byte.valueOf((byte)1), BooleanConversions.toByte(Boolean.TRUE, conv));
        assertEquals(Byte.valueOf((byte)0), BooleanConversions.toByte(Boolean.FALSE, conv));
    }

    @Test
    public void testToShort() {
        Converter conv = defaultConverter();
        assertEquals(Short.valueOf((short)1), BooleanConversions.toShort(Boolean.TRUE, conv));
        assertEquals(Short.valueOf((short)0), BooleanConversions.toShort(Boolean.FALSE, conv));
    }

    @Test
    public void testToInt() {
        Converter conv = defaultConverter();
        assertEquals(Integer.valueOf(1), BooleanConversions.toInt(Boolean.TRUE, conv));
        assertEquals(Integer.valueOf(0), BooleanConversions.toInt(Boolean.FALSE, conv));
    }

    @Test
    public void testToLong() {
        Converter conv = defaultConverter();
        assertEquals(Long.valueOf(1L), BooleanConversions.toLong(Boolean.TRUE, conv));
        assertEquals(Long.valueOf(0L), BooleanConversions.toLong(Boolean.FALSE, conv));
    }

    @Test
    public void testToFloat() {
        Converter conv = defaultConverter();
        assertEquals(Float.valueOf(1.0f), BooleanConversions.toFloat(Boolean.TRUE, conv));
        assertEquals(Float.valueOf(0.0f), BooleanConversions.toFloat(Boolean.FALSE, conv));
    }

    @Test
    public void testToDouble() {
        Converter conv = defaultConverter();
        assertEquals(Double.valueOf(1.0d), BooleanConversions.toDouble(Boolean.TRUE, conv));
        assertEquals(Double.valueOf(0.0d), BooleanConversions.toDouble(Boolean.FALSE, conv));
    }

    // ----------------------------------------------------------------------
    //   Boolean → atomic types
    // ----------------------------------------------------------------------
    @Test
    public void testToAtomicInteger() {
        Converter conv = defaultConverter();
        assertEquals(new AtomicInteger(1), BooleanConversions.toAtomicInteger(Boolean.TRUE, conv));
        assertEquals(new AtomicInteger(0), BooleanConversions.toAtomicInteger(Boolean.FALSE, conv));
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = defaultConverter();
        assertEquals(new AtomicLong(1L), BooleanConversions.toAtomicLong(Boolean.TRUE, conv));
        assertEquals(new AtomicLong(0L), BooleanConversions.toAtomicLong(Boolean.FALSE, conv));
    }

    @Test
    public void testToAtomicBoolean() {
        Converter conv = defaultConverter();
        assertEquals(new AtomicBoolean(true), BooleanConversions.toAtomicBoolean(Boolean.TRUE, conv));
        assertEquals(new AtomicBoolean(false), BooleanConversions.toAtomicBoolean(Boolean.FALSE, conv));
    }

    // ----------------------------------------------------------------------
    //   Boolean → big number types
    // ----------------------------------------------------------------------
    @Test
    public void testToBigDecimal() {
        Converter conv = defaultConverter();
        assertEquals(BigDecimal.ONE, BooleanConversions.toBigDecimal(Boolean.TRUE, conv));
        assertEquals(BigDecimal.ZERO, BooleanConversions.toBigDecimal(Boolean.FALSE, conv));
    }

    @Test
    public void testToBigInteger() {
        Converter conv = defaultConverter();
        assertEquals(BigInteger.ONE, BooleanConversions.toBigInteger(Boolean.TRUE, conv));
        assertEquals(BigInteger.ZERO, BooleanConversions.toBigInteger(Boolean.FALSE, conv));
    }

    // ----------------------------------------------------------------------
    //   Boolean → char (using ConverterOptions)
    // ----------------------------------------------------------------------
    @Test
    public void testToCharacter_usesConverterOptions() {
        ConverterOptions options = new ConverterOptions(); // default true/false chars
        Converter conv = new Converter(options);

        char expectedTrue = options.trueChar();
        char expectedFalse = options.falseChar();

        assertEquals(expectedTrue, BooleanConversions.toCharacter(Boolean.TRUE, conv));
        assertEquals(expectedFalse, BooleanConversions.toCharacter(Boolean.FALSE, conv));
    }

    // ----------------------------------------------------------------------
    //   Defensive tests – null handling
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToByte_NullInput() {
        BooleanConversions.toByte(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToShort_NullInput() {
        BooleanConversions.toShort(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToInt_NullInput() {
        BooleanConversions.toInt(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        BooleanConversions.toLong(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToFloat_NullInput() {
        BooleanConversions.toFloat(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        BooleanConversions.toDouble(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicInteger_NullInput() {
        BooleanConversions.toAtomicInteger(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInput() {
        BooleanConversions.toAtomicLong(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBoolean_NullInput() {
        BooleanConversions.toAtomicBoolean(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        BooleanConversions.toBigDecimal(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        BooleanConversions.toBigInteger(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacter_NullInput() {
        BooleanConversions.toCharacter(null, defaultConverter());
    }
}
