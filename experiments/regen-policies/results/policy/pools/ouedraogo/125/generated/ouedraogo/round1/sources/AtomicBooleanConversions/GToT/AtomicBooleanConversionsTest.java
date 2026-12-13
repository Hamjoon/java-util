package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link AtomicBooleanConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal conversion for {@code true} and {@code false} values.</li>
 *   <li>Null source object – expecting {@link NullPointerException}.</li>
 *   <li>Wrong source type – expecting {@link ClassCastException}.</li>
 *   <li>Special handling for {@code toCharacter} which depends on {@link ConverterOptions}.</li>
 *   <li>Reference checks where a new instance is required (e.g. {@code toAtomicBoolean}).</li>
 * </ul>
 *
 * The test class lives in the same package as the class under test, allowing access to the
 * package‑private static conversion methods.
 */
public class AtomicBooleanConversionsTest {

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    /** Simple {@link Converter} that returns a {@link ConverterOptions} stub with
     *  configurable true/false characters. */
    private static Converter createConverterWithChars(final char trueChar, final char falseChar) {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.trueChar()).thenReturn(trueChar);
        Mockito.when(options.falseChar()).thenReturn(falseChar);
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    /** Returns a generic {@link Converter} that does not need any special options. */
    private static Converter dummyConverter() {
        return Mockito.mock(Converter.class);
    }

    // -------------------------------------------------------------------------
    // toByte
    // -------------------------------------------------------------------------

