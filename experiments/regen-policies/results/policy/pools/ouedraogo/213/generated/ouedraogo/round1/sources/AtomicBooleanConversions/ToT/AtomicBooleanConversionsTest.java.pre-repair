package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicBooleanConversionsTest {

    /** Helper to create a default Converter (options are the library defaults). */
    private static Converter defaultConverter() {
        // The ConverterOptions class in the library has a public no‑arg constructor.
        // If the library provides a different way to obtain a default instance,
        // adjust accordingly.
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     *  Positive (true) and negative (false) value tests
     * ------------------------------------------------- */

    @Test
    public void testToByte() {
        Converter c = defaultConverter();
        assertEquals(CommonValues.BYTE_ONE, AtomicBooleanConversions.toByte(new AtomicBoolean(true), c));
        assertEquals(CommonValues.BYTE_ZERO, AtomicBooleanConversions.toByte(new AtomicBoolean(false), c));
    }

    @Test
    public void testToShort() {
        Converter c = defaultConverter();
        assertEquals(CommonValues.SHORT_ONE, AtomicBooleanConversions.toShort(new AtomicBoolean(true), c));
        assertEquals(CommonValues.SHORT_ZERO, AtomicBooleanConversions.toShort(new AtomicBoolean(false), c));
    }

    @Test
    public void testToInt() {
        Converter c = defaultConverter();
        assertEquals(CommonValues.INTEGER_ONE, AtomicBooleanConversions.toInt(new AtomicBoolean(true), c));
        assertEquals(CommonValues.INTEGER_ZERO, AtomicBooleanConversions.toInt(new AtomicBoolean(false), c));
    }

    @Test
    public void testToLong() {
        Converter c = defaultConverter();
        assertEquals(CommonValues.LONG_ONE, AtomicBooleanConversions.toLong(new AtomicBoolean(true), c));
        assertEquals(CommonValues.LONG_ZERO, AtomicBooleanConversions.toLong(new AtomicBoolean(false), c));
    }

    @Test
    public void testToFloat() {
        Converter c = defaultConverter();
        assertEquals(CommonValues.FLOAT_ONE, AtomicBooleanConversions.toFloat(new AtomicBoolean(true), c));
        assertEquals(CommonValues.FLOAT_ZERO, AtomicBooleanConversions.toFloat(new AtomicBoolean(false), c));
    }

    @Test
    public void testToDouble() {
        Converter c = defaultConverter();
        assertEquals(CommonValues.DOUBLE_ONE, AtomicBooleanConversions.toDouble(new AtomicBoolean(true), c));
        assertEquals(CommonValues.DOUBLE_ZERO, AtomicBooleanConversions.toDouble(new AtomicBoolean(false), c));
    }

    @Test
    public void testToBoolean() {
        Converter c = defaultConverter();
        assertTrue(AtomicBooleanConversions.toBoolean(new AtomicBoolean(true), c));
        assertFalse(AtomicBooleanConversions.toBoolean(new AtomicBoolean(false), c));
    }

    @Test
    public void testToAtomicBoolean() {
        Converter c = defaultConverter();
        AtomicBoolean resultTrue = AtomicBooleanConversions.toAtomicBoolean(new AtomicBoolean(true), c);
        AtomicBoolean resultFalse = AtomicBooleanConversions.toAtomicBoolean(new AtomicBoolean(false), c);

        assertNotSame(new AtomicBoolean(true), resultTrue); // new instance
        assertTrue(resultTrue.get());

        assertNotSame(new AtomicBoolean(false), resultFalse);
        assertFalse(resultFalse.get());
    }

    @Test
    public void testToAtomicInteger() {
        Converter c = defaultConverter();
        AtomicInteger aiTrue = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(true), c);
        AtomicInteger aiFalse = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(false), c);

        assertEquals(1, aiTrue.get());
        assertEquals(0, aiFalse.get());
    }

    @Test
    public void testToAtomicLong() {
        Converter c = defaultConverter();
        AtomicLong alTrue = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(true), c);
        AtomicLong alFalse = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(false), c);

        assertEquals(1L, alTrue.get());
        assertEquals(0L, alFalse.get());
    }

    @Test
    public void testToCharacter() {
        Converter c = defaultConverter();
        ConverterOptions opts = c.getOptions();

        char expectedTrue = opts.trueChar();
        char expectedFalse = opts.falseChar();

        assertEquals(expectedTrue, AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), c));
        assertEquals(expectedFalse, AtomicBooleanConversions.toCharacter(new AtomicBoolean(false), c));
    }

    @Test
    public void testToBigDecimal() {
        Converter c = defaultConverter();
        assertEquals(BigDecimal.ONE, AtomicBooleanConversions.toBigDecimal(new AtomicBoolean(true), c));
        assertEquals(BigDecimal.ZERO, AtomicBooleanConversions.toBigDecimal(new AtomicBoolean(false), c));
    }

    @Test
    public void testToBigInteger() {
        Converter c = defaultConverter();
        assertEquals(BigInteger.ONE, AtomicBooleanConversions.toBigInteger(new AtomicBoolean(true), c));
        assertEquals(BigInteger.ZERO, AtomicBooleanConversions.toBigInteger(new AtomicBoolean(false), c));
    }

    /* -------------------------------------------------
     *  Null and type‑mismatch error handling tests
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToByte_NullFrom() {
        Converter c = defaultConverter();
        AtomicBooleanConversions.toByte(null, c);
    }

    @Test(expected = ClassCastException.class)
    public void testToShort_WrongType() {
        Converter c = defaultConverter();
        // Passing an AtomicInteger instead of AtomicBoolean triggers the cast failure.
        AtomicBooleanConversions.toShort(new AtomicInteger(0), c);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacter_NullConverter() {
        // The method uses converter.getOptions(); a null converter must NPE.
        AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), null);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullFrom() {
        Converter c = defaultConverter();
        AtomicBooleanConversions.toAtomicLong(null, c);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigInteger_WrongType() {
        Converter c = defaultConverter();
        AtomicBooleanConversions.toBigInteger("not an AtomicBoolean", c);
    }
}
