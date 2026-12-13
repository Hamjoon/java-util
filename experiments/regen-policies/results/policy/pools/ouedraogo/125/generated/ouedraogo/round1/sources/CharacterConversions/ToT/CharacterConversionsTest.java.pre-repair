package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Comprehensive JUnit‑4 test suite for {@link CharacterConversions}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Typical conversions for each method.</li>
 *   <li>Edge cases such as overflow, null values and maximum {@code char} value.</li>
 *   <li>Error scenarios – ensuring a {@code ClassCastException} is thrown when the source
 *       object is not a {@link Character} (the only type the conversion methods accept).</li>
 * </ul>
 *
 * <p>All conversion methods accept a {@link Converter} argument, but the current implementation
 * does not use it.  A minimal {@code Converter} instance is created once and reused.</p>
 */
public class CharacterConversionsTest {

    // The conversion methods ignore the Converter, but they require a non‑null instance.
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /* -------------------------------------------------
     *  toString()
     * ------------------------------------------------- */

    @Test
    public void testToString_WithNonNullObject() {
        Character from = 'Z';
        String result = CharacterConversions.toString(from, CONVERTER);
        assertEquals("Z", result);
    }

    @Test
    public void testToString_WithNull() {
        String result = CharacterConversions.toString(null, CONVERTER);
        // "" + null yields the string "null"
        assertEquals("null", result);
    }

    /* -------------------------------------------------
     *  toBoolean()
     * ------------------------------------------------- */

    @Test
    public void testToBoolean_TrueValues() {
        char[] trueChars = {'t', 'T', '1', 'y', 'Y', 1};
        for (char c : trueChars) {
            assertTrue("Expected true for char: " + c,
                    CharacterConversions.toBoolean(c, CONVERTER));
        }
    }

    @Test
    public void testToBoolean_FalseValues() {
        // Any character not listed as true must be false
        char[] falseChars = {'f', 'F', '0', 'n', 'N', 'a', 'Z', 0, 2, ' '};
        for (char c : falseChars) {
            assertFalse("Expected false for char: " + c,
                    CharacterConversions.toBoolean(c, CONVERTER));
        }
    }

    /* -------------------------------------------------
     *  Numeric primitive conversions
     * ------------------------------------------------- */

    @Test
    public void testToByte_NormalAndOverflow() {
        // 'A' = 65 fits in a byte
        assertEquals((byte) 65, CharacterConversions.toByte('A', CONVERTER));

        // Char value 200 (0x00C8) overflows a signed byte -> -56
        assertEquals((byte) -56, CharacterConversions.toByte((char) 200, CONVERTER));
    }

    @Test
    public void testToShort() {
        // 'Ω' = 937 (Greek capital omega)
        assertEquals((short) 937, CharacterConversions.toShort('Ω', CONVERTER));
    }

    @Test
    public void testToInt() {
        // '漢' = 28450
        assertEquals(28450, CharacterConversions.toInt('漢', CONVERTER));
    }

    @Test
    public void testToLong() {
        // Max char value 0xFFFF = 65535
        assertEquals(65535L, CharacterConversions.toLong('\uFFFF', CONVERTER));
    }

    @Test
    public void testToFloat() {
        // 'b' = 98
        assertEquals(98.0f, CharacterConversions.toFloat('b', CONVERTER), 0.0f);
    }

    @Test
    public void testToDouble() {
        // '\u0001' = 1
        assertEquals(1.0d, CharacterConversions.toDouble('\u0001', CONVERTER), 0.0d);
    }

    /* -------------------------------------------------
     *  Atomic wrappers
     * ------------------------------------------------- */

    @Test
    public void testToAtomicInteger() {
        AtomicInteger ai = CharacterConversions.toAtomicInteger('C', CONVERTER);
        assertEquals(67, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong al = CharacterConversions.toAtomicLong('µ', CONVERTER); // µ = 181
        assertEquals(181L, al.get());
    }

    @Test
    public void testToAtomicBoolean_TrueAndFalse() {
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean('Y', CONVERTER);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean('n', CONVERTER);
        assertFalse(abFalse.get());
    }

    /* -------------------------------------------------
     *  BigInteger / BigDecimal
     * ------------------------------------------------- */

    @Test
    public void testToBigInteger() {
        BigInteger bi = CharacterConversions.toBigInteger('Δ', CONVERTER); // Δ = 916
        assertEquals(BigInteger.valueOf(916L), bi);
    }

    @Test
    public void testToBigDecimal() {
        BigDecimal bd = CharacterConversions.toBigDecimal('\u00A9', CONVERTER); // © = 169
        assertEquals(BigDecimal.valueOf(169L), bd);
    }

    /* -------------------------------------------------
     *  Error handling – non‑Character source
     * ------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testToInt_WithInvalidSourceThrowsException() {
        // Passing an Integer (or any non‑Character) should cause a ClassCastException
        CharacterConversions.toInt(Integer.valueOf(123), CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToBoolean_WithInvalidSourceThrowsException() {
        CharacterConversions.toBoolean("true", CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicBoolean_WithInvalidSourceThrowsException() {
        CharacterConversions.toAtomicBoolean(Boolean.TRUE, CONVERTER);
    }
}
