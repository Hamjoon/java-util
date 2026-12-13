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
import org.mockito.Mockito;

/**
 * Test suite for {@link AtomicBooleanConversions}.
 *
 * This file follows the steps requested:
 * 1. List all static methods (the only public one is {@code toBigInteger};
 *    the rest are package‑private but are accessible because the test resides in the same package).
 * 2. Provide a basic test for each conversion (true → 1 / false → 0, etc.).
 * 3. Identify edge‑case / exception scenarios (null arguments, wrong type, null {@code Converter},
 *    custom {@code ConverterOptions} for {@code toCharacter}).
 * 4. Add explicit tests for those edge cases.
 * 5. Merge everything into a single JUnit‑4 test class.
 */
public class AtomicBooleanConversionsTest {

    /* ----------------------------------------------------------------------
     * 1. Public / package‑private methods in AtomicBooleanConversions
     * ---------------------------------------------------------------------- */
    // package‑private static Byte   toByte(Object from, Converter converter)
    // package‑private static Short  toShort(Object from, Converter converter)
    // package‑private static Integer toInt(Object from, Converter converter)
    // package‑private static Long    toLong(Object from, Converter converter)
    // package‑private static Float   toFloat(Object from, Converter converter)
    // package‑private static Double  toDouble(Object from, Converter converter)
    // package‑private static boolean toBoolean(Object from, Converter converter)
    // package‑private static AtomicBoolean toAtomicBoolean(Object from, Converter converter)
    // package‑private static AtomicInteger toAtomicInteger(Object from, Converter converter)
    // package‑private static AtomicLong    toAtomicLong(Object from, Converter converter)
    // package‑private static Character     toCharacter(Object from, Converter converter)
    // package‑private static BigDecimal    toBigDecimal(Object from, Converter converter)
    // public         static BigInteger    toBigInteger(Object from, Converter converter)

