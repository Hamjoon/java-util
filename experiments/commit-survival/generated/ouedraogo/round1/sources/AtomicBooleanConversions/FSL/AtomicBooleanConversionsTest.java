package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Comprehensive unit tests for {@link AtomicBooleanConversions}.
 * Each conversion method is exercised with both {@code true} and {@code false}
 * {@link AtomicBoolean} values, and edge‑case behaviour (e.g. {@code null} input)
 * is verified.
 */
public class AtomicBooleanConversionsTest {

    /** Helper to build a {@link Converter} whose {@link ConverterOptions} return
     * the supplied true/false characters. */
    private static Converter buildConverter(char trueChar, char falseChar) {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.trueChar()).thenReturn(trueChar);
        Mockito.when(options.falseChar()).thenReturn(falseChar);
        return new Converter(options);
    }

    private static final Converter DEFAULT_CONVERTER = buildConverter('Y', 'N');

    @Test
    public void testToByte_trueAndFalse() {
        AtomicBoolean trueB = new AtomicBoolean(true);
        AtomicBoolean falseB = new AtomicBoolean(false);

        assertEquals(Byte.valueOf((byte)1), AtomicBooleanConversions.toByte(trueB, DEFAULT_CONVERTER));
        assertEquals(Byte.valueOf((byte)0), AtomicBooleanConversions.toByte(falseB, DEFAULT_CONVERTER));
    }

    @Test
    public void testToShort_trueAndFalse() {
        AtomicBoolean trueB = new AtomicBoolean(true);
        AtomicBoolean falseB = new AtomicBoolean(false);

        assertEquals(Short.valueOf((short)1), AtomicBooleanConversions.toShort(trueB, DEFAULT_CONVERTER));
        assertEquals(Short.valueOf((short)0), AtomicBooleanConversions.toShort(falseB, DEFAULT_CONVERTER));
    }

    @Test
    public void testToInt_trueAndFalse() {
        AtomicBoolean trueB = new AtomicBoolean(true);
        AtomicBoolean falseB = new AtomicBoolean(false);

        assertEquals(Integer.valueOf(1), AtomicBooleanConversions.toInt(trueB, DEFAULT_CONVERTER));
        assertEquals(Integer.valueOf(0), AtomicBooleanConversions.toInt(falseB, DEFAULT_CONVERTER));
    }

    @Test
    public void testToLong_trueAndFalse() {
        AtomicBoolean trueB = new AtomicBoolean(true);
        AtomicBoolean falseB = new AtomicBoolean(false);

        assertEquals(Long.valueOf(1L), AtomicBooleanConversions.toLong(trueB, DEFAULT_CONVERTER));
        assertEquals(Long.valueOf(0L), AtomicBooleanConversions.toLong(falseB, DEFAULT_CONVERTER));
    }

    @Test
    public void testToFloat_trueAndFalse() {
        AtomicBoolean trueB = new AtomicBoolean(true);
        AtomicBoolean falseB = new AtomicBoolean(false);

        assertEquals(Float.valueOf(1.0f), AtomicBooleanConversions.toFloat(trueB, DEFAULT_CONVERTER));
        assertEquals(Float.valueOf(0.0f), AtomicBooleanConversions.toFloat(falseB, DEFAULT_CONVERTER));
    }

    @Test
    public void testToDouble_trueAndFalse() {
        AtomicBoolean trueB = new AtomicBoolean(true);
        AtomicBoolean falseB = new AtomicBoolean(false);

        assertEquals(Double.valueOf(1.0d), AtomicBooleanConversions.toDouble(trueB, DEFAULT_CONVERTER));
        assertEquals(Double.valueOf(0.0d), AtomicBooleanConversions.toDouble(falseB, DEFAULT_CONVERTER));
    }

    @Test
    public void testToBoolean_trueAndFalse() {
        AtomicBoolean trueB = new AtomicBoolean(true);
        AtomicBoolean falseB = new AtomicBoolean(false);

        assertTrue(AtomicBooleanConversions.toBoolean(trueB, DEFAULT_CONVERTER));
        assertFalse(AtomicBooleanConversions.toBoolean(falseB, DEFAULT_CONVERTER));
    }

    @Test
    public void testToAtomicBoolean_createsNewInstance() {
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(source, DEFAULT_CONVERTER);

        // Must be equal in value but not the same reference
        assertNotSame(source, result);
        assertEquals(source.get(), result.get());

        // Changing source must not affect result
        source.set(false);
        assertTrue(result.get());
    }

    @Test
    public void testToAtomicInteger_trueAndFalse() {
        AtomicBoolean trueB = new AtomicBoolean(true);
        AtomicBoolean falseB = new AtomicBoolean(false);

        assertEquals(1, AtomicBooleanConversions.toAtomicInteger(trueB, DEFAULT_CONVERTER).get());
        assertEquals(0, AtomicBooleanConversions.toAtomicInteger(falseB, DEFAULT_CONVERTER).get());
    }

    @Test
    public void testToAtomicLong_trueAndFalse() {
        AtomicBoolean trueB = new AtomicBoolean(true);
        AtomicBoolean falseB = new AtomicBoolean(false);

        assertEquals(1L, AtomicBooleanConversions.toAtomicLong(trueB, DEFAULT_CONVERTER).get());
        assertEquals(0L, AtomicBooleanConversions.toAtomicLong(falseB, DEFAULT_CONVERTER).get());
    }

    @Test
    public void testToCharacter_respectsConverterOptions() {
        Converter customConverter = buildConverter('T', 'F');

        AtomicBoolean trueB = new AtomicBoolean(true);
        AtomicBoolean falseB = new AtomicBoolean(false);

        assertEquals(Character.valueOf('T'), AtomicBooleanConversions.toCharacter(trueB, customConverter));
        assertEquals(Character.valueOf('F'), AtomicBooleanConversions.toCharacter(falseB, customConverter));
    }

    @Test
    public void testToBigDecimal_trueAndFalse() {
        AtomicBoolean trueB = new AtomicBoolean(true);
        AtomicBoolean falseB = new AtomicBoolean(false);

        assertEquals(java.math.BigDecimal.ONE, AtomicBooleanConversions.toBigDecimal(trueB, DEFAULT_CONVERTER));
        assertEquals(java.math.BigDecimal.ZERO, AtomicBooleanConversions.toBigDecimal(falseB, DEFAULT_CONVERTER));
    }

    @Test
    public void testToBigInteger_trueAndFalse() {
        AtomicBoolean trueB = new AtomicBoolean(true);
        AtomicBoolean falseB = new AtomicBoolean(false);

        assertEquals(java.math.BigInteger.ONE, AtomicBooleanConversions.toBigInteger(trueB, DEFAULT_CONVERTER));
        assertEquals(java.math.BigInteger.ZERO, AtomicBooleanConversions.toBigInteger(falseB, DEFAULT_CONVERTER));
    }

    // -----------------------------------------------------------------
    // Negative tests – ensure the implementation fails fast on illegal input
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToByte_nullInput() {
        AtomicBooleanConversions.toByte(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToShort_nullInput() {
        AtomicBooleanConversions.toShort(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToInt_nullInput() {
        AtomicBooleanConversions.toInt(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_nullInput() {
        AtomicBooleanConversions.toLong(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToFloat_nullInput() {
        AtomicBooleanConversions.toFloat(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_nullInput() {
        AtomicBooleanConversions.toDouble(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToBoolean_nullInput() {
        AtomicBooleanConversions.toBoolean(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBoolean_nullInput() {
        AtomicBooleanConversions.toAtomicBoolean(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicInteger_nullInput() {
        AtomicBooleanConversions.toAtomicInteger(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_nullInput() {
        AtomicBooleanConversions.toAtomicLong(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacter_nullInput() {
        AtomicBooleanConversions.toCharacter(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_nullInput() {
        AtomicBooleanConversions.toBigDecimal(null, DEFAULT_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_nullInput() {
        AtomicBooleanConversions.toBigInteger(null, DEFAULT_CONVERTER);
    }
}
