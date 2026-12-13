package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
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
 * JUnit‑4 test suite for {@link CharacterConversions}.
 *
 * The class under test is package‑private, therefore the test class lives in the same package
 * so that it can access the static methods directly.
 *
 * The tests are split into two logical groups:
 *
 * 1. **Happy‑path tests** – verify that each conversion returns the expected value for a
 *    typical {@link Character} input.
 *
 * 2. **Edge‑case / exception tests** – verify behaviour when the input is {@code null},
 *    when the input is of an incompatible type, or when the numeric value of the
 *    character exceeds the range of the target primitive type (e.g. byte truncation).
 *
 * A minimal {@link Converter} instance is required for every method call; the
 * implementation of {@code Converter} is not exercised by these tests, so a mock
 * {@link ConverterOptions} is sufficient.
 */
public class CharacterConversionsTest {

    /** Helper to create a dummy {@link Converter} for the static calls. */
    private static Converter dummyConverter() {
        ConverterOptions opts = Mockito.mock(ConverterOptions.class);
        return new Converter(opts);
    }

    /* -------------------------------------------------------------
     *  LIST OF PUBLIC (package‑private) METHODS IN CharacterConversions
     * -------------------------------------------------------------
     *
     * static String          toString(Object from, Converter converter)
     * static boolean         toBoolean(Object from, Converter converter)
     * static byte            toByte(Object from, Converter converter)
     * static short           toShort(Object from, Converter converter)
     * static int             toInt(Object from, Converter converter)
     * static long            toLong(Object from, Converter converter)
     * static float           toFloat(Object from, Converter converter)
     * static double          toDouble(Object from, Converter converter)
     * static AtomicInteger   toAtomicInteger(Object from, Converter converter)
     * static AtomicLong      toAtomicLong(Object from, Converter converter)
     * static AtomicBoolean   toAtomicBoolean(Object from, Converter converter)
     * static BigInteger      toBigInteger(Object from, Converter converter)
     * static BigDecimal      toBigDecimal(Object from, Converter converter)
     */

    /* -----------------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS (happy path)
     * ----------------------------------------------------------------------- */

    @Test
    public void testToString_withObject() {
        Converter c = dummyConverter();
        Object input = new StringBuilder("abc");
        String result = CharacterConversions.toString(input, c);
        assertEquals("abc", result);
    }

    @Test
    public void testToString_withNull() {
        Converter c = dummyConverter();
        String result = CharacterConversions.toString(null, c);
        assertEquals("null", result); // "" + null yields the literal "null"
    }

    @Test
    public void testToBoolean_trueValues() {
        Converter c = dummyConverter();

        // 1) numeric char value 1
        assertTrue(CharacterConversions.toBoolean((char) 1, c));

        // 2) lower‑case 't'
        assertTrue(CharacterConversions.toBoolean('t', c));

        // 3) upper‑case 'T'
        assertTrue(CharacterConversions.toBoolean('T', c));

        // 4) digit '1'
        assertTrue(CharacterConversions.toBoolean('1', c));

        // 5) lower‑case 'y'
        assertTrue(CharacterConversions.toBoolean('y', c));

        // 6) upper‑case 'Y'
        assertTrue(CharacterConversions.toBoolean('Y', c));
    }

    @Test
    public void testToBoolean_falseValues() {
        Converter c = dummyConverter();

        // Any character not in the “true” set should be false
        assertFalse(CharacterConversions.toBoolean('0', c));
        assertFalse(CharacterConversions.toBoolean('f', c));
        assertFalse(CharacterConversions.toBoolean('F', c));
        assertFalse(CharacterConversions.toBoolean('n', c));
        assertFalse(CharacterConversions.toBoolean('N', c));
        assertFalse(CharacterConversions.toBoolean('z', c));
        assertFalse(CharacterConversions.toBoolean(' ', c));
    }

    @Test
    public void testToByte_basic() {
        Converter c = dummyConverter();
        char ch = 0x7F; // 127, fits in a byte
        byte result = CharacterConversions.toByte(ch, c);
        assertEquals((byte) 127, result);
    }

    @Test
    public void testToByte_truncation() {
        Converter c = dummyConverter();
        char ch = 0x01FF; // 511 decimal -> binary 0b111111111
        // Java cast to byte keeps only the low 8 bits: 511 & 0xFF == 0xFF == -1 as signed byte
        byte result = CharacterConversions.toByte(ch, c);
        assertEquals((byte) -1, result);
    }

    @Test
    public void testToShort_basic() {
        Converter c = dummyConverter();
        char ch = 0x1234;
        short result = CharacterConversions.toShort(ch, c);
        assertEquals((short) 0x1234, result);
    }

