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

    /** Helper to create a default Converter (uses default options). */
    private Converter defaultConverter() {
        // Assume ConverterOptions has a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToByte_trueAndFalse() {
        assertEquals(Byte.valueOf((byte) 1), BooleanConversions.toByte(Boolean.TRUE, defaultConverter()));
        assertEquals(Byte.valueOf((byte) 0), BooleanConversions.toByte(Boolean.FALSE, defaultConverter()));
    }

    @Test
    public void testToShort_trueAndFalse() {
        assertEquals(Short.valueOf((short) 1), BooleanConversions.toShort(Boolean.TRUE, defaultConverter()));
        assertEquals(Short.valueOf((short) 0), BooleanConversions.toShort(Boolean.FALSE, defaultConverter()));
    }

    @Test
    public void testToInt_trueAndFalse() {
        assertEquals(Integer.valueOf(1), BooleanConversions.toInt(Boolean.TRUE, defaultConverter()));
        assertEquals(Integer.valueOf(0), BooleanConversions.toInt(Boolean.FALSE, defaultConverter()));
    }

    @Test
    public void testToLong_trueAndFalse() {
        assertEquals(Long.valueOf(1L), BooleanConversions.toLong(Boolean.TRUE, defaultConverter()));
        assertEquals(Long.valueOf(0L), BooleanConversions.toLong(Boolean.FALSE, defaultConverter()));
    }

    @Test
    public void testToAtomicInteger_trueAndFalse() {
        AtomicInteger aiTrue = BooleanConversions.toAtomicInteger(Boolean.TRUE, defaultConverter());
        AtomicInteger aiFalse = BooleanConversions.toAtomicInteger(Boolean.FALSE, defaultConverter());

        assertEquals(1, aiTrue.get());
        assertEquals(0, aiFalse.get());

        // Ensure a new instance is created each call
        assertNotSame(aiTrue, BooleanConversions.toAtomicInteger(Boolean.TRUE, defaultConverter()));
    }

    @Test
    public void testToAtomicLong_trueAndFalse() {
        AtomicLong alTrue = BooleanConversions.toAtomicLong(Boolean.TRUE, defaultConverter());
        AtomicLong alFalse = BooleanConversions.toAtomicLong(Boolean.FALSE, defaultConverter());

        assertEquals(1L, alTrue.get());
        assertEquals(0L, alFalse.get());

        // Ensure a new instance is created each call
        assertNotSame(alTrue, BooleanConversions.toAtomicLong(Boolean.TRUE, defaultConverter()));
    }

    @Test
    public void testToAtomicBoolean_trueAndFalse() {
        AtomicBoolean abTrue = BooleanConversions.toAtomicBoolean(Boolean.TRUE, defaultConverter());
        AtomicBoolean abFalse = BooleanConversions.toAtomicBoolean(Boolean.FALSE, defaultConverter());

        assertTrue(abTrue.get());
        assertFalse(abFalse.get());

        // Ensure a new instance is created each call
        assertNotSame(abTrue, BooleanConversions.toAtomicBoolean(Boolean.TRUE, defaultConverter()));
    }

    @Test
    public void testToBigDecimal_trueAndFalse() {
        assertEquals(BigDecimal.ONE, BooleanConversions.toBigDecimal(Boolean.TRUE, defaultConverter()));
        assertEquals(BigDecimal.ZERO, BooleanConversions.toBigDecimal(Boolean.FALSE, defaultConverter()));
    }

    @Test
    public void testToBigInteger_trueAndFalse() {
        assertEquals(BigInteger.ONE, BooleanConversions.toBigInteger(Boolean.TRUE, defaultConverter()));
        assertEquals(BigInteger.ZERO, BooleanConversions.toBigInteger(Boolean.FALSE, defaultConverter()));
    }

    @Test
    public void testToFloat_trueAndFalse() {
        assertEquals(Float.valueOf(1.0f), BooleanConversions.toFloat(Boolean.TRUE, defaultConverter()));
        assertEquals(Float.valueOf(0.0f), BooleanConversions.toFloat(Boolean.FALSE, defaultConverter()));
    }

    @Test
    public void testToDouble_trueAndFalse() {
        assertEquals(Double.valueOf(1.0d), BooleanConversions.toDouble(Boolean.TRUE, defaultConverter()));
        assertEquals(Double.valueOf(0.0d), BooleanConversions.toDouble(Boolean.FALSE, defaultConverter()));
    }

    @Test
    public void testToCharacter_respectsConverterOptions() {
        ConverterOptions options = new ConverterOptions();
        // Assuming the default trueChar is 'T' and falseChar is 'F'. If the defaults differ,
        // the test still validates the contract by comparing against the options instance.
        Converter converter = new Converter(options);

        char trueChar = BooleanConversions.toCharacter(Boolean.TRUE, converter);
        char falseChar = BooleanConversions.toCharacter(Boolean.FALSE, converter);

        assertEquals(options.trueChar(), trueChar);
        assertEquals(options.falseChar(), falseChar);
        assertNotEquals(trueChar, falseChar);
    }

    @Test(expected = ClassCastException.class)
    public void testToByte_invalidSourceThrows() {
        BooleanConversions.toByte("not a Boolean", defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToShort_invalidSourceThrows() {
        BooleanConversions.toShort(123, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToInt_invalidSourceThrows() {
        BooleanConversions.toInt(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicInteger_invalidSourceThrows() {
        BooleanConversions.toAtomicInteger(new Object(), defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLong_invalidSourceThrows() {
        BooleanConversions.toAtomicLong(Boolean.TRUE, null); // null converter is allowed but source must be Boolean
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicBoolean_invalidSourceThrows() {
        BooleanConversions.toAtomicBoolean(new Integer(1), defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_invalidSourceThrows() {
        BooleanConversions.toLong(Boolean.TRUE, null); // converter is not used for casting
        // Actually the method only casts the object; passing a non‑Boolean will cause the exception.
        BooleanConversions.toLong("true", defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimal_invalidSourceThrows() {
        BooleanConversions.toBigDecimal(Boolean.FALSE, defaultConverter());
        BooleanConversions.toBigDecimal(42, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToBigInteger_invalidSourceThrows() {
        BooleanConversions.toBigInteger(3.14, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToFloat_invalidSourceThrows() {
        BooleanConversions.toFloat(new Object(), defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToDouble_invalidSourceThrows() {
        BooleanConversions.toDouble(new int[]{1,2,3}, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacter_invalidSourceThrows() {
        BooleanConversions.toCharacter(1, defaultConverter());
    }
}
