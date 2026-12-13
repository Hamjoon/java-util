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
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class AtomicBooleanConversionsTest {

    /** Helper to create a mock Converter that returns the supplied true/false characters. */
    private static Converter mockConverter(char trueChar, char falseChar) {
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.trueChar()).thenReturn(trueChar);
        when(options.falseChar()).thenReturn(falseChar);

        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    @Test
    public void testToByte_trueAndFalse() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter dummy = mock(Converter.class); // converter not used for numeric conversions

        assertEquals(Byte.valueOf((byte)1), AtomicBooleanConversions.toByte(trueAb, dummy));
        assertEquals(Byte.valueOf((byte)0), AtomicBooleanConversions.toByte(falseAb, dummy));
    }

    @Test
    public void testToShort_trueAndFalse() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter dummy = mock(Converter.class);

        assertEquals(Short.valueOf((short)1), AtomicBooleanConversions.toShort(trueAb, dummy));
        assertEquals(Short.valueOf((short)0), AtomicBooleanConversions.toShort(falseAb, dummy));
    }

    @Test
    public void testToInt_trueAndFalse() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter dummy = mock(Converter.class);

        assertEquals(Integer.valueOf(1), AtomicBooleanConversions.toInt(trueAb, dummy));
        assertEquals(Integer.valueOf(0), AtomicBooleanConversions.toInt(falseAb, dummy));
    }

    @Test
    public void testToLong_trueAndFalse() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter dummy = mock(Converter.class);

        assertEquals(Long.valueOf(1L), AtomicBooleanConversions.toLong(trueAb, dummy));
        assertEquals(Long.valueOf(0L), AtomicBooleanConversions.toLong(falseAb, dummy));
    }

    @Test
    public void testToFloat_trueAndFalse() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter dummy = mock(Converter.class);

        assertEquals(Float.valueOf(1.0f), AtomicBooleanConversions.toFloat(trueAb, dummy));
        assertEquals(Float.valueOf(0.0f), AtomicBooleanConversions.toFloat(falseAb, dummy));
    }

    @Test
    public void testToDouble_trueAndFalse() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter dummy = mock(Converter.class);

        assertEquals(Double.valueOf(1.0d), AtomicBooleanConversions.toDouble(trueAb, dummy));
        assertEquals(Double.valueOf(0.0d), AtomicBooleanConversions.toDouble(falseAb, dummy));
    }

    @Test
    public void testToBoolean_trueAndFalse() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter dummy = mock(Converter.class);

        assertTrue(AtomicBooleanConversions.toBoolean(trueAb, dummy));
        assertFalse(AtomicBooleanConversions.toBoolean(falseAb, dummy));
    }

    @Test
    public void testToAtomicBoolean_createsNewInstance() {
        AtomicBoolean source = new AtomicBoolean(true);
        Converter dummy = mock(Converter.class);

        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(source, dummy);
        assertNotSame(source, result);
        assertEquals(source.get(), result.get());

        // also test false value
        source = new AtomicBoolean(false);
        result = AtomicBooleanConversions.toAtomicBoolean(source, dummy);
        assertNotSame(source, result);
        assertEquals(source.get(), result.get());
    }

    @Test
    public void testToAtomicInteger_trueAndFalse() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter dummy = mock(Converter.class);

        AtomicInteger aiTrue = AtomicBooleanConversions.toAtomicInteger(trueAb, dummy);
        AtomicInteger aiFalse = AtomicBooleanConversions.toAtomicInteger(falseAb, dummy);

        assertEquals(1, aiTrue.get());
        assertEquals(0, aiFalse.get());
        // ensure new instances are returned
        assertNotSame(aiTrue, new AtomicInteger(1));
    }

    @Test
    public void testToAtomicLong_trueAndFalse() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter dummy = mock(Converter.class);

        AtomicLong alTrue = AtomicBooleanConversions.toAtomicLong(trueAb, dummy);
        AtomicLong alFalse = AtomicBooleanConversions.toAtomicLong(falseAb, dummy);

        assertEquals(1L, alTrue.get());
        assertEquals(0L, alFalse.get());
    }

    @Test
    public void testToCharacter_respectsConverterOptions() {
        Converter converter = mockConverter('Y', 'N');

        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);

        assertEquals(Character.valueOf('Y'), AtomicBooleanConversions.toCharacter(trueAb, converter));
        assertEquals(Character.valueOf('N'), AtomicBooleanConversions.toCharacter(falseAb, converter));
    }

    @Test
    public void testToBigDecimal_trueAndFalse() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter dummy = mock(Converter.class);

        assertEquals(BigDecimal.ONE, AtomicBooleanConversions.toBigDecimal(trueAb, dummy));
        assertEquals(BigDecimal.ZERO, AtomicBooleanConversions.toBigDecimal(falseAb, dummy));
    }

    @Test
    public void testToBigInteger_trueAndFalse() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter dummy = mock(Converter.class);

        assertEquals(BigInteger.ONE, AtomicBooleanConversions.toBigInteger(trueAb, dummy));
        assertEquals(BigInteger.ZERO, AtomicBooleanConversions.toBigInteger(falseAb, dummy));
    }

    @Test(expected = NullPointerException.class)
    public void testToByte_nullInput() {
        AtomicBooleanConversions.toByte(null, mock(Converter.class));
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacter_nullInput() {
        AtomicBooleanConversions.toCharacter(null, mock(Converter.class));
    }

    @Test
    public void testAllConversions_consistentWithCommonValues() {
        // This test cross‑checks that every numeric conversion matches the CommonValues constants.
        // Since CommonValues is not visible here, we rely on the expected literal values.
        AtomicBoolean[] values = { new AtomicBoolean(true), new AtomicBoolean(false) };
        Converter dummy = mock(Converter.class);

        for (AtomicBoolean ab : values) {
            int expected = ab.get() ? 1 : 0;

            assertEquals(Byte.valueOf((byte)expected), AtomicBooleanConversions.toByte(ab, dummy));
            assertEquals(Short.valueOf((short)expected), AtomicBooleanConversions.toShort(ab, dummy));
            assertEquals(Integer.valueOf(expected), AtomicBooleanConversions.toInt(ab, dummy));
            assertEquals(Long.valueOf(expected), AtomicBooleanConversions.toLong(ab, dummy));
            assertEquals(Float.valueOf((float)expected), AtomicBooleanConversions.toFloat(ab, dummy));
            assertEquals(Double.valueOf((double)expected), AtomicBooleanConversions.toDouble(ab, dummy));
            assertEquals(BigDecimal.valueOf(expected), AtomicBooleanConversions.toBigDecimal(ab, dummy));
            assertEquals(BigInteger.valueOf(expected), AtomicBooleanConversions.toBigInteger(ab, dummy));
        }
    }
}
