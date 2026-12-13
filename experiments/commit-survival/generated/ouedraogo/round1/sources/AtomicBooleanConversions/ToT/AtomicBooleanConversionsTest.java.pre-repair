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

    /*--------------------------------------------------------------------
     * Helper methods
     *--------------------------------------------------------------------*/

    private Converter mockConverterWithChars(char trueChar, char falseChar) {
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.trueChar()).thenReturn(trueChar);
        Mockito.when(mockOptions.falseChar()).thenReturn(falseChar);
        return mockConverter;
    }

    /*--------------------------------------------------------------------
     * Tests for primitive wrappers
     *--------------------------------------------------------------------*/

    @Test
    public void toByte_trueAndFalse() {
        assertEquals(CommonValues.BYTE_ONE, AtomicBooleanConversions.toByte(new AtomicBoolean(true), null));
        assertEquals(CommonValues.BYTE_ZERO, AtomicBooleanConversions.toByte(new AtomicBoolean(false), null));
    }

    @Test
    public void toShort_trueAndFalse() {
        assertEquals(CommonValues.SHORT_ONE, AtomicBooleanConversions.toShort(new AtomicBoolean(true), null));
        assertEquals(CommonValues.SHORT_ZERO, AtomicBooleanConversions.toShort(new AtomicBoolean(false), null));
    }

    @Test
    public void toInt_trueAndFalse() {
        assertEquals(CommonValues.INTEGER_ONE, AtomicBooleanConversions.toInt(new AtomicBoolean(true), null));
        assertEquals(CommonValues.INTEGER_ZERO, AtomicBooleanConversions.toInt(new AtomicBoolean(false), null));
    }

    @Test
    public void toLong_trueAndFalse() {
        assertEquals(CommonValues.LONG_ONE, AtomicBooleanConversions.toLong(new AtomicBoolean(true), null));
        assertEquals(CommonValues.LONG_ZERO, AtomicBooleanConversions.toLong(new AtomicBoolean(false), null));
    }

    @Test
    public void toFloat_trueAndFalse() {
        assertEquals(CommonValues.FLOAT_ONE, AtomicBooleanConversions.toFloat(new AtomicBoolean(true), null));
        assertEquals(CommonValues.FLOAT_ZERO, AtomicBooleanConversions.toFloat(new AtomicBoolean(false), null));
    }

    @Test
    public void toDouble_trueAndFalse() {
        assertEquals(CommonValues.DOUBLE_ONE, AtomicBooleanConversions.toDouble(new AtomicBoolean(true), null));
        assertEquals(CommonValues.DOUBLE_ZERO, AtomicBooleanConversions.toDouble(new AtomicBoolean(false), null));
    }

    @Test
    public void toBoolean_trueAndFalse() {
        assertTrue(AtomicBooleanConversions.toBoolean(new AtomicBoolean(true), null));
        assertFalse(AtomicBooleanConversions.toBoolean(new AtomicBoolean(false), null));
    }

    /*--------------------------------------------------------------------
     * Tests for atomic types
     *--------------------------------------------------------------------*/

    @Test
    public void toAtomicBoolean_createsNewInstance() {
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(source, null);
        assertNotSame(source, result);
        assertEquals(source.get(), result.get());

        source = new AtomicBoolean(false);
        result = AtomicBooleanConversions.toAtomicBoolean(source, null);
        assertNotSame(source, result);
        assertEquals(source.get(), result.get());
    }

    @Test
    public void toAtomicInteger_trueAndFalse() {
        AtomicInteger aiTrue = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(true), null);
        AtomicInteger aiFalse = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(false), null);
        assertEquals(1, aiTrue.get());
        assertEquals(0, aiFalse.get());
    }

    @Test
    public void toAtomicLong_trueAndFalse() {
        AtomicLong alTrue = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(true), null);
        AtomicLong alFalse = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(false), null);
        assertEquals(1L, alTrue.get());
        assertEquals(0L, alFalse.get());
    }

    /*--------------------------------------------------------------------
     * Tests for character conversion using ConverterOptions
     *--------------------------------------------------------------------*/

    @Test
    public void toCharacter_usesConverterOptions() {
        Converter conv = mockConverterWithChars('Y', 'N');

        char cTrue = AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), conv);
        char cFalse = AtomicBooleanConversions.toCharacter(new AtomicBoolean(false), conv);

        assertEquals('Y', cTrue);
        assertEquals('N', cFalse);
    }

    /*--------------------------------------------------------------------
     * Tests for BigDecimal / BigInteger
     *--------------------------------------------------------------------*/

    @Test
    public void toBigDecimal_trueAndFalse() {
        assertEquals(BigDecimal.ONE, AtomicBooleanConversions.toBigDecimal(new AtomicBoolean(true), null));
        assertEquals(BigDecimal.ZERO, AtomicBooleanConversions.toBigDecimal(new AtomicBoolean(false), null));
    }

    @Test
    public void toBigInteger_trueAndFalse() {
        assertEquals(BigInteger.ONE, AtomicBooleanConversions.toBigInteger(new AtomicBoolean(true), null));
        assertEquals(BigInteger.ZERO, AtomicBooleanConversions.toBigInteger(new AtomicBoolean(false), null));
    }

    /*--------------------------------------------------------------------
     * Edge‑case / error handling tests
     *--------------------------------------------------------------------*/

    @Test(expected = NullPointerException.class)
    public void toByte_nullSourceThrowsNPE() {
        AtomicBooleanConversions.toByte(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void toByte_wrongTypeThrowsClassCastException() {
        AtomicBooleanConversions.toByte("not an AtomicBoolean", null);
    }

    @Test(expected = NullPointerException.class)
    public void toCharacter_nullConverterThrowsNPE() {
        // The method accesses converter.getOptions(), so a null converter should NPE.
        AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), null);
    }

    @Test(expected = NullPointerException.class)
    public void toCharacter_nullSourceThrowsNPE() {
        Converter conv = mockConverterWithChars('T', 'F');
        AtomicBooleanConversions.toCharacter(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void toCharacter_wrongSourceThrowsClassCastException() {
        Converter conv = mockConverterWithChars('T', 'F');
        AtomicBooleanConversions.toCharacter(Integer.valueOf(1), conv);
    }
}