    @Test
    public void toByte_true_returnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        Byte result = AtomicBooleanConversions.toByte(src, dummyConverter());
        assertEquals(CommonValues.BYTE_ONE, result);
    }

    @Test
    public void toByte_false_returnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        Byte result = AtomicBooleanConversions.toByte(src, dummyConverter());
        assertEquals(CommonValues.BYTE_ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void toByte_nullSource_throwsNPE() {
        AtomicBooleanConversions.toByte(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toByte_wrongType_throwsCCE() {
        AtomicBooleanConversions.toByte("not an AtomicBoolean", dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toShort
    // -------------------------------------------------------------------------

    @Test
    public void toShort_true_returnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        Short result = AtomicBooleanConversions.toShort(src, dummyConverter());
        assertEquals(CommonValues.SHORT_ONE, result);
    }

    @Test
    public void toShort_false_returnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        Short result = AtomicBooleanConversions.toShort(src, dummyConverter());
        assertEquals(CommonValues.SHORT_ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void toShort_nullSource_throwsNPE() {
        AtomicBooleanConversions.toShort(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toShort_wrongType_throwsCCE() {
        AtomicBooleanConversions.toShort(123, dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toInt
    // -------------------------------------------------------------------------

    @Test
    public void toInt_true_returnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        Integer result = AtomicBooleanConversions.toInt(src, dummyConverter());
        assertEquals(CommonValues.INTEGER_ONE, result);
    }

    @Test
    public void toInt_false_returnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        Integer result = AtomicBooleanConversions.toInt(src, dummyConverter());
        assertEquals(CommonValues.INTEGER_ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void toInt_nullSource_throwsNPE() {
        AtomicBooleanConversions.toInt(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toInt_wrongType_throwsCCE() {
        AtomicBooleanConversions.toInt(new Object(), dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toLong
    // -------------------------------------------------------------------------

    @Test
    public void toLong_true_returnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        Long result = AtomicBooleanConversions.toLong(src, dummyConverter());
        assertEquals(CommonValues.LONG_ONE, result);
    }

    @Test
    public void toLong_false_returnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        Long result = AtomicBooleanConversions.toLong(src, dummyConverter());
        assertEquals(CommonValues.LONG_ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void toLong_nullSource_throwsNPE() {
        AtomicBooleanConversions.toLong(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toLong_wrongType_throwsCCE() {
        AtomicBooleanConversions.toLong(Boolean.TRUE, dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toFloat
    // -------------------------------------------------------------------------

    @Test
    public void toFloat_true_returnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        Float result = AtomicBooleanConversions.toFloat(src, dummyConverter());
        assertEquals(CommonValues.FLOAT_ONE, result);
    }

    @Test
    public void toFloat_false_returnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        Float result = AtomicBooleanConversions.toFloat(src, dummyConverter());
        assertEquals(CommonValues.FLOAT_ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void toFloat_nullSource_throwsNPE() {
        AtomicBooleanConversions.toFloat(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toFloat_wrongType_throwsCCE() {
        AtomicBooleanConversions.toFloat(42, dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toDouble
    // -------------------------------------------------------------------------

    @Test
    public void toDouble_true_returnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        Double result = AtomicBooleanConversions.toDouble(src, dummyConverter());
        assertEquals(CommonValues.DOUBLE_ONE, result);
    }

    @Test
    public void toDouble_false_returnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        Double result = AtomicBooleanConversions.toDouble(src, dummyConverter());
        assertEquals(CommonValues.DOUBLE_ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void toDouble_nullSource_throwsNPE() {
        AtomicBooleanConversions.toDouble(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toDouble_wrongType_throwsCCE() {
        AtomicBooleanConversions.toDouble(new AtomicInteger(5), dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toBoolean
    // -------------------------------------------------------------------------

    @Test
    public void toBoolean_true_returnsTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        boolean result = AtomicBooleanConversions.toBoolean(src, dummyConverter());
        assertTrue(result);
    }

    @Test
    public void toBoolean_false_returnsFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        boolean result = AtomicBooleanConversions.toBoolean(src, dummyConverter());
        assertFalse(result);
    }

    @Test(expected = NullPointerException.class)
    public void toBoolean_nullSource_throwsNPE() {
        AtomicBooleanConversions.toBoolean(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toBoolean_wrongType_throwsCCE() {
        AtomicBooleanConversions.toBoolean(123L, dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toAtomicBoolean
    // -------------------------------------------------------------------------

    @Test
    public void toAtomicBoolean_true_createsNewTrueInstance() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(src, dummyConverter());
        assertNotSame(src, result);
        assertTrue(result.get());
    }

    @Test
    public void toAtomicBoolean_false_createsNewFalseInstance() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(src, dummyConverter());
        assertNotSame(src, result);
        assertFalse(result.get());
    }

    @Test(expected = NullPointerException.class)
    public void toAtomicBoolean_nullSource_throwsNPE() {
        AtomicBooleanConversions.toAtomicBoolean(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicBoolean_wrongType_throwsCCE() {
        AtomicBooleanConversions.toAtomicBoolean("string", dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toAtomicInteger
    // -------------------------------------------------------------------------

    @Test
    public void toAtomicInteger_true_returnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(src, dummyConverter());
        assertEquals(1, result.get());
    }

    @Test
    public void toAtomicInteger_false_returnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(src, dummyConverter());
        assertEquals(0, result.get());
    }

    @Test(expected = NullPointerException.class)
    public void toAtomicInteger_nullSource_throwsNPE() {
        AtomicBooleanConversions.toAtomicInteger(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicInteger_wrongType_throwsCCE() {
        AtomicBooleanConversions.toAtomicInteger(Boolean.TRUE, dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toAtomicLong
    // -------------------------------------------------------------------------

    @Test
    public void toAtomicLong_true_returnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(src, dummyConverter());
        assertEquals(1L, result.get());
    }

    @Test
    public void toAtomicLong_false_returnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(src, dummyConverter());
        assertEquals(0L, result.get());
    }

    @Test(expected = NullPointerException.class)
    public void toAtomicLong_nullSource_throwsNPE() {
        AtomicBooleanConversions.toAtomicLong(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicLong_wrongType_throwsCCE() {
        AtomicBooleanConversions.toAtomicLong(new AtomicInteger(2), dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toCharacter
    // -------------------------------------------------------------------------

    @Test
    public void toCharacter_true_usesTrueChar() {
        Converter converter = createConverterWithChars('Y', 'N');
        AtomicBoolean src = new AtomicBoolean(true);
        Character result = AtomicBooleanConversions.toCharacter(src, converter);
        assertEquals(Character.valueOf('Y'), result);
    }

    @Test
    public void toCharacter_false_usesFalseChar() {
        Converter converter = createConverterWithChars('Y', 'N');
        AtomicBoolean src = new AtomicBoolean(false);
        Character result = AtomicBooleanConversions.toCharacter(src, converter);
        assertEquals(Character.valueOf('N'), result);
    }

    @Test(expected = NullPointerException.class)
    public void toCharacter_nullSource_throwsNPE() {
        AtomicBooleanConversions.toCharacter(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void toCharacter_nullConverter_throwsNPE() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicBooleanConversions.toCharacter(src, null);
    }

    @Test(expected = ClassCastException.class)
    public void toCharacter_wrongType_throwsCCE() {
        AtomicBooleanConversions.toCharacter(42, dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toBigDecimal
    // -------------------------------------------------------------------------

    @Test
    public void toBigDecimal_true_returnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(src, dummyConverter());
        assertEquals(BigDecimal.ONE, result);
    }

    @Test
    public void toBigDecimal_false_returnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(src, dummyConverter());
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void toBigDecimal_nullSource_throwsNPE() {
        AtomicBooleanConversions.toBigDecimal(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toBigDecimal_wrongType_throwsCCE() {
        AtomicBooleanConversions.toBigDecimal(new Object(), dummyConverter());
    }

    // -------------------------------------------------------------------------
    // toBigInteger (public)
    // -------------------------------------------------------------------------

    @Test
    public void toBigInteger_true_returnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        BigInteger result = AtomicBooleanConversions.toBigInteger(src, dummyConverter());
        assertEquals(BigInteger.ONE, result);
    }

    @Test
    public void toBigInteger_false_returnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        BigInteger result = AtomicBooleanConversions.toBigInteger(src, dummyConverter());
        assertEquals(BigInteger.ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void toBigInteger_nullSource_throwsNPE() {
        AtomicBooleanConversions.toBigInteger(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toBigInteger_wrongType_throwsCCE() {
        AtomicBooleanConversions.toBigInteger("notAtomicBoolean", dummyConverter());
    }
}
