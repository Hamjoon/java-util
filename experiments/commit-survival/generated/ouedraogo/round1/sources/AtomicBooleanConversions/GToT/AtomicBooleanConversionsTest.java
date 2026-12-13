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
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link AtomicBooleanConversions}.
 *
 * The tests are written in the same package as the class under test so that
 * package‑private static conversion methods are directly accessible.
 *
 * Test strategy:
 * 1. Verify normal conversion for both {@code true} and {@code false} values.
 * 2. Verify that a new instance is returned where appropriate (e.g. {@code AtomicBoolean},
 *    {@code AtomicInteger}, {@code AtomicLong}).
 * 3. Verify behaviour when {@code from} is {@code null} – a {@link NullPointerException}
 *    is expected because the method dereferences the casted {@code AtomicBoolean}.
 * 4. Verify behaviour when {@code from} is of an incompatible type – a
 *    {@link ClassCastException} is expected.
 * 5. Verify {@code toCharacter} respects the {@link ConverterOptions} configuration.
 */
public class AtomicBooleanConversionsTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    private static Converter mockConverterWithChars(char trueChar, char falseChar) {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.trueChar()).thenReturn(trueChar);
        Mockito.when(options.falseChar()).thenReturn(falseChar);
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    /* --------------------------------------------------------------------- */
    /* toByte                                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToByteTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        Byte result = AtomicBooleanConversions.toByte(src, null);
        assertEquals(CommonValues.BYTE_ONE, result);
    }

    @Test
    public void testToByteFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        Byte result = AtomicBooleanConversions.toByte(src, null);
        assertEquals(CommonValues.BYTE_ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteNullFrom() {
        AtomicBooleanConversions.toByte(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteInvalidFrom() {
        AtomicBooleanConversions.toByte(Boolean.TRUE, null);
    }

    /* --------------------------------------------------------------------- */
    /* toShort                                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToShortTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        Short result = AtomicBooleanConversions.toShort(src, null);
        assertEquals(CommonValues.SHORT_ONE, result);
    }

    @Test
    public void testToShortFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        Short result = AtomicBooleanConversions.toShort(src, null);
        assertEquals(CommonValues.SHORT_ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToShortNullFrom() {
        AtomicBooleanConversions.toShort(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToShortInvalidFrom() {
        AtomicBooleanConversions.toShort("not an AtomicBoolean", null);
    }

    /* --------------------------------------------------------------------- */
    /* toInt                                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToIntTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        Integer result = AtomicBooleanConversions.toInt(src, null);
        assertEquals(CommonValues.INTEGER_ONE, result);
    }

    @Test
    public void testToIntFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        Integer result = AtomicBooleanConversions.toInt(src, null);
        assertEquals(CommonValues.INTEGER_ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToIntNullFrom() {
        AtomicBooleanConversions.toInt(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToIntInvalidFrom() {
        AtomicBooleanConversions.toInt(123, null);
    }

    /* --------------------------------------------------------------------- */
    /* toLong                                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToLongTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        Long result = AtomicBooleanConversions.toLong(src, null);
        assertEquals(CommonValues.LONG_ONE, result);
    }

    @Test
    public void testToLongFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        Long result = AtomicBooleanConversions.toLong(src, null);
        assertEquals(CommonValues.LONG_ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNullFrom() {
        AtomicBooleanConversions.toLong(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToLongInvalidFrom() {
        AtomicBooleanConversions.toLong(new Object(), null);
    }

    /* --------------------------------------------------------------------- */
    /* toFloat                                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToFloatTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        Float result = AtomicBooleanConversions.toFloat(src, null);
        assertEquals(CommonValues.FLOAT_ONE, result);
    }

    @Test
    public void testToFloatFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        Float result = AtomicBooleanConversions.toFloat(src, null);
        assertEquals(CommonValues.FLOAT_ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToFloatNullFrom() {
        AtomicBooleanConversions.toFloat(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToFloatInvalidFrom() {
        AtomicBooleanConversions.toFloat(Boolean.FALSE, null);
    }

    /* --------------------------------------------------------------------- */
    /* toDouble                                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToDoubleTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        Double result = AtomicBooleanConversions.toDouble(src, null);
        assertEquals(CommonValues.DOUBLE_ONE, result);
    }

    @Test
    public void testToDoubleFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        Double result = AtomicBooleanConversions.toDouble(src, null);
        assertEquals(CommonValues.DOUBLE_ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNullFrom() {
        AtomicBooleanConversions.toDouble(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToDoubleInvalidFrom() {
        AtomicBooleanConversions.toDouble(3.14, null);
    }

    /* --------------------------------------------------------------------- */
    /* toBoolean                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToBooleanTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        boolean result = AtomicBooleanConversions.toBoolean(src, null);
        assertTrue(result);
    }

    @Test
    public void testToBooleanFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        boolean result = AtomicBooleanConversions.toBoolean(src, null);
        assertFalse(result);
    }

    @Test(expected = NullPointerException.class)
    public void testToBooleanNullFrom() {
        AtomicBooleanConversions.toBoolean(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToBooleanInvalidFrom() {
        AtomicBooleanConversions.toBoolean("true", null);
    }

    /* --------------------------------------------------------------------- */
    /* toAtomicBoolean                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToAtomicBooleanTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(src, null);
        assertNotSame(src, result);
        assertTrue(result.get());
    }

    @Test
    public void testToAtomicBooleanFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(src, null);
        assertNotSame(src, result);
        assertFalse(result.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBooleanNullFrom() {
        AtomicBooleanConversions.toAtomicBoolean(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicBooleanInvalidFrom() {
        AtomicBooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
    }

    /* --------------------------------------------------------------------- */
    /* toAtomicInteger                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToAtomicIntegerTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(src, null);
        assertEquals(1, result.get());
    }

    @Test
    public void testToAtomicIntegerFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(src, null);
        assertEquals(0, result.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNullFrom() {
        AtomicBooleanConversions.toAtomicInteger(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerInvalidFrom() {
        AtomicBooleanConversions.toAtomicInteger(42, null);
    }

    /* --------------------------------------------------------------------- */
    /* toAtomicLong                                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToAtomicLongTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(src, null);
        assertEquals(1L, result.get());
    }

    @Test
    public void testToAtomicLongFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(src, null);
        assertEquals(0L, result.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNullFrom() {
        AtomicBooleanConversions.toAtomicLong(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongInvalidFrom() {
        AtomicBooleanConversions.toAtomicLong("nope", null);
    }

    /* --------------------------------------------------------------------- */
    /* toCharacter                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToCharacterTrueUsesTrueChar() {
        Converter converter = mockConverterWithChars('Y', 'N');
        AtomicBoolean src = new AtomicBoolean(true);
        Character result = AtomicBooleanConversions.toCharacter(src, converter);
        assertEquals(Character.valueOf('Y'), result);
    }

    @Test
    public void testToCharacterFalseUsesFalseChar() {
        Converter converter = mockConverterWithChars('T', 'F');
        AtomicBoolean src = new AtomicBoolean(false);
        Character result = AtomicBooleanConversions.toCharacter(src, converter);
        assertEquals(Character.valueOf('F'), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacterNullFrom() {
        Converter converter = mockConverterWithChars('1', '0');
        AtomicBooleanConversions.toCharacter(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacterInvalidFrom() {
        Converter converter = mockConverterWithChars('1', '0');
        AtomicBooleanConversions.toCharacter(Boolean.TRUE, converter);
    }

    /* --------------------------------------------------------------------- */
    /* toBigDecimal                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToBigDecimalTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(src, null);
        assertEquals(BigDecimal.ONE, result);
    }

    @Test
    public void testToBigDecimalFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(src, null);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNullFrom() {
        AtomicBooleanConversions.toBigDecimal(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalInvalidFrom() {
        AtomicBooleanConversions.toBigDecimal("true", null);
    }

    /* --------------------------------------------------------------------- */
    /* toBigInteger (public)                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToBigIntegerTrue() {
        AtomicBoolean src = new AtomicBoolean(true);
        BigInteger result = AtomicBooleanConversions.toBigInteger(src, null);
        assertEquals(BigInteger.ONE, result);
    }

    @Test
    public void testToBigIntegerFalse() {
        AtomicBoolean src = new AtomicBoolean(false);
        BigInteger result = AtomicBooleanConversions.toBigInteger(src, null);
        assertEquals(BigInteger.ZERO, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNullFrom() {
        AtomicBooleanConversions.toBigInteger(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigIntegerInvalidFrom() {
        AtomicBooleanConversions.toBigInteger(Boolean.FALSE, null);
    }
}