    /* ----------------------------------------------------------------------
     * Helper – a minimal Converter that delegates to a mocked ConverterOptions.
     * ---------------------------------------------------------------------- */
    private static Converter createConverterWithChars(char trueChar, char falseChar) {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.trueChar()).thenReturn(trueChar);
        Mockito.when(options.falseChar()).thenReturn(falseChar);
        return new Converter(options);
    }

    /* ----------------------------------------------------------------------
     * 2. Basic functionality tests (true → 1 / false → 0, etc.)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToByte() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        assertEquals(Byte.valueOf((byte) 1), AtomicBooleanConversions.toByte(trueAb, null));
        assertEquals(Byte.valueOf((byte) 0), AtomicBooleanConversions.toByte(falseAb, null));
    }

    @Test
    public void testToShort() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        assertEquals(Short.valueOf((short) 1), AtomicBooleanConversions.toShort(trueAb, null));
        assertEquals(Short.valueOf((short) 0), AtomicBooleanConversions.toShort(falseAb, null));
    }

    @Test
    public void testToInt() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        assertEquals(Integer.valueOf(1), AtomicBooleanConversions.toInt(trueAb, null));
        assertEquals(Integer.valueOf(0), AtomicBooleanConversions.toInt(falseAb, null));
    }

    @Test
    public void testToLong() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        assertEquals(Long.valueOf(1L), AtomicBooleanConversions.toLong(trueAb, null));
        assertEquals(Long.valueOf(0L), AtomicBooleanConversions.toLong(falseAb, null));
    }

    @Test
    public void testToFloat() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        assertEquals(Float.valueOf(1.0f), AtomicBooleanConversions.toFloat(trueAb, null));
        assertEquals(Float.valueOf(0.0f), AtomicBooleanConversions.toFloat(falseAb, null));
    }

    @Test
    public void testToDouble() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        assertEquals(Double.valueOf(1.0), AtomicBooleanConversions.toDouble(trueAb, null));
        assertEquals(Double.valueOf(0.0), AtomicBooleanConversions.toDouble(falseAb, null));
    }

    @Test
    public void testToBoolean() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        assertTrue(AtomicBooleanConversions.toBoolean(trueAb, null));
        assertFalse(AtomicBooleanConversions.toBoolean(falseAb, null));
    }

    @Test
    public void testToAtomicBooleanCreatesNewInstance() {
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(source, null);
        assertNotSame(source, result);
        assertEquals(source.get(), result.get());
    }

    @Test
    public void testToAtomicInteger() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        assertEquals(1, AtomicBooleanConversions.toAtomicInteger(trueAb, null).get());
        assertEquals(0, AtomicBooleanConversions.toAtomicInteger(falseAb, null).get());
    }

    @Test
    public void testToAtomicLong() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        assertEquals(1L, AtomicBooleanConversions.toAtomicLong(trueAb, null).get());
        assertEquals(0L, AtomicBooleanConversions.toAtomicLong(falseAb, null).get());
    }

    @Test
    public void testToCharacterUsesConverterOptions() {
        Converter converter = createConverterWithChars('Y', 'N');
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        assertEquals('Y', (char) AtomicBooleanConversions.toCharacter(trueAb, converter));
        assertEquals('N', (char) AtomicBooleanConversions.toCharacter(falseAb, converter));
    }

    @Test
    public void testToBigDecimal() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        assertEquals(BigDecimal.ONE, AtomicBooleanConversions.toBigDecimal(trueAb, null));
        assertEquals(BigDecimal.ZERO, AtomicBooleanConversions.toBigDecimal(falseAb, null));
    }

    @Test
    public void testToBigIntegerPublicMethod() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        assertEquals(BigInteger.ONE, AtomicBooleanConversions.toBigInteger(trueAb, null));
        assertEquals(BigInteger.ZERO, AtomicBooleanConversions.toBigInteger(falseAb, null));
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case / exception scenarios
     * ---------------------------------------------------------------------- */

    // Helper to assert that a method throws NullPointerException when 'from' is null.
    private void assertNullFromThrowsNPE(java.util.function.BiFunction<Object, Converter, ?> method) {
        try {
            method.apply(null, null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    // Helper to assert that a method throws ClassCastException when 'from' is of wrong type.
    private void assertWrongTypeThrowsCCE(java.util.function.BiFunction<Object, Converter, ?> method) {
        try {
            method.apply("not an AtomicBoolean", null);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {
            // expected
        }
    }

    @Test
    public void testNullFromThrowsNPE() {
        // All conversion methods should NPE when 'from' is null because they cast without check.
        assertNullFromThrowsNPE(AtomicBooleanConversions::toByte);
        assertNullFromThrowsNPE(AtomicBooleanConversions::toShort);
        assertNullFromThrowsNPE(AtomicBooleanConversions::toInt);
        assertNullFromThrowsNPE(AtomicBooleanConversions::toLong);
        assertNullFromThrowsNPE(AtomicBooleanConversions::toFloat);
        assertNullFromThrowsNPE(AtomicBooleanConversions::toDouble);
        assertNullFromThrowsNPE(AtomicBooleanConversions::toBoolean);
        assertNullFromThrowsNPE(AtomicBooleanConversions::toAtomicBoolean);
        assertNullFromThrowsNPE(AtomicBooleanConversions::toAtomicInteger);
        assertNullFromThrowsNPE(AtomicBooleanConversions::toAtomicLong);
        assertNullFromThrowsNPE(AtomicBooleanConversions::toCharacter);
        assertNullFromThrowsNPE(AtomicBooleanConversions::toBigDecimal);
        assertNullFromThrowsNPE(AtomicBooleanConversions::toBigInteger);
    }

    @Test
    public void testWrongTypeThrowsClassCastException() {
        // Passing an object that is not an AtomicBoolean must result in ClassCastException.
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toByte);
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toShort);
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toInt);
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toLong);
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toFloat);
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toDouble);
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toBoolean);
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toAtomicBoolean);
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toAtomicInteger);
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toAtomicLong);
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toCharacter);
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toBigDecimal);
        assertWrongTypeThrowsCCE(AtomicBooleanConversions::toBigInteger);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacterNullConverter() {
        // toCharacter dereferences converter.getOptions(); a null converter must NPE.
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBooleanConversions.toCharacter(trueAb, null);
    }

    @Test
    public void testToCharacterNullOptions() {
        // If converter returns null options, a NPE should be thrown when accessing trueChar/falseChar.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(null);
        AtomicBoolean trueAb = new AtomicBoolean(true);
        try {
            AtomicBooleanConversions.toCharacter(trueAb, converter);
            fail("Expected NullPointerException due to null ConverterOptions");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    /* ----------------------------------------------------------------------
     * 4. Additional sanity checks (e.g., immutability of returned atomic types)
     * ---------------------------------------------------------------------- */
    @Test
    public void testAtomicIntegerIsIndependent() {
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicInteger ai = AtomicBooleanConversions.toAtomicInteger(source, null);
        ai.incrementAndGet(); // change the returned instance
        // original source must stay unchanged
        assertTrue(source.get());
    }

    @Test
    public void testAtomicLongIsIndependent() {
        AtomicBoolean source = new AtomicBoolean(false);
        AtomicLong al = AtomicBooleanConversions.toAtomicLong(source, null);
        al.incrementAndGet();
        assertFalse(source.get());
    }
}