    @Test
    public void testToInt_basic() {
        Converter c = dummyConverter();
        char ch = 'A';
        int result = CharacterConversions.toInt(ch, c);
        assertEquals((int) 'A', result);
    }

    @Test
    public void testToInt_maxChar() {
        Converter c = dummyConverter();
        char ch = Character.MAX_VALUE; // 0xFFFF = 65535
        int result = CharacterConversions.toInt(ch, c);
        assertEquals(65535, result);
    }

    @Test
    public void testToLong_basic() {
        Converter c = dummyConverter();
        char ch = 0x00AA;
        long result = CharacterConversions.toLong(ch, c);
        assertEquals(0x00AAL, result);
    }

    @Test
    public void testToFloat_basic() {
        Converter c = dummyConverter();
        char ch = 42;
        float result = CharacterConversions.toFloat(ch, c);
        assertEquals(42.0f, result, 0.0f);
    }

    @Test
    public void testToDouble_basic() {
        Converter c = dummyConverter();
        char ch = 12345;
        double result = CharacterConversions.toDouble(ch, c);
        assertEquals(12345.0, result, 0.0);
    }

    @Test
    public void testToAtomicInteger() {
        Converter c = dummyConverter();
        char ch = 250;
        AtomicInteger ai = CharacterConversions.toAtomicInteger(ch, c);
        assertNotNull(ai);
        assertEquals(250, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        Converter c = dummyConverter();
        char ch = 0xABCD;
        AtomicLong al = CharacterConversions.toAtomicLong(ch, c);
        assertNotNull(al);
        assertEquals(0xABCDL, al.get());
    }

    @Test
    public void testToAtomicBoolean_true() {
        Converter c = dummyConverter();
        AtomicBoolean ab = CharacterConversions.toAtomicBoolean('Y', c);
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBoolean_false() {
        Converter c = dummyConverter();
        AtomicBoolean ab = CharacterConversions.toAtomicBoolean('n', c);
        assertFalse(ab.get());
    }

    @Test
    public void testToBigInteger() {
        Converter c = dummyConverter();
        char ch = 40000;
        BigInteger bi = CharacterConversions.toBigInteger(ch, c);
        assertEquals(BigInteger.valueOf(40000L), bi);
    }

    @Test
    public void testToBigDecimal() {
        Converter c = dummyConverter();
        char ch = 123;
        BigDecimal bd = CharacterConversions.toBigDecimal(ch, c);
        assertEquals(BigDecimal.valueOf(123L), bd);
    }

    /* -----------------------------------------------------------------------
     *  EDGE CASE / EXCEPTION TESTS
     * ----------------------------------------------------------------------- */

    @Test
    public void testToBoolean_invalidTypeThrowsClassCastException() {
        Converter c = dummyConverter();
        try {
            // Passing an Integer forces the cast (char) to fail
            CharacterConversions.toBoolean(Integer.valueOf(5), c);
            fail("Expected ClassCastException");
        } catch (ClassCastException expected) {
            // expected
        }
    }

    @Test
    public void testToInt_nullInputThrowsNullPointerException() {
        Converter c = dummyConverter();
        try {
            CharacterConversions.toInt(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToByte_nullInputThrowsNullPointerException() {
        Converter c = dummyConverter();
        try {
            CharacterConversions.toByte(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToShort_invalidTypeThrowsClassCastException() {
        Converter c = dummyConverter();
        try {
            CharacterConversions.toShort("not a char", c);
            fail("Expected ClassCastException");
        } catch (ClassCastException expected) {
            // expected
        }
    }

    @Test
    public void testToAtomicInteger_nullInputThrowsNullPointerException() {
        Converter c = dummyConverter();
        try {
            CharacterConversions.toAtomicInteger(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToAtomicBoolean_invalidTypeThrowsClassCastException() {
        Converter c = dummyConverter();
        try {
            CharacterConversions.toAtomicBoolean(Boolean.TRUE, c);
            fail("Expected ClassCastException");
        } catch (ClassCastException expected) {
            // expected
        }
    }

    @Test
    public void testToBigInteger_invalidTypeThrowsClassCastException() {
        Converter c = dummyConverter();
        try {
            CharacterConversions.toBigInteger(Boolean.FALSE, c);
            fail("Expected ClassCastException");
        } catch (ClassCastException expected) {
            // expected
        }
    }

    @Test
    public void testToBigDecimal_invalidTypeThrowsClassCastException() {
        Converter c = dummyConverter();
        try {
            CharacterConversions.toBigDecimal(new Object(), c);
            fail("Expected ClassCastException");
        } catch (ClassCastException expected) {
            // expected
        }
    }

    @Test
    public void testToString_withNonCharacterObject() {
        Converter c = dummyConverter();
        // The method simply concatenates, so any object works.
        String result = CharacterConversions.toString(12345, c);
        assertEquals("12345", result);
    }
}
