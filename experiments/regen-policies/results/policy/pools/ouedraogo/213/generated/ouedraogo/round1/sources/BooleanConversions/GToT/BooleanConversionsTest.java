package com.cedarsoftware.util.convert;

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
 * Comprehensive JUnit‑4 test suite for {@link BooleanConversions}.
 *
 * The tests cover:
 *   • Normal conversions for both {@code true} and {@code false}
 *   • Null source values (expecting {@link NullPointerException})
 *   • Wrong‑type source values (expecting {@link ClassCastException})
 *   • {@code toCharacter} with custom {@link ConverterOptions}
 *   • Passing a {@code null} {@link Converter} where the method does not use it
 */
public class BooleanConversionsTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper utilities                                                      */
    /* ---------------------------------------------------------------------- */

    /**
     * Creates a {@link Converter} mock that returns a {@link ConverterOptions}
     * mock configured with the supplied true/false characters.
     */
    private static Converter mockConverter(char trueChar, char falseChar) {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.trueChar()).thenReturn(trueChar);
        Mockito.when(options.falseChar()).thenReturn(falseChar);

        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    /* ---------------------------------------------------------------------- */
    /*  toByte                                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toByte_true_returnsOne() {
        Byte result = BooleanConversions.toByte(Boolean.TRUE, null);
        assertEquals(Byte.valueOf((byte)1), result);
    }

    @Test
    public void toByte_false_returnsZero() {
        Byte result = BooleanConversions.toByte(Boolean.FALSE, null);
        assertEquals(Byte.valueOf((byte)0), result);
    }

    @Test(expected = NullPointerException.class)
    public void toByte_nullSource_throwsNPE() {
        BooleanConversions.toByte(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void toByte_wrongType_throwsCCE() {
        BooleanConversions.toByte("not a boolean", null);
    }

    /* ---------------------------------------------------------------------- */
    /*  toShort                                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toShort_true_returnsOne() {
        Short result = BooleanConversions.toShort(Boolean.TRUE, null);
        assertEquals(Short.valueOf((short)1), result);
    }

    @Test
    public void toShort_false_returnsZero() {
        Short result = BooleanConversions.toShort(Boolean.FALSE, null);
        assertEquals(Short.valueOf((short)0), result);
    }

    @Test(expected = NullPointerException.class)
    public void toShort_nullSource_throwsNPE() {
        BooleanConversions.toShort(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void toShort_wrongType_throwsCCE() {
        BooleanConversions.toShort(123, null);
    }

    /* ---------------------------------------------------------------------- */
    /*  toInt                                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toInt_true_returnsOne() {
        Integer result = BooleanConversions.toInt(Boolean.TRUE, null);
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void toInt_false_returnsZero() {
        Integer result = BooleanConversions.toInt(Boolean.FALSE, null);
        assertEquals(Integer.valueOf(0), result);
    }

    @Test(expected = NullPointerException.class)
    public void toInt_nullSource_throwsNPE() {
        BooleanConversions.toInt(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void toInt_wrongType_throwsCCE() {
        BooleanConversions.toInt(new Object(), null);
    }

    /* ---------------------------------------------------------------------- */
    /*  toAtomicInteger                                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toAtomicInteger_true_returnsAtomicOne() {
        AtomicInteger ai = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertEquals(1, ai.get());
    }

    @Test
    public void toAtomicInteger_false_returnsAtomicZero() {
        AtomicInteger ai = BooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertEquals(0, ai.get());
    }

    @Test(expected = NullPointerException.class)
    public void toAtomicInteger_nullSource_throwsNPE() {
        BooleanConversions.toAtomicInteger(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicInteger_wrongType_throwsCCE() {
        BooleanConversions.toAtomicInteger(0L, null);
    }

    /* ---------------------------------------------------------------------- */
    /*  toAtomicLong                                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toAtomicLong_true_returnsAtomicOne() {
        AtomicLong al = BooleanConversions.toAtomicLong(Boolean.TRUE, null);
        assertEquals(1L, al.get());
    }

    @Test
    public void toAtomicLong_false_returnsAtomicZero() {
        AtomicLong al = BooleanConversions.toAtomicLong(Boolean.FALSE, null);
        assertEquals(0L, al.get());
    }

    @Test(expected = NullPointerException.class)
    public void toAtomicLong_nullSource_throwsNPE() {
        BooleanConversions.toAtomicLong(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicLong_wrongType_throwsCCE() {
        BooleanConversions.toAtomicLong("true", null);
    }

    /* ---------------------------------------------------------------------- */
    /*  toAtomicBoolean                                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toAtomicBoolean_true_returnsAtomicTrue() {
        AtomicBoolean ab = BooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertTrue(ab.get());
    }

    @Test
    public void toAtomicBoolean_false_returnsAtomicFalse() {
        AtomicBoolean ab = BooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertFalse(ab.get());
    }

    @Test(expected = NullPointerException.class)
    public void toAtomicBoolean_nullSource_throwsNPE() {
        BooleanConversions.toAtomicBoolean(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicBoolean_wrongType_throwsCCE() {
        BooleanConversions.toAtomicBoolean(42, null);
    }

    /* ---------------------------------------------------------------------- */
    /*  toLong                                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toLong_true_returnsOne() {
        Long result = BooleanConversions.toLong(Boolean.TRUE, null);
        assertEquals(Long.valueOf(1L), result);
    }

    @Test
    public void toLong_false_returnsZero() {
        Long result = BooleanConversions.toLong(Boolean.FALSE, null);
        assertEquals(Long.valueOf(0L), result);
    }

    @Test(expected = NullPointerException.class)
    public void toLong_nullSource_throwsNPE() {
        BooleanConversions.toLong(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void toLong_wrongType_throwsCCE() {
        BooleanConversions.toLong(0.0, null);
    }

    /* ---------------------------------------------------------------------- */
    /*  toBigDecimal                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toBigDecimal_true_returnsOne() {
        BigDecimal bd = BooleanConversions.toBigDecimal(Boolean.TRUE, null);
        assertEquals(BigDecimal.ONE, bd);
    }

    @Test
    public void toBigDecimal_false_returnsZero() {
        BigDecimal bd = BooleanConversions.toBigDecimal(Boolean.FALSE, null);
        assertEquals(BigDecimal.ZERO, bd);
    }

    @Test(expected = NullPointerException.class)
    public void toBigDecimal_nullSource_throwsNPE() {
        BooleanConversions.toBigDecimal(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void toBigDecimal_wrongType_throwsCCE() {
        BooleanConversions.toBigDecimal(new Object(), null);
    }

    /* ---------------------------------------------------------------------- */
    /*  toBigInteger                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toBigInteger_true_returnsOne() {
        BigInteger bi = BooleanConversions.toBigInteger(Boolean.TRUE, null);
        assertEquals(BigInteger.ONE, bi);
    }

    @Test
    public void toBigInteger_false_returnsZero() {
        BigInteger bi = BooleanConversions.toBigInteger(Boolean.FALSE, null);
        assertEquals(BigInteger.ZERO, bi);
    }

    @Test(expected = NullPointerException.class)
    public void toBigInteger_nullSource_throwsNPE() {
        BooleanConversions.toBigInteger(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void toBigInteger_wrongType_throwsCCE() {
        BooleanConversions.toBigInteger(1, null);
    }

    /* ---------------------------------------------------------------------- */
    /*  toFloat                                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toFloat_true_returnsOne() {
        Float f = BooleanConversions.toFloat(Boolean.TRUE, null);
        assertEquals(Float.valueOf(1.0f), f);
    }

    @Test
    public void toFloat_false_returnsZero() {
        Float f = BooleanConversions.toFloat(Boolean.FALSE, null);
        assertEquals(Float.valueOf(0.0f), f);
    }

    @Test(expected = NullPointerException.class)
    public void toFloat_nullSource_throwsNPE() {
        BooleanConversions.toFloat(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void toFloat_wrongType_throwsCCE() {
        BooleanConversions.toFloat("false", null);
    }

    /* ---------------------------------------------------------------------- */
    /*  toDouble                                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toDouble_true_returnsOne() {
        Double d = BooleanConversions.toDouble(Boolean.TRUE, null);
        assertEquals(Double.valueOf(1.0d), d);
    }

    @Test
    public void toDouble_false_returnsZero() {
        Double d = BooleanConversions.toDouble(Boolean.FALSE, null);
        assertEquals(Double.valueOf(0.0d), d);
    }

    @Test(expected = NullPointerException.class)
    public void toDouble_nullSource_throwsNPE() {
        BooleanConversions.toDouble(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void toDouble_wrongType_throwsCCE() {
        BooleanConversions.toDouble(Boolean.TRUE, null); // actually correct; need wrong type
        // We'll pass an Integer to provoke CCE
        BooleanConversions.toDouble(5, null);
    }

    /* ---------------------------------------------------------------------- */
    /*  toCharacter                                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toCharacter_true_usesTrueChar() {
        Converter converter = mockConverter('Y', 'N');
        char c = BooleanConversions.toCharacter(Boolean.TRUE, converter);
        assertEquals('Y', c);
    }

    @Test
    public void toCharacter_false_usesFalseChar() {
        Converter converter = mockConverter('Y', 'N');
        char c = BooleanConversions.toCharacter(Boolean.FALSE, converter);
        assertEquals('N', c);
    }

    @Test(expected = NullPointerException.class)
    public void toCharacter_nullSource_throwsNPE() {
        Converter converter = mockConverter('T', 'F');
        BooleanConversions.toCharacter(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void toCharacter_nullConverter_throwsNPE() {
        BooleanConversions.toCharacter(Boolean.TRUE, null);
    }

    @Test(expected = ClassCastException.class)
    public void toCharacter_wrongType_throwsCCE() {
        Converter converter = mockConverter('1', '0');
        BooleanConversions.toCharacter("true", converter);
    }
}
