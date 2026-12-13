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

/**
 * Comprehensive JUnit‑4 test suite for {@link AtomicBooleanConversions}.
 *
 * The suite covers:
 * <ul>
 *   <li>All conversion methods for the two possible {@link AtomicBoolean} values (true / false).</li>
 *   <li>Verification that newly created atomic objects are distinct instances.</li>
 *   <li>Behaviour when {@code null} is supplied (expected {@link NullPointerException}).</li>
 *   <li>Character conversion using a mocked {@link ConverterOptions}.</li>
 * </ul>
 */
public class AtomicBooleanConversionsTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /** Helper to create a {@link Converter} that returns the supplied true/false characters. */
    private static Converter mockConverterWithChars(char trueChar, char falseChar) {
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.trueChar()).thenReturn(trueChar);
        when(options.falseChar()).thenReturn(falseChar);

        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    /* --------------------------------------------------------------------- */
    /*  Byte conversion                                                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void toByte_trueReturnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        Byte result = AtomicBooleanConversions.toByte(src, mock(Converter.class));
        assertThat(result, is(Byte.valueOf((byte) 1)));
    }

    @Test
    public void toByte_falseReturnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        Byte result = AtomicBooleanConversions.toByte(src, mock(Converter.class));
        assertThat(result, is(Byte.valueOf((byte) 0)));
    }

    /* --------------------------------------------------------------------- */
    /*  Short conversion                                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void toShort_trueReturnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        Short result = AtomicBooleanConversions.toShort(src, mock(Converter.class));
        assertThat(result, is(Short.valueOf((short) 1)));
    }

    @Test
    public void toShort_falseReturnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        Short result = AtomicBooleanConversions.toShort(src, mock(Converter.class));
        assertThat(result, is(Short.valueOf((short) 0)));
    }

    /* --------------------------------------------------------------------- */
    /*  Integer conversion                                                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void toInt_trueReturnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        Integer result = AtomicBooleanConversions.toInt(src, mock(Converter.class));
        assertThat(result, is(Integer.valueOf(1)));
    }

    @Test
    public void toInt_falseReturnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        Integer result = AtomicBooleanConversions.toInt(src, mock(Converter.class));
        assertThat(result, is(Integer.valueOf(0)));
    }

    /* --------------------------------------------------------------------- */
    /*  Long conversion                                                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void toLong_trueReturnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        Long result = AtomicBooleanConversions.toLong(src, mock(Converter.class));
        assertThat(result, is(Long.valueOf(1L)));
    }

    @Test
    public void toLong_falseReturnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        Long result = AtomicBooleanConversions.toLong(src, mock(Converter.class));
        assertThat(result, is(Long.valueOf(0L)));
    }

    /* --------------------------------------------------------------------- */
    /*  Float conversion                                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void toFloat_trueReturnsOnePointZero() {
        AtomicBoolean src = new AtomicBoolean(true);
        Float result = AtomicBooleanConversions.toFloat(src, mock(Converter.class));
        assertThat(result, is(Float.valueOf(1.0f)));
    }

    @Test
    public void toFloat_falseReturnsZeroPointZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        Float result = AtomicBooleanConversions.toFloat(src, mock(Converter.class));
        assertThat(result, is(Float.valueOf(0.0f)));
    }

    /* --------------------------------------------------------------------- */
    /*  Double conversion                                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void toDouble_trueReturnsOnePointZero() {
        AtomicBoolean src = new AtomicBoolean(true);
        Double result = AtomicBooleanConversions.toDouble(src, mock(Converter.class));
        assertThat(result, is(Double.valueOf(1.0d)));
    }

    @Test
    public void toDouble_falseReturnsZeroPointZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        Double result = AtomicBooleanConversions.toDouble(src, mock(Converter.class));
        assertThat(result, is(Double.valueOf(0.0d)));
    }

    /* --------------------------------------------------------------------- */
    /*  Primitive boolean conversion                                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void toBoolean_truePreservesValue() {
        AtomicBoolean src = new AtomicBoolean(true);
        boolean result = AtomicBooleanConversions.toBoolean(src, mock(Converter.class));
        assertTrue(result);
    }

    @Test
    public void toBoolean_falsePreservesValue() {
        AtomicBoolean src = new AtomicBoolean(false);
        boolean result = AtomicBooleanConversions.toBoolean(src, mock(Converter.class));
        assertFalse(result);
    }

    /* --------------------------------------------------------------------- */
    /*  AtomicBoolean conversion                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void toAtomicBoolean_returnsNewInstanceWithSameValue_true() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(src, mock(Converter.class));
        assertNotSame(src, result);
        assertTrue(result.get());
    }

    @Test
    public void toAtomicBoolean_returnsNewInstanceWithSameValue_false() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(src, mock(Converter.class));
        assertNotSame(src, result);
        assertFalse(result.get());
    }

    /* --------------------------------------------------------------------- */
    /*  AtomicInteger conversion                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void toAtomicInteger_trueCreatesOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(src, mock(Converter.class));
        assertThat(result.get(), is(1));
    }

    @Test
    public void toAtomicInteger_falseCreatesZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(src, mock(Converter.class));
        assertThat(result.get(), is(0));
    }

    /* --------------------------------------------------------------------- */
    /*  AtomicLong conversion                                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void toAtomicLong_trueCreatesOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(src, mock(Converter.class));
        assertThat(result.get(), is(1L));
    }

    @Test
    public void toAtomicLong_falseCreatesZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(src, mock(Converter.class));
        assertThat(result.get(), is(0L));
    }

    /* --------------------------------------------------------------------- */
    /*  Character conversion                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void toCharacter_trueUsesOptionsTrueChar() {
        Converter converter = mockConverterWithChars('Y', 'N');
        AtomicBoolean src = new AtomicBoolean(true);
        Character result = AtomicBooleanConversions.toCharacter(src, converter);
        assertThat(result, is('Y'));
    }

    @Test
    public void toCharacter_falseUsesOptionsFalseChar() {
        Converter converter = mockConverterWithChars('Y', 'N');
        AtomicBoolean src = new AtomicBoolean(false);
        Character result = AtomicBooleanConversions.toCharacter(src, converter);
        assertThat(result, is('N'));
    }

    /* --------------------------------------------------------------------- */
    /*  BigDecimal conversion                                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void toBigDecimal_trueReturnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(src, mock(Converter.class));
        assertEquals(BigDecimal.ONE, result);
    }

    @Test
    public void toBigDecimal_falseReturnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(src, mock(Converter.class));
        assertEquals(BigDecimal.ZERO, result);
    }

    /* --------------------------------------------------------------------- */
    /*  BigInteger conversion                                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void toBigInteger_trueReturnsOne() {
        AtomicBoolean src = new AtomicBoolean(true);
        BigInteger result = AtomicBooleanConversions.toBigInteger(src, mock(Converter.class));
        assertEquals(BigInteger.ONE, result);
    }

    @Test
    public void toBigInteger_falseReturnsZero() {
        AtomicBoolean src = new AtomicBoolean(false);
        BigInteger result = AtomicBooleanConversions.toBigInteger(src, mock(Converter.class));
        assertEquals(BigInteger.ZERO, result);
    }

    /* --------------------------------------------------------------------- */
    /*  Null handling – all methods should throw NPE when source is null   */
    /* --------------------------------------------------------------------- */
    @Test
    public void allMethodsThrowNPEWhenSourceIsNull() {
        Converter dummy = mock(Converter.class);
        Object nullSource = null;

        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toByte(nullSource, dummy);
    }

    @Test
    public void toShort_NullSource_throwsNPE() {
        Converter dummy = mock(Converter.class);
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toShort(null, dummy);
    }

    @Test
    public void toInt_NullSource_throwsNPE() {
        Converter dummy = mock(Converter.class);
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toInt(null, dummy);
    }

    @Test
    public void toLong_NullSource_throwsNPE() {
        Converter dummy = mock(Converter.class);
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toLong(null, dummy);
    }

    @Test
    public void toFloat_NullSource_throwsNPE() {
        Converter dummy = mock(Converter.class);
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toFloat(null, dummy);
    }

    @Test
    public void toDouble_NullSource_throwsNPE() {
        Converter dummy = mock(Converter.class);
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toDouble(null, dummy);
    }

    @Test
    public void toBoolean_NullSource_throwsNPE() {
        Converter dummy = mock(Converter.class);
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toBoolean(null, dummy);
    }

    @Test
    public void toAtomicBoolean_NullSource_throwsNPE() {
        Converter dummy = mock(Converter.class);
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toAtomicBoolean(null, dummy);
    }

    @Test
    public void toAtomicInteger_NullSource_throwsNPE() {
        Converter dummy = mock(Converter.class);
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toAtomicInteger(null, dummy);
    }

    @Test
    public void toAtomicLong_NullSource_throwsNPE() {
        Converter dummy = mock(Converter.class);
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toAtomicLong(null, dummy);
    }

    @Test
    public void toCharacter_NullSource_throwsNPE() {
        Converter dummy = mockConverterWithChars('T', 'F');
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toCharacter(null, dummy);
    }

    @Test
    public void toBigDecimal_NullSource_throwsNPE() {
        Converter dummy = mock(Converter.class);
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toBigDecimal(null, dummy);
    }

    @Test
    public void toBigInteger_NullSource_throwsNPE() {
        Converter dummy = mock(Converter.class);
        thrown.expect(NullPointerException.class);
        AtomicBooleanConversions.toBigInteger(null, dummy);
    }
}
