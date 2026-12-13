package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Comprehensive JUnit‑4 test suite for {@link BooleanConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal conversion for {@code true} and {@code false} values.</li>
 *   <li>Edge cases – {@code null} input (should throw {@link NullPointerException}).</li>
 *   <li>Invalid type input (should throw {@link ClassCastException}).</li>
 *   <li>Special handling of {@link ConverterOptions} in {@code toCharacter}.</li>
 * </ul>
 *
 * The test class resides in the same package as {@code BooleanConversions}
 * so it can access the package‑private static methods directly.
 */
public class BooleanConversionsTest {

    // -----------------------------------------------------------------
    // Helper methods for the common error‑scenario assertions
    // -----------------------------------------------------------------
    private void assertThrowsNullPointer(Runnable r) {
        try {
            r.run();
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // success
        }
    }

    private void assertThrowsClassCast(Runnable r) {
        try {
            r.run();
            fail("Expected ClassCastException");
        } catch (ClassCastException expected) {
            // success
        }
    }

    // -----------------------------------------------------------------
    // toByte
    // -----------------------------------------------------------------
    @Test
    public void testToByteTrueAndFalse() {
        assertEquals(CommonValues.BYTE_ONE, BooleanConversions.toByte(Boolean.TRUE, null));
        assertEquals(CommonValues.BYTE_ZERO, BooleanConversions.toByte(Boolean.FALSE, null));
    }

    @Test
    public void testToByteNullAndInvalid() {
        assertThrowsNullPointer(() -> BooleanConversions.toByte(null, null));
        assertThrowsClassCast(() -> BooleanConversions.toByte("not a boolean", null));
    }

    // -----------------------------------------------------------------
    // toShort
    // -----------------------------------------------------------------
    @Test
    public void testToShortTrueAndFalse() {
        assertEquals(CommonValues.SHORT_ONE, BooleanConversions.toShort(Boolean.TRUE, null));
        assertEquals(CommonValues.SHORT_ZERO, BooleanConversions.toShort(Boolean.FALSE, null));
    }

    @Test
    public void testToShortNullAndInvalid() {
        assertThrowsNullPointer(() -> BooleanConversions.toShort(null, null));
        assertThrowsClassCast(() -> BooleanConversions.toShort(123, null));
    }

    // -----------------------------------------------------------------
    // toInt
    // -----------------------------------------------------------------
    @Test
    public void testToIntTrueAndFalse() {
        assertEquals(CommonValues.INTEGER_ONE, BooleanConversions.toInt(Boolean.TRUE, null));
        assertEquals(CommonValues.INTEGER_ZERO, BooleanConversions.toInt(Boolean.FALSE, null));
    }

    @Test
    public void testToIntNullAndInvalid() {
        assertThrowsNullPointer(() -> BooleanConversions.toInt(null, null));
        assertThrowsClassCast(() -> BooleanConversions.toInt(new Object(), null));
    }

    // -----------------------------------------------------------------
    // toAtomicInteger
    // -----------------------------------------------------------------
    @Test
    public void testToAtomicIntegerTrueAndFalse() {
        AtomicInteger aiTrue = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        AtomicInteger aiFalse = BooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertEquals(1, aiTrue.get());
        assertEquals(0, aiFalse.get());
    }

    @Test
    public void testToAtomicIntegerNullAndInvalid() {
        assertThrowsNullPointer(() -> BooleanConversions.toAtomicInteger(null, null));
        assertThrowsClassCast(() -> BooleanConversions.toAtomicInteger(45L, null));
    }

    // -----------------------------------------------------------------
    // toAtomicLong
    // -----------------------------------------------------------------
    @Test
    public void testToAtomicLongTrueAndFalse() {
        AtomicLong alTrue = BooleanConversions.toAtomicLong(Boolean.TRUE, null);
        AtomicLong alFalse = BooleanConversions.toAtomicLong(Boolean.FALSE, null);
        assertEquals(1L, alTrue.get());
        assertEquals(0L, alFalse.get());
    }

    @Test
    public void testToAtomicLongNullAndInvalid() {
        assertThrowsNullPointer(() -> BooleanConversions.toAtomicLong(null, null));
        assertThrowsClassCast(() -> BooleanConversions.toAtomicLong(Boolean.TRUE.toString(), null));
    }

    // -----------------------------------------------------------------
    // toAtomicBoolean
    // -----------------------------------------------------------------
    @Test
    public void testToAtomicBooleanTrueAndFalse() {
        AtomicBoolean abTrue = BooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        AtomicBoolean abFalse = BooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertTrue(abTrue.get());
        assertFalse(abFalse.get());
    }

    @Test
    public void testToAtomicBooleanNullAndInvalid() {
        assertThrowsNullPointer(() -> BooleanConversions.toAtomicBoolean(null, null));
        assertThrowsClassCast(() -> BooleanConversions.toAtomicBoolean(0, null));
    }

    // -----------------------------------------------------------------
    // toLong
    // -----------------------------------------------------------------
    @Test
    public void testToLongTrueAndFalse() {
        assertEquals(CommonValues.LONG_ONE, BooleanConversions.toLong(Boolean.TRUE, null));
        assertEquals(CommonValues.LONG_ZERO, BooleanConversions.toLong(Boolean.FALSE, null));
    }

    @Test
    public void testToLongNullAndInvalid() {
        assertThrowsNullPointer(() -> BooleanConversions.toLong(null, null));
        assertThrowsClassCast(() -> BooleanConversions.toLong(new int[]{1,2,3}, null));
    }

    // -----------------------------------------------------------------
    // toBigDecimal
    // -----------------------------------------------------------------
    @Test
    public void testToBigDecimalTrueAndFalse() {
        assertEquals(BigDecimal.ONE, BooleanConversions.toBigDecimal(Boolean.TRUE, null));
        assertEquals(BigDecimal.ZERO, BooleanConversions.toBigDecimal(Boolean.FALSE, null));
    }

    @Test
    public void testToBigDecimalNullAndInvalid() {
        assertThrowsNullPointer(() -> BooleanConversions.toBigDecimal(null, null));
        assertThrowsClassCast(() -> BooleanConversions.toBigDecimal('c', null));
    }

    // -----------------------------------------------------------------
    // toBigInteger
    // -----------------------------------------------------------------
    @Test
    public void testToBigIntegerTrueAndFalse() {
        assertEquals(BigInteger.ONE, BooleanConversions.toBigInteger(Boolean.TRUE, null));
        assertEquals(BigInteger.ZERO, BooleanConversions.toBigInteger(Boolean.FALSE, null));
    }

    @Test
    public void testToBigIntegerNullAndInvalid() {
        assertThrowsNullPointer(() -> BooleanConversions.toBigInteger(null, null));
        assertThrowsClassCast(() -> BooleanConversions.toBigInteger(3.14, null));
    }

    // -----------------------------------------------------------------
    // toFloat
    // -----------------------------------------------------------------
    @Test
    public void testToFloatTrueAndFalse() {
        assertEquals(CommonValues.FLOAT_ONE, BooleanConversions.toFloat(Boolean.TRUE, null));
        assertEquals(CommonValues.FLOAT_ZERO, BooleanConversions.toFloat(Boolean.FALSE, null));
    }

    @Test
    public void testToFloatNullAndInvalid() {
        assertThrowsNullPointer(() -> BooleanConversions.toFloat(null, null));
        assertThrowsClassCast(() -> BooleanConversions.toFloat(Boolean.TRUE ? 1 : 0, null));
    }

    // -----------------------------------------------------------------
    // toDouble
    // -----------------------------------------------------------------
    @Test
    public void testToDoubleTrueAndFalse() {
        assertEquals(CommonValues.DOUBLE_ONE, BooleanConversions.toDouble(Boolean.TRUE, null));
        assertEquals(CommonValues.DOUBLE_ZERO, BooleanConversions.toDouble(Boolean.FALSE, null));
    }

    @Test
    public void testToDoubleNullAndInvalid() {
        assertThrowsNullPointer(() -> BooleanConversions.toDouble(null, null));
        assertThrowsClassCast(() -> BooleanConversions.toDouble(new Object(), null));
    }

    // -----------------------------------------------------------------
    // toCharacter
    // -----------------------------------------------------------------
    @Test
    public void testToCharacterTrueAndFalse() {
        // Use a real Converter with default options.
        ConverterOptions options = new ConverterOptions(); // assumes a public no‑arg ctor
        Converter converter = new Converter(options);

        char expectedTrue = options.trueChar();
        char expectedFalse = options.falseChar();

        assertEquals(expectedTrue, BooleanConversions.toCharacter(Boolean.TRUE, converter));
        assertEquals(expectedFalse, BooleanConversions.toCharacter(Boolean.FALSE, converter));
    }

    @Test
    public void testToCharacterNullAndInvalid() {
        Converter converter = new Converter(new ConverterOptions());

        assertThrowsNullPointer(() -> BooleanConversions.toCharacter(null, converter));
        assertThrowsClassCast(() -> BooleanConversions.toCharacter("yes", converter));
    }
}
