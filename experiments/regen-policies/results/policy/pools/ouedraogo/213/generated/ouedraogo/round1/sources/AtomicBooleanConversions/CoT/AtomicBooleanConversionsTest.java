package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class AtomicBooleanConversionsTest {

    // -------------------------------------------------------------------------
    // 1.  List of public methods (extracted from AtomicBooleanConversions)
    // -------------------------------------------------------------------------
    // public static BigInteger toBigInteger(Object from, Converter converter)

    // -------------------------------------------------------------------------
    // Helper objects
    // -------------------------------------------------------------------------
    private final Converter dummyConverter = new Converter(mock(ConverterOptions.class));

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    // -------------------------------------------------------------------------
    // 2.  Basic functionality tests for each conversion method
    // -------------------------------------------------------------------------

    @Test
    public void testToByte_true() {
        AtomicBoolean ab = new AtomicBoolean(true);
        Byte result = AtomicBooleanConversions.toByte(ab, dummyConverter);
        assertEquals(Byte.valueOf((byte)1), result);
    }

    @Test
    public void testToByte_false() {
        AtomicBoolean ab = new AtomicBoolean(false);
        Byte result = AtomicBooleanConversions.toByte(ab, dummyConverter);
        assertEquals(Byte.valueOf((byte)0), result);
    }

    @Test
    public void testToShort_true() {
        AtomicBoolean ab = new AtomicBoolean(true);
        Short result = AtomicBooleanConversions.toShort(ab, dummyConverter);
        assertEquals(Short.valueOf((short)1), result);
    }

    @Test
    public void testToShort_false() {
        AtomicBoolean ab = new AtomicBoolean(false);
        Short result = AtomicBooleanConversions.toShort(ab, dummyConverter);
        assertEquals(Short.valueOf((short)0), result);
    }

    @Test
    public void testToInt_true() {
        AtomicBoolean ab = new AtomicBoolean(true);
        Integer result = AtomicBooleanConversions.toInt(ab, dummyConverter);
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testToInt_false() {
        AtomicBoolean ab = new AtomicBoolean(false);
        Integer result = AtomicBooleanConversions.toInt(ab, dummyConverter);
        assertEquals(Integer.valueOf(0), result);
    }

    @Test
    public void testToLong_true() {
        AtomicBoolean ab = new AtomicBoolean(true);
        Long result = AtomicBooleanConversions.toLong(ab, dummyConverter);
        assertEquals(Long.valueOf(1L), result);
    }

    @Test
    public void testToLong_false() {
        AtomicBoolean ab = new AtomicBoolean(false);
        Long result = AtomicBooleanConversions.toLong(ab, dummyConverter);
        assertEquals(Long.valueOf(0L), result);
    }

    @Test
    public void testToFloat_true() {
        AtomicBoolean ab = new AtomicBoolean(true);
        Float result = AtomicBooleanConversions.toFloat(ab, dummyConverter);
        assertEquals(Float.valueOf(1.0f), result);
    }

    @Test
    public void testToFloat_false() {
        AtomicBoolean ab = new AtomicBoolean(false);
        Float result = AtomicBooleanConversions.toFloat(ab, dummyConverter);
        assertEquals(Float.valueOf(0.0f), result);
    }

    @Test
    public void testToDouble_true() {
        AtomicBoolean ab = new AtomicBoolean(true);
        Double result = AtomicBooleanConversions.toDouble(ab, dummyConverter);
        assertEquals(Double.valueOf(1.0d), result);
    }

    @Test
    public void testToDouble_false() {
        AtomicBoolean ab = new AtomicBoolean(false);
        Double result = AtomicBooleanConversions.toDouble(ab, dummyConverter);
        assertEquals(Double.valueOf(0.0d), result);
    }

    @Test
    public void testToBoolean_true() {
        AtomicBoolean ab = new AtomicBoolean(true);
        boolean result = AtomicBooleanConversions.toBoolean(ab, dummyConverter);
        assertTrue(result);
    }

    @Test
    public void testToBoolean_false() {
        AtomicBoolean ab = new AtomicBoolean(false);
        boolean result = AtomicBooleanConversions.toBoolean(ab, dummyConverter);
        assertFalse(result);
    }

    @Test
    public void testToAtomicBoolean_true() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(src, dummyConverter);
        assertNotSame(src, result);
        assertTrue(result.get());
    }

    @Test
    public void testToAtomicBoolean_false() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(src, dummyConverter);
        assertNotSame(src, result);
        assertFalse(result.get());
    }

    @Test
    public void testToAtomicInteger_true() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(src, dummyConverter);
        assertEquals(1, result.get());
    }

    @Test
    public void testToAtomicInteger_false() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(src, dummyConverter);
        assertEquals(0, result.get());
    }

    @Test
    public void testToAtomicLong_true() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(src, dummyConverter);
        assertEquals(1L, result.get());
    }

    @Test
    public void testToAtomicLong_false() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(src, dummyConverter);
        assertEquals(0L, result.get());
    }

    @Test
    public void testToCharacter_true() {
        // Mock ConverterOptions to control trueChar/falseChar
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.trueChar()).thenReturn('Y');
        when(mockOptions.falseChar()).thenReturn('N');

        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);

        AtomicBoolean src = new AtomicBoolean(true);
        Character result = AtomicBooleanConversions.toCharacter(src, mockConverter);
        assertEquals(Character.valueOf('Y'), result);
    }

    @Test
    public void testToCharacter_false() {
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.trueChar()).thenReturn('Y');
        when(mockOptions.falseChar()).thenReturn('N');

        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);

        AtomicBoolean src = new AtomicBoolean(false);
        Character result = AtomicBooleanConversions.toCharacter(src, mockConverter);
        assertEquals(Character.valueOf('N'), result);
    }

    @Test
    public void testToBigDecimal_true() {
        AtomicBoolean src = new AtomicBoolean(true);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(src, dummyConverter);
        assertEquals(BigDecimal.ONE, result);
    }

    @Test
    public void testToBigDecimal_false() {
        AtomicBoolean src = new AtomicBoolean(false);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(src, dummyConverter);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    public void testToBigInteger_true() {
        AtomicBoolean src = new AtomicBoolean(true);
        BigInteger result = AtomicBooleanConversions.toBigInteger(src, dummyConverter);
        assertEquals(BigInteger.ONE, result);
    }

    @Test
    public void testToBigInteger_false() {
        AtomicBoolean src = new AtomicBoolean(false);
        BigInteger result = AtomicBooleanConversions.toBigInteger(src, dummyConverter);
        assertEquals(BigInteger.ZERO, result);
    }

    // -------------------------------------------------------------------------
    // 3.  Edge‑case & exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testNullFromObject_throws_NullPointerException() {
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toInt(null, dummyConverter);
    }

    @Test
    public void testInvalidFromObject_throws_ClassCastException() {
        thrown.expect(ClassCastException.class);
        AtomicBooleanConversions.toInt("not an AtomicBoolean", dummyConverter);
    }

    @Test
    public void testNullConverter_forToCharacter_throws_NullPointerException() {
        thrown.expect(NullPointerException.class);
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicBooleanConversions.toCharacter(src, null);
    }

    @Test
    public void testNullOptions_inConverter_forToCharacter_throws_NullPointerException() {
        thrown.expect(NullPointerException.class);
        // Converter with null options (allowed by constructor)
        Converter converterWithNullOptions = new Converter(null);
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicBooleanConversions.toCharacter(src, converterWithNullOptions);
    }

    @Test
    public void testToAtomicBoolean_returnsNewInstance() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(src, dummyConverter);
        assertNotSame("Result should be a new AtomicBoolean instance", src, result);
        // Mutate source and ensure result does not change
        src.set(false);
        assertTrue("Result must retain original value", result.get());
    }

    @Test
    public void testToAtomicInteger_returnsIndependentInstance() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(src, dummyConverter);
        assertEquals(1, result.get());
        src.set(false);
        assertEquals("Result should stay unchanged after source mutation", 1, result.get());
    }

    @Test
    public void testToAtomicLong_returnsIndependentInstance() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(src, dummyConverter);
        assertEquals(0L, result.get());
        src.set(true);
        assertEquals("Result should stay unchanged after source mutation", 0L, result.get());
    }
}
