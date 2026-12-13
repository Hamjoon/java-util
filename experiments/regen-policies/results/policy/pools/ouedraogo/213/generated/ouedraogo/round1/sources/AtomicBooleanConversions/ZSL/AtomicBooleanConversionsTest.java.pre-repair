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

    /**
     * Helper that creates a Converter with default options.
     * The concrete implementation of ConverterOptions is not part of the public test contract,
     * but the library provides a public no‑arg constructor (or a suitable static factory) in the
     * real source. If that ever changes the test can be updated without touching the conversion
     * logic itself.
     */
    private Converter createConverter() {
        // Assuming ConverterOptions has a public no‑arg constructor.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void testToByte_trueAndFalse() {
        Converter converter = createConverter();

        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        Byte resultTrue = AtomicBooleanConversions.toByte(trueBool, converter);
        Byte resultFalse = AtomicBooleanConversions.toByte(falseBool, converter);

        assertEquals(Byte.valueOf((byte)1), resultTrue);
        assertEquals(Byte.valueOf((byte)0), resultFalse);
    }

    @Test
    public void testToShort_trueAndFalse() {
        Converter converter = createConverter();

        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        Short resultTrue = AtomicBooleanConversions.toShort(trueBool, converter);
        Short resultFalse = AtomicBooleanConversions.toShort(falseBool, converter);

        assertEquals(Short.valueOf((short)1), resultTrue);
        assertEquals(Short.valueOf((short)0), resultFalse);
    }

    @Test
    public void testToInt_trueAndFalse() {
        Converter converter = createConverter();

        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        Integer resultTrue = AtomicBooleanConversions.toInt(trueBool, converter);
        Integer resultFalse = AtomicBooleanConversions.toInt(falseBool, converter);

        assertEquals(Integer.valueOf(1), resultTrue);
        assertEquals(Integer.valueOf(0), resultFalse);
    }

    @Test
    public void testToLong_trueAndFalse() {
        Converter converter = createConverter();

        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        Long resultTrue = AtomicBooleanConversions.toLong(trueBool, converter);
        Long resultFalse = AtomicBooleanConversions.toLong(falseBool, converter);

        assertEquals(Long.valueOf(1L), resultTrue);
        assertEquals(Long.valueOf(0L), resultFalse);
    }

    @Test
    public void testToFloat_trueAndFalse() {
        Converter converter = createConverter();

        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        Float resultTrue = AtomicBooleanConversions.toFloat(trueBool, converter);
        Float resultFalse = AtomicBooleanConversions.toFloat(falseBool, converter);

        assertEquals(Float.valueOf(1.0f), resultTrue);
        assertEquals(Float.valueOf(0.0f), resultFalse);
    }

    @Test
    public void testToDouble_trueAndFalse() {
        Converter converter = createConverter();

        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        Double resultTrue = AtomicBooleanConversions.toDouble(trueBool, converter);
        Double resultFalse = AtomicBooleanConversions.toDouble(falseBool, converter);

        assertEquals(Double.valueOf(1.0d), resultTrue);
        assertEquals(Double.valueOf(0.0d), resultFalse);
    }

    @Test
    public void testToBoolean_trueAndFalse() {
        Converter converter = createConverter();

        assertTrue(AtomicBooleanConversions.toBoolean(new AtomicBoolean(true), converter));
        assertFalse(AtomicBooleanConversions.toBoolean(new AtomicBoolean(false), converter));
    }

    @Test
    public void testToAtomicBoolean_newInstance() {
        Converter converter = createConverter();

        AtomicBoolean source = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(source, converter);

        // Must have the same logical value
        assertEquals(true, result.get());
        // Must be a different object (not the same reference)
        assertNotSame(source, result);
    }

    @Test
    public void testToAtomicInteger_trueAndFalse() {
        Converter converter = createConverter();

        AtomicInteger resultTrue = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(true), converter);
        AtomicInteger resultFalse = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(false), converter);

        assertEquals(1, resultTrue.get());
        assertEquals(0, resultFalse.get());
    }

    @Test
    public void testToAtomicLong_trueAndFalse() {
        Converter converter = createConverter();

        AtomicLong resultTrue = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(true), converter);
        AtomicLong resultFalse = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(false), converter);

        assertEquals(1L, resultTrue.get());
        assertEquals(0L, resultFalse.get());
    }

    @Test
    public void testToCharacter_trueAndFalse() {
        Converter converter = createConverter();
        ConverterOptions options = converter.getOptions();

        char trueChar = options.trueChar();
        char falseChar = options.falseChar();

        Character resultTrue = AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), converter);
        Character resultFalse = AtomicBooleanConversions.toCharacter(new AtomicBoolean(false), converter);

        assertEquals(trueChar, resultTrue.charValue());
        assertEquals(falseChar, resultFalse.charValue());
    }

    @Test
    public void testToBigDecimal_trueAndFalse() {
        Converter converter = createConverter();

        BigDecimal resultTrue = AtomicBooleanConversions.toBigDecimal(new AtomicBoolean(true), converter);
        BigDecimal resultFalse = AtomicBooleanConversions.toBigDecimal(new AtomicBoolean(false), converter);

        assertEquals(BigDecimal.ONE, resultTrue);
        assertEquals(BigDecimal.ZERO, resultFalse);
    }

    @Test
    public void testToBigInteger_trueAndFalse() {
        Converter converter = createConverter();

        BigInteger resultTrue = AtomicBooleanConversions.toBigInteger(new AtomicBoolean(true), converter);
        BigInteger resultFalse = AtomicBooleanConversions.toBigInteger(new AtomicBoolean(false), converter);

        assertEquals(BigInteger.ONE, resultTrue);
        assertEquals(BigInteger.ZERO, resultFalse);
    }

    @Test(expected = ClassCastException.class)
    public void testConversionWithInvalidSourceThrowsClassCastException() {
        Converter converter = createConverter();

        // Pass a non‑AtomicBoolean object; the internal cast should fail.
        AtomicBooleanConversions.toInt("not an atomic boolean", converter);
    }
}
