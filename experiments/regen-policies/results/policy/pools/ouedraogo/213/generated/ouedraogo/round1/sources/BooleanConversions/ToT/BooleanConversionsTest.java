package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link BooleanConversions}.
 *
 * Covers:
 * <ul>
 *   <li>Conversion of {@code true} and {@code false} for every supported target type.</li>
 *   <li>Null source handling (should throw {@link NullPointerException}).</li>
 *   <li>Invalid source type handling (should throw {@link ClassCastException}).</li>
 * </ul>
 *
 * The {@link Converter} instance is created with default {@link ConverterOptions}
 * (the default constructor is assumed to exist). The {@code trueChar()} and
 * {@code falseChar()} values are used directly from the options instance to
 * verify {@code toCharacter}.
 */
public class BooleanConversionsTest {

    // ----------------------------------------------------------------------
    // Helper objects shared by many tests
    // ----------------------------------------------------------------------
    private final ConverterOptions defaultOptions = new ConverterOptions(); // assumes a public no‑arg ctor
    private final Converter defaultConverter = new Converter(defaultOptions);

    // ----------------------------------------------------------------------
    // toByte
    // ----------------------------------------------------------------------
    @Test
    public void toByte_true_returnsOne() {
        Byte result = BooleanConversions.toByte(Boolean.TRUE, defaultConverter);
        assertEquals(Byte.valueOf((byte) 1), result);
    }

    @Test
    public void toByte_false_returnsZero() {
        Byte result = BooleanConversions.toByte(Boolean.FALSE, defaultConverter);
        assertEquals(Byte.valueOf((byte) 0), result);
    }

