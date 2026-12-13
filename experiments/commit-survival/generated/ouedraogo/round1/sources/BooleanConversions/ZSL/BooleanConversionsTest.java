package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Before;
import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BooleanConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;

    @Before
    public void setUp() {
        // Create a mock Converter that returns a mock ConverterOptions.
        mockConverter = org.mockito.Mockito.mock(Converter.class);
        mockOptions = org.mockito.Mockito.mock(ConverterOptions.class);
        org.mockito.Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Define deterministic true/false characters for the toCharacter tests
        org.mockito.Mockito.when(mockOptions.trueChar()).thenReturn('Y');
        org.mockito.Mockito.when(mockOptions.falseChar()).thenReturn('N');
    }

    // -----------------------------------------------------------------------
    // Byte conversion
    // -----------------------------------------------------------------------
    @Test
    public void testToByte_trueAndFalse() {
        Byte trueResult = BooleanConversions.toByte(Boolean.TRUE, mockConverter);
        Byte falseResult = BooleanConversions.toByte(Boolean.FALSE, mockConverter);
        assertEquals(Byte.valueOf((byte)1), trueResult);
        assertEquals(Byte.valueOf((byte)0), falseResult);
    }

    // -----------------------------------------------------------------------
    // Short conversion
    // -----------------------------------------------------------------------
    @Test
    public void testToShort_trueAndFalse() {
        Short trueResult = BooleanConversions.toShort(Boolean.TRUE, mockConverter);
        Short falseResult = BooleanConversions.toShort(Boolean.FALSE, mockConverter);
        assertEquals(Short.valueOf((short)1), trueResult);
        assertEquals(Short.valueOf((short)0), falseResult);
    }

    // -----------------------------------------------------------------------
    // Integer conversion
    // -----------------------------------------------------------------------
    @Test
    public void testToInt_trueAndFalse() {
        Integer trueResult = BooleanConversions.toInt(Boolean.TRUE, mockConverter);
        Integer falseResult = BooleanConversions.toInt(Boolean.FALSE, mockConverter);
        assertEquals(Integer.valueOf(1), trueResult);
        assertEquals(Integer.valueOf(0), falseResult);
    }

    // -----------------------------------------------------------------------
    // AtomicInteger conversion
    // -----------------------------------------------------------------------
    @Test
    public void testToAtomicInteger_trueAndFalse() {
        AtomicInteger trueResult = BooleanConversions.toAtomicInteger(Boolean.TRUE, mockConverter);
        AtomicInteger falseResult = BooleanConversions.toAtomicInteger(Boolean.FALSE, mockConverter);
        assertEquals(1, trueResult.get());
        assertEquals(0, falseResult.get());

        // Ensure a new instance is returned each call
        AtomicInteger secondTrue = BooleanConversions.toAtomicInteger(Boolean.TRUE, mockConverter);
        assertNotSame(trueResult, secondTrue);
    }

    // -----------------------------------------------------------------------
    // AtomicLong conversion
    // -----------------------------------------------------------------------
    @Test
    public void testToAtomicLong_trueAndFalse() {
        AtomicLong trueResult = BooleanConversions.toAtomicLong(Boolean.TRUE, mockConverter);
        AtomicLong falseResult = BooleanConversions.toAtomicLong(Boolean.FALSE, mockConverter);
        assertEquals(1L, trueResult.get());
        assertEquals(0L, falseResult.get());

        // New instance check
        AtomicLong secondTrue = BooleanConversions.toAtomicLong(Boolean.TRUE, mockConverter);
        assertNotSame(trueResult, secondTrue);
    }

    // -----------------------------------------------------------------------
    // AtomicBoolean conversion
    // -----------------------------------------------------------------------
    @Test
    public void testToAtomicBoolean_trueAndFalse() {
        AtomicBoolean trueResult = BooleanConversions.toAtomicBoolean(Boolean.TRUE, mockConverter);
        AtomicBoolean falseResult = BooleanConversions.toAtomicBoolean(Boolean.FALSE, mockConverter);
        assertTrue(trueResult.get());
        assertFalse(falseResult.get());
    }

    // -----------------------------------------------------------------------
    // Long conversion
    // -----------------------------------------------------------------------
    @Test
    public void testToLong_trueAndFalse() {
        Long trueResult = BooleanConversions.toLong(Boolean.TRUE, mockConverter);
        Long falseResult = BooleanConversions.toLong(Boolean.FALSE, mockConverter);
        assertEquals(Long.valueOf(1L), trueResult);
        assertEquals(Long.valueOf(0L), falseResult);
    }

    // -----------------------------------------------------------------------
    // BigDecimal conversion
    // -----------------------------------------------------------------------
    @Test
    public void testToBigDecimal_trueAndFalse() {
        BigDecimal trueResult = BooleanConversions.toBigDecimal(Boolean.TRUE, mockConverter);
        BigDecimal falseResult = BooleanConversions.toBigDecimal(Boolean.FALSE, mockConverter);
        assertEquals(BigDecimal.ONE, trueResult);
        assertEquals(BigDecimal.ZERO, falseResult);
    }

    // -----------------------------------------------------------------------
    // BigInteger conversion
    // -----------------------------------------------------------------------
    @Test
    public void testToBigInteger_trueAndFalse() {
        BigInteger trueResult = BooleanConversions.toBigInteger(Boolean.TRUE, mockConverter);
        BigInteger falseResult = BooleanConversions.toBigInteger(Boolean.FALSE, mockConverter);
        assertEquals(BigInteger.ONE, trueResult);
        assertEquals(BigInteger.ZERO, falseResult);
    }

    // -----------------------------------------------------------------------
    // Float conversion
    // -----------------------------------------------------------------------
    @Test
    public void testToFloat_trueAndFalse() {
        Float trueResult = BooleanConversions.toFloat(Boolean.TRUE, mockConverter);
        Float falseResult = BooleanConversions.toFloat(Boolean.FALSE, mockConverter);
        assertEquals(Float.valueOf(1.0f), trueResult);
        assertEquals(Float.valueOf(0.0f), falseResult);
    }

    // -----------------------------------------------------------------------
    // Double conversion
    // -----------------------------------------------------------------------
    @Test
    public void testToDouble_trueAndFalse() {
        Double trueResult = BooleanConversions.toDouble(Boolean.TRUE, mockConverter);
        Double falseResult = BooleanConversions.toDouble(Boolean.FALSE, mockConverter);
        assertEquals(Double.valueOf(1.0d), trueResult);
        assertEquals(Double.valueOf(0.0d), falseResult);
    }

    // -----------------------------------------------------------------------
    // Character conversion (uses ConverterOptions)
    // -----------------------------------------------------------------------
    @Test
    public void testToCharacter_trueAndFalse() {
        char trueChar = BooleanConversions.toCharacter(Boolean.TRUE, mockConverter);
        char falseChar = BooleanConversions.toCharacter(Boolean.FALSE, mockConverter);
        assertEquals('Y', trueChar);
        assertEquals('N', falseChar);
    }

    // -----------------------------------------------------------------------
    // Defensive tests – ensure ClassCastException for non‑Boolean input
    // -----------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToInt_nonBooleanThrows() {
        BooleanConversions.toInt("not a boolean", mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToByte_nullInputThrows() {
        BooleanConversions.toByte(null, mockConverter);
    }
}
