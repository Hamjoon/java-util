package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicBooleanConversionsTest {

    private Converter mockConverter() {
        // Converter is only needed for toCharacter – the other methods ignore it.
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.trueChar()).thenReturn('Y');
        Mockito.when(options.falseChar()).thenReturn('N');
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    @Test
    public void testToByteTrueAndFalse() {
        Converter converter = mockConverter();

        Byte trueResult = AtomicBooleanConversions.toByte(new AtomicBoolean(true), converter);
        Byte falseResult = AtomicBooleanConversions.toByte(new AtomicBoolean(false), converter);

        assertEquals(Byte.valueOf((byte) 1), trueResult);
        assertEquals(Byte.valueOf((byte) 0), falseResult);
    }

    @Test
    public void testToShortTrueAndFalse() {
        Converter converter = mockConverter();

        Short trueResult = AtomicBooleanConversions.toShort(new AtomicBoolean(true), converter);
        Short falseResult = AtomicBooleanConversions.toShort(new AtomicBoolean(false), converter);

        assertEquals(Short.valueOf((short) 1), trueResult);
        assertEquals(Short.valueOf((short) 0), falseResult);
    }

    @Test
    public void testToIntTrueAndFalse() {
        Converter converter = mockConverter();

        Integer trueResult = AtomicBooleanConversions.toInt(new AtomicBoolean(true), converter);
        Integer falseResult = AtomicBooleanConversions.toInt(new AtomicBoolean(false), converter);

        assertEquals(Integer.valueOf(1), trueResult);
        assertEquals(Integer.valueOf(0), falseResult);
    }

    @Test
    public void testToLongTrueAndFalse() {
        Converter converter = mockConverter();

        Long trueResult = AtomicBooleanConversions.toLong(new AtomicBoolean(true), converter);
        Long falseResult = AtomicBooleanConversions.toLong(new AtomicBoolean(false), converter);

        assertEquals(Long.valueOf(1L), trueResult);
        assertEquals(Long.valueOf(0L), falseResult);
    }

    @Test
    public void testToFloatTrueAndFalse() {
        Converter converter = mockConverter();

        Float trueResult = AtomicBooleanConversions.toFloat(new AtomicBoolean(true), converter);
        Float falseResult = AtomicBooleanConversions.toFloat(new AtomicBoolean(false), converter);

        assertEquals(Float.valueOf(1.0f), trueResult);
        assertEquals(Float.valueOf(0.0f), falseResult);
    }

    @Test
    public void testToDoubleTrueAndFalse() {
        Converter converter = mockConverter();

        Double trueResult = AtomicBooleanConversions.toDouble(new AtomicBoolean(true), converter);
        Double falseResult = AtomicBooleanConversions.toDouble(new AtomicBoolean(false), converter);

        assertEquals(Double.valueOf(1.0d), trueResult);
        assertEquals(Double.valueOf(0.0d), falseResult);
    }

    @Test
    public void testToBoolean() {
        Converter converter = mockConverter();

        assertTrue(AtomicBooleanConversions.toBoolean(new AtomicBoolean(true), converter));
        assertFalse(AtomicBooleanConversions.toBoolean(new AtomicBoolean(false), converter));
    }

    @Test
    public void testToAtomicBooleanCreatesNewInstance() {
        Converter converter = mockConverter();

        AtomicBoolean source = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(source, converter);

        assertNotSame(source, result);
        assertEquals(source.get(), result.get());

        source = new AtomicBoolean(false);
        result = AtomicBooleanConversions.toAtomicBoolean(source, converter);
        assertNotSame(source, result);
        assertEquals(source.get(), result.get());
    }

    @Test
    public void testToAtomicInteger() {
        Converter converter = mockConverter();

        AtomicInteger trueResult = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(true), converter);
        AtomicInteger falseResult = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(false), converter);

        assertEquals(1, trueResult.get());
        assertEquals(0, falseResult.get());
        // Ensure new instances are created
        assertNotSame(trueResult, falseResult);
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = mockConverter();

        AtomicLong trueResult = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(true), converter);
        AtomicLong falseResult = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(false), converter);

        assertEquals(1L, trueResult.get());
        assertEquals(0L, falseResult.get());
        assertNotSame(trueResult, falseResult);
    }

    @Test
    public void testToCharacterUsesConverterOptions() {
        Converter converter = mockConverter();

        char trueChar = AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), converter);
        char falseChar = AtomicBooleanConversions.toCharacter(new AtomicBoolean(false), converter);

        assertEquals('Y', trueChar);
        assertEquals('N', falseChar);
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = mockConverter();

        BigDecimal trueResult = AtomicBooleanConversions.toBigDecimal(new AtomicBoolean(true), converter);
        BigDecimal falseResult = AtomicBooleanConversions.toBigDecimal(new AtomicBoolean(false), converter);

        assertEquals(BigDecimal.ONE, trueResult);
        assertEquals(BigDecimal.ZERO, falseResult);
    }

    @Test
    public void testToBigInteger() {
        Converter converter = mockConverter();

        BigInteger trueResult = AtomicBooleanConversions.toBigInteger(new AtomicBoolean(true), converter);
        BigInteger falseResult = AtomicBooleanConversions.toBigInteger(new AtomicBoolean(false), converter);

        assertEquals(BigInteger.ONE, trueResult);
        assertEquals(BigInteger.ZERO, falseResult);
    }
}
