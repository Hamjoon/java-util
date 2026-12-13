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

    /* ----------------------------------------------------------------------
     * Helper – creates a minimal Converter instance.  The real Converter class
     * requires a ConverterOptions object; we use the default constructor
     * (the library provides one) which supplies sensible true/false chars.
     * ---------------------------------------------------------------------- */
    private Converter createDefaultConverter() {
        // Assuming ConverterOptions has a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     * 1.  List of public (and package‑private) methods to be tested
     * ---------------------------------------------------------------------- */
    // package‑private static methods (tested via reflection from the same package)
    //   Byte            toByte(Object, Converter)
    //   Short           toShort(Object, Converter)
    //   Integer         toInt(Object, Converter)
    //   Long            toLong(Object, Converter)
    //   Float           toFloat(Object, Converter)
    //   Double          toDouble(Object, Converter)
    //   boolean         toBoolean(Object, Converter)
    //   AtomicBoolean   toAtomicBoolean(Object, Converter)
    //   AtomicInteger   toAtomicInteger(Object, Converter)
    //   AtomicLong      toAtomicLong(Object, Converter)
    //   Character       toCharacter(Object, Converter)
    //   BigDecimal      toBigDecimal(Object, Converter)
    // public static
    //   BigInteger      toBigInteger(Object, Converter)

    /* ----------------------------------------------------------------------
     * 2.  Basic functional tests – true and false values for each conversion
     * ---------------------------------------------------------------------- */
    @Test
    public void testToByte_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        Byte result = AtomicBooleanConversions.toByte(from, createDefaultConverter());
        assertEquals(Byte.valueOf((byte) 1), result);
    }

    @Test
    public void testToByte_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        Byte result = AtomicBooleanConversions.toByte(from, createDefaultConverter());
        assertEquals(Byte.valueOf((byte) 0), result);
    }

    @Test
    public void testToShort_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        Short result = AtomicBooleanConversions.toShort(from, createDefaultConverter());
        assertEquals(Short.valueOf((short) 1), result);
    }

    @Test
    public void testToShort_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        Short result = AtomicBooleanConversions.toShort(from, createDefaultConverter());
        assertEquals(Short.valueOf((short) 0), result);
    }

    @Test
    public void testToInt_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        Integer result = AtomicBooleanConversions.toInt(from, createDefaultConverter());
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testToInt_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        Integer result = AtomicBooleanConversions.toInt(from, createDefaultConverter());
        assertEquals(Integer.valueOf(0), result);
    }

    @Test
    public void testToLong_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        Long result = AtomicBooleanConversions.toLong(from, createDefaultConverter());
        assertEquals(Long.valueOf(1L), result);
    }

    @Test
    public void testToLong_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        Long result = AtomicBooleanConversions.toLong(from, createDefaultConverter());
        assertEquals(Long.valueOf(0L), result);
    }

    @Test
    public void testToFloat_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        Float result = AtomicBooleanConversions.toFloat(from, createDefaultConverter());
        assertEquals(Float.valueOf(1.0f), result);
    }

    @Test
    public void testToFloat_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        Float result = AtomicBooleanConversions.toFloat(from, createDefaultConverter());
        assertEquals(Float.valueOf(0.0f), result);
    }

    @Test
    public void testToDouble_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        Double result = AtomicBooleanConversions.toDouble(from, createDefaultConverter());
        assertEquals(Double.valueOf(1.0d), result);
    }

    @Test
    public void testToDouble_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        Double result = AtomicBooleanConversions.toDouble(from, createDefaultConverter());
        assertEquals(Double.valueOf(0.0d), result);
    }

    @Test
    public void testToBoolean_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        boolean result = AtomicBooleanConversions.toBoolean(from, createDefaultConverter());
        assertTrue(result);
    }

    @Test
    public void testToBoolean_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        boolean result = AtomicBooleanConversions.toBoolean(from, createDefaultConverter());
        assertFalse(result);
    }

    @Test
    public void testToAtomicBoolean_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(from, createDefaultConverter());
        assertNotSame(from, result); // must be a new instance
        assertTrue(result.get());
    }

    @Test
    public void testToAtomicBoolean_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(from, createDefaultConverter());
        assertNotSame(from, result);
        assertFalse(result.get());
    }

    @Test
    public void testToAtomicInteger_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(from, createDefaultConverter());
        assertEquals(1, result.get());
    }

    @Test
    public void testToAtomicInteger_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(from, createDefaultConverter());
        assertEquals(0, result.get());
    }

    @Test
    public void testToAtomicLong_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(from, createDefaultConverter());
        assertEquals(1L, result.get());
    }

    @Test
    public void testToAtomicLong_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(from, createDefaultConverter());
        assertEquals(0L, result.get());
    }

    @Test
    public void testToCharacter_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        Converter converter = createDefaultConverter();
        char expected = converter.getOptions().trueChar();
        char result = AtomicBooleanConversions.toCharacter(from, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToCharacter_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        Converter converter = createDefaultConverter();
        char expected = converter.getOptions().falseChar();
        char result = AtomicBooleanConversions.toCharacter(from, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToBigDecimal_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(from, createDefaultConverter());
        assertEquals(BigDecimal.ONE, result);
    }

    @Test
    public void testToBigDecimal_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(from, createDefaultConverter());
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    public void testToBigInteger_true() {
        AtomicBoolean from = new AtomicBoolean(true);
        BigInteger result = AtomicBooleanConversions.toBigInteger(from, createDefaultConverter());
        assertEquals(BigInteger.ONE, result);
    }

    @Test
    public void testToBigInteger_false() {
        AtomicBoolean from = new AtomicBoolean(false);
        BigInteger result = AtomicBooleanConversions.toBigInteger(from, createDefaultConverter());
        assertEquals(BigInteger.ZERO, result);
    }

    /* ----------------------------------------------------------------------
     * 3.  Edge‑case / exception tests
     *
     *   a) Passing null as the source object – should throw NullPointerException
     *   b) Passing an object of the wrong type – should throw ClassCastException
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToByte_nullSource() {
        AtomicBooleanConversions.toByte(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToByte_wrongType() {
        AtomicBooleanConversions.toByte("not an AtomicBoolean", createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToShort_nullSource() {
        AtomicBooleanConversions.toShort(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToShort_wrongType() {
        AtomicBooleanConversions.toShort(123, createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToInt_nullSource() {
        AtomicBooleanConversions.toInt(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToInt_wrongType() {
        AtomicBooleanConversions.toInt(Boolean.TRUE, createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_nullSource() {
        AtomicBooleanConversions.toLong(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_wrongType() {
        AtomicBooleanConversions.toLong(new Object(), createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToFloat_nullSource() {
        AtomicBooleanConversions.toFloat(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToFloat_wrongType() {
        AtomicBooleanConversions.toFloat(new AtomicInteger(1), createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_nullSource() {
        AtomicBooleanConversions.toDouble(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToDouble_wrongType() {
        AtomicBooleanConversions.toDouble(Boolean.FALSE, createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBoolean_nullSource() {
        AtomicBooleanConversions.toBoolean(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToBoolean_wrongType() {
        AtomicBooleanConversions.toBoolean(42, createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBoolean_nullSource() {
        AtomicBooleanConversions.toAtomicBoolean(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicBoolean_wrongType() {
        AtomicBooleanConversions.toAtomicBoolean(new AtomicInteger(0), createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicInteger_nullSource() {
        AtomicBooleanConversions.toAtomicInteger(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicInteger_wrongType() {
        AtomicBooleanConversions.toAtomicInteger("true", createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_nullSource() {
        AtomicBooleanConversions.toAtomicLong(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLong_wrongType() {
        AtomicBooleanConversions.toAtomicLong(Boolean.TRUE, createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacter_nullSource() {
        AtomicBooleanConversions.toCharacter(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacter_wrongType() {
        AtomicBooleanConversions.toCharacter(new AtomicInteger(1), createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_nullSource() {
        AtomicBooleanConversions.toBigDecimal(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimal_wrongType() {
        AtomicBooleanConversions.toBigDecimal(3.14, createDefaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_nullSource() {
        AtomicBooleanConversions.toBigInteger(null, createDefaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToBigInteger_wrongType() {
        AtomicBooleanConversions.toBigInteger(new Object(), createDefaultConverter());
    }
}