    @Test(expected = NullPointerException.class)
    public void toByte_null_throwsNPE() {
        BooleanConversions.toByte(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toByte_wrongType_throwsCCE() {
        BooleanConversions.toByte("not a boolean", defaultConverter);
    }

    // ----------------------------------------------------------------------
    // toShort
    // ----------------------------------------------------------------------
    @Test
    public void toShort_true_returnsOne() {
        Short result = BooleanConversions.toShort(Boolean.TRUE, defaultConverter);
        assertEquals(Short.valueOf((short) 1), result);
    }

    @Test
    public void toShort_false_returnsZero() {
        Short result = BooleanConversions.toShort(Boolean.FALSE, defaultConverter);
        assertEquals(Short.valueOf((short) 0), result);
    }

    @Test(expected = NullPointerException.class)
    public void toShort_null_throwsNPE() {
        BooleanConversions.toShort(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toShort_wrongType_throwsCCE() {
        BooleanConversions.toShort(123, defaultConverter);
    }

    // ----------------------------------------------------------------------
    // toInt
    // ----------------------------------------------------------------------
    @Test
    public void toInt_true_returnsOne() {
        Integer result = BooleanConversions.toInt(Boolean.TRUE, defaultConverter);
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void toInt_false_returnsZero() {
        Integer result = BooleanConversions.toInt(Boolean.FALSE, defaultConverter);
        assertEquals(Integer.valueOf(0), result);
    }

    @Test(expected = NullPointerException.class)
    public void toInt_null_throwsNPE() {
        BooleanConversions.toInt(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toInt_wrongType_throwsCCE() {
        BooleanConversions.toInt(new Object(), defaultConverter);
    }

    // ----------------------------------------------------------------------
    // toAtomicInteger
    // ----------------------------------------------------------------------
    @Test
    public void toAtomicInteger_true_returnsOne() {
        AtomicInteger ai = BooleanConversions.toAtomicInteger(Boolean.TRUE, defaultConverter);
        assertEquals(1, ai.get());
    }

    @Test
    public void toAtomicInteger_false_returnsZero() {
        AtomicInteger ai = BooleanConversions.toAtomicInteger(Boolean.FALSE, defaultConverter);
        assertEquals(0, ai.get());
    }

    @Test(expected = NullPointerException.class)
    public void toAtomicInteger_null_throwsNPE() {
        BooleanConversions.toAtomicInteger(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicInteger_wrongType_throwsCCE() {
        BooleanConversions.toAtomicInteger(42L, defaultConverter);
    }

    // ----------------------------------------------------------------------
    // toAtomicLong
    // ----------------------------------------------------------------------
    @Test
    public void toAtomicLong_true_returnsOne() {
        AtomicLong al = BooleanConversions.toAtomicLong(Boolean.TRUE, defaultConverter);
        assertEquals(1L, al.get());
    }

    @Test
    public void toAtomicLong_false_returnsZero() {
        AtomicLong al = BooleanConversions.toAtomicLong(Boolean.FALSE, defaultConverter);
        assertEquals(0L, al.get());
    }

    @Test(expected = NullPointerException.class)
    public void toAtomicLong_null_throwsNPE() {
        BooleanConversions.toAtomicLong(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicLong_wrongType_throwsCCE() {
        BooleanConversions.toAtomicLong(new Object(), defaultConverter);
    }

    // ----------------------------------------------------------------------
    // toAtomicBoolean
    // ----------------------------------------------------------------------
    @Test
    public void toAtomicBoolean_true_returnsTrue() {
        AtomicBoolean ab = BooleanConversions.toAtomicBoolean(Boolean.TRUE, defaultConverter);
        assertTrue(ab.get());
    }

    @Test
    public void toAtomicBoolean_false_returnsFalse() {
        AtomicBoolean ab = BooleanConversions.toAtomicBoolean(Boolean.FALSE, defaultConverter);
        assertFalse(ab.get());
    }

    @Test(expected = NullPointerException.class)
    public void toAtomicBoolean_null_throwsNPE() {
        BooleanConversions.toAtomicBoolean(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicBoolean_wrongType_throwsCCE() {
        BooleanConversions.toAtomicBoolean(0, defaultConverter);
    }

    // ----------------------------------------------------------------------
    // toLong
    // ----------------------------------------------------------------------
    @Test
    public void toLong_true_returnsOne() {
        Long result = BooleanConversions.toLong(Boolean.TRUE, defaultConverter);
        assertEquals(Long.valueOf(1L), result);
    }

    @Test
    public void toLong_false_returnsZero() {
        Long result = BooleanConversions.toLong(Boolean.FALSE, defaultConverter);
        assertEquals(Long.valueOf(0L), result);
    }

    @Test(expected = NullPointerException.class)
    public void toLong_null_throwsNPE() {
        BooleanConversions.toLong(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toLong_wrongType_throwsCCE() {
        BooleanConversions.toLong(Boolean.TRUE.toString(), defaultConverter);
    }

    // ----------------------------------------------------------------------
    // toBigDecimal
    // ----------------------------------------------------------------------
    @Test
    public void toBigDecimal_true_returnsOne() {
        BigDecimal bd = BooleanConversions.toBigDecimal(Boolean.TRUE, defaultConverter);
        assertEquals(BigDecimal.ONE, bd);
    }

    @Test
    public void toBigDecimal_false_returnsZero() {
        BigDecimal bd = BooleanConversions.toBigDecimal(Boolean.FALSE, defaultConverter);
        assertEquals(BigDecimal.ZERO, bd);
    }

    @Test(expected = NullPointerException.class)
    public void toBigDecimal_null_throwsNPE() {
        BooleanConversions.toBigDecimal(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toBigDecimal_wrongType_throwsCCE() {
        BooleanConversions.toBigDecimal(123, defaultConverter);
    }

    // ----------------------------------------------------------------------
    // toBigInteger
    // ----------------------------------------------------------------------
    @Test
    public void toBigInteger_true_returnsOne() {
        BigInteger bi = BooleanConversions.toBigInteger(Boolean.TRUE, defaultConverter);
        assertEquals(BigInteger.ONE, bi);
    }

    @Test
    public void toBigInteger_false_returnsZero() {
        BigInteger bi = BooleanConversions.toBigInteger(Boolean.FALSE, defaultConverter);
        assertEquals(BigInteger.ZERO, bi);
    }

    @Test(expected = NullPointerException.class)
    public void toBigInteger_null_throwsNPE() {
        BooleanConversions.toBigInteger(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toBigInteger_wrongType_throwsCCE() {
        BooleanConversions.toBigInteger(new Object(), defaultConverter);
    }

    // ----------------------------------------------------------------------
    // toFloat
    // ----------------------------------------------------------------------
    @Test
    public void toFloat_true_returnsOne() {
        Float f = BooleanConversions.toFloat(Boolean.TRUE, defaultConverter);
        assertEquals(Float.valueOf(1.0f), f);
    }

    @Test
    public void toFloat_false_returnsZero() {
        Float f = BooleanConversions.toFloat(Boolean.FALSE, defaultConverter);
        assertEquals(Float.valueOf(0.0f), f);
    }

    @Test(expected = NullPointerException.class)
    public void toFloat_null_throwsNPE() {
        BooleanConversions.toFloat(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toFloat_wrongType_throwsCCE() {
        BooleanConversions.toFloat(Boolean.TRUE, null); // null converter is still a ClassCastException on cast to Boolean
    }

    // ----------------------------------------------------------------------
    // toDouble
    // ----------------------------------------------------------------------
    @Test
    public void toDouble_true_returnsOne() {
        Double d = BooleanConversions.toDouble(Boolean.TRUE, defaultConverter);
        assertEquals(Double.valueOf(1.0d), d);
    }

    @Test
    public void toDouble_false_returnsZero() {
        Double d = BooleanConversions.toDouble(Boolean.FALSE, defaultConverter);
        assertEquals(Double.valueOf(0.0d), d);
    }

    @Test(expected = NullPointerException.class)
    public void toDouble_null_throwsNPE() {
        BooleanConversions.toDouble(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toDouble_wrongType_throwsCCE() {
        BooleanConversions.toDouble("true", defaultConverter);
    }

    // ----------------------------------------------------------------------
    // toCharacter
    // ----------------------------------------------------------------------
    @Test
    public void toCharacter_true_returnsConfiguredTrueChar() {
        char expected = defaultOptions.trueChar();
        char actual = BooleanConversions.toCharacter(Boolean.TRUE, defaultConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void toCharacter_false_returnsConfiguredFalseChar() {
        char expected = defaultOptions.falseChar();
        char actual = BooleanConversions.toCharacter(Boolean.FALSE, defaultConverter);
        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void toCharacter_null_throwsNPE() {
        BooleanConversions.toCharacter(null, defaultConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toCharacter_wrongType_throwsCCE() {
        BooleanConversions.toCharacter(123, defaultConverter);
    }
}
