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

public class CharacterConversionsTest {

    // ----------------------------------------------------------------------
    // List of accessible methods (package‑private static) in CharacterConversions
    // ----------------------------------------------------------------------
    // static String   toString(Object from, Converter converter)
    // static boolean  toBoolean(Object from, Converter converter)
    // static byte     toByte(Object from, Converter converter)
    // static short    toShort(Object from, Converter converter)
    // static int      toInt(Object from, Converter converter)
    // static long     toLong(Object from, Converter converter)
    // static float    toFloat(Object from, Converter converter)
    // static double   toDouble(Object from, Converter converter)
    // static AtomicInteger toAtomicInteger(Object from, Converter converter)
    // static AtomicLong    toAtomicLong(Object from, Converter converter)
    // static AtomicBoolean toAtomicBoolean(Object from, Converter converter)
    // static BigInteger    toBigInteger(Object from, Converter converter)
    // static BigDecimal    toBigDecimal(Object from, Converter converter)

    // ----------------------------------------------------------------------
    // Helper – a dummy Converter (the implementation is irrelevant for the
    // current class because the Converter argument is never used)
    // ----------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // ----------------------------------------------------------------------
    // Basic functional tests
    // ----------------------------------------------------------------------
    @Test
    public void testToString_WithNonNull() {
        Character ch = 'Z';
        assertEquals("Z", CharacterConversions.toString(ch, DUMMY_CONVERTER));
    }

    @Test
    public void testToString_WithNull() {
        assertEquals("null", CharacterConversions.toString(null, DUMMY_CONVERTER));
    }

    @Test
    public void testToBoolean_TrueValues() {
        assertTrue(CharacterConversions.toBoolean((char)1, DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('t', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('T', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('1', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('y', DUMMY_CONVERTER));
        assertTrue(CharacterConversions.toBoolean('Y', DUMMY_CONVERTER));
    }

    @Test
    public void testToBoolean_FalseValues() {
        assertFalse(CharacterConversions.toBoolean('0', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('f', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('F', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('n', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('N', DUMMY_CONVERTER));
        assertFalse(CharacterConversions.toBoolean('a', DUMMY_CONVERTER));
    }

    @Test
    public void testNumericConversions() {
        char c = 0x1234; // 4660 decimal
        assertEquals((byte)c, CharacterConversions.toByte(c, DUMMY_CONVERTER));
        assertEquals((short)c, CharacterConversions.toShort(c, DUMMY_CONVERTER));
        assertEquals((int)c, CharacterConversions.toInt(c, DUMMY_CONVERTER));
        assertEquals((long)c, CharacterConversions.toLong(c, DUMMY_CONVERTER));
        assertEquals((float)c, CharacterConversions.toFloat(c, DUMMY_CONVERTER), 0.0f);
        assertEquals((double)c, CharacterConversions.toDouble(c, DUMMY_CONVERTER), 0.0);
    }

    @Test
    public void testAtomicConversions() {
        char c = 42;
        AtomicInteger ai = CharacterConversions.toAtomicInteger(c, DUMMY_CONVERTER);
        assertEquals(42, ai.get());

        AtomicLong al = CharacterConversions.toAtomicLong(c, DUMMY_CONVERTER);
        assertEquals(42L, al.get());

        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean('t', DUMMY_CONVERTER);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean('0', DUMMY_CONVERTER);
        assertFalse(abFalse.get());
    }

    @Test
    public void testBigNumberConversions() {
        char c = 7;
        BigInteger bi = CharacterConversions.toBigInteger(c, DUMMY_CONVERTER);
        assertEquals(BigInteger.valueOf(7), bi);

        BigDecimal bd = CharacterConversions.toBigDecimal(c, DUMMY_CONVERTER);
        assertEquals(BigDecimal.valueOf(7), bd);
    }

    // ----------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // ----------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToBoolean_WithWrongType() {
        // Passing an Integer instead of a Character triggers a ClassCastException
        CharacterConversions.toBoolean(Integer.valueOf(1), DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testNumericConversion_WithWrongType() {
        CharacterConversions.toInt("A", DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToBoolean_WithNull() {
        CharacterConversions.toBoolean(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testNumericConversion_WithNull() {
        CharacterConversions.toLong(null, DUMMY_CONVERTER);
    }

    @Test
    public void testByteOverflowBehavior() {
        // char 200 (0x00C8) -> byte should wrap to -56
        char c = (char)200;
        byte expected = (byte)200; // Java's casting rules
        assertEquals(expected, CharacterConversions.toByte(c, DUMMY_CONVERTER));
    }

    @Test
    public void testToBoolean_WithControlCharacterOne() {
        // char value 1 (START OF HEADING) should be true
        char controlOne = 1;
        assertTrue(CharacterConversions.toBoolean(controlOne, DUMMY_CONVERTER));
    }

    @Test
    public void testToString_WithNonCharacterObject() {
        // The method concatenates via "" + from, so any object is accepted
        Object obj = new StringBuilder("builder");
        assertEquals("builder", CharacterConversions.toString(obj, DUMMY_CONVERTER));
    }
}
