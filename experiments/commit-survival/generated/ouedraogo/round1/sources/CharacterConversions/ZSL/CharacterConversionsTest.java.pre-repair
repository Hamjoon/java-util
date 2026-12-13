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

    // Helper to create a dummy Converter – the implementation is not used by CharacterConversions
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_WithCharacter() {
        Converter conv = dummyConverter();
        Character ch = 'Z';
        String result = CharacterConversions.toString(ch, conv);
        assertEquals("Z", result);
    }

    @Test
    public void testToString_WithString() {
        Converter conv = dummyConverter();
        String src = "Hello";
        String result = CharacterConversions.toString(src, conv);
        assertEquals("Hello", result);
    }

    @Test
    public void testToString_WithNull() {
        Converter conv = dummyConverter();
        String result = CharacterConversions.toString(null, conv);
        assertEquals("null", result);
    }

    @Test
    public void testToBoolean_TrueValues() {
        Converter conv = dummyConverter();

        assertTrue(CharacterConversions.toBoolean((char) 1, conv));
        assertTrue(CharacterConversions.toBoolean('t', conv));
        assertTrue(CharacterConversions.toBoolean('T', conv));
        assertTrue(CharacterConversions.toBoolean('1', conv));
        assertTrue(CharacterConversions.toBoolean('y', conv));
        assertTrue(CharacterConversions.toBoolean('Y', conv));
    }

    @Test
    public void testToBoolean_FalseValues() {
        Converter conv = dummyConverter();

        assertFalse(CharacterConversions.toBoolean('0', conv));
        assertFalse(CharacterConversions.toBoolean('n', conv));
        assertFalse(CharacterConversions.toBoolean('N', conv));
        assertFalse(CharacterConversions.toBoolean('f', conv));
        assertFalse(CharacterConversions.toBoolean('F', conv));
        assertFalse(CharacterConversions.toBoolean('z', conv));
    }

    @Test
    public void testNumericConversions_SmallChar() {
        Converter conv = dummyConverter();
        char c = 'A'; // 65

        assertEquals((byte) 65, CharacterConversions.toByte(c, conv));
        assertEquals((short) 65, CharacterConversions.toShort(c, conv));
        assertEquals(65, CharacterConversions.toInt(c, conv));
        assertEquals(65L, CharacterConversions.toLong(c, conv));
        assertEquals(65.0f, CharacterConversions.toFloat(c, conv), 0.0f);
        assertEquals(65.0d, CharacterConversions.toDouble(c, conv), 0.0d);
    }

    @Test
    public void testNumericConversions_EdgeChars() {
        Converter conv = dummyConverter();

        // char value 0
        char zero = 0;
        assertEquals((byte) 0, CharacterConversions.toByte(zero, conv));
        assertEquals((short) 0, CharacterConversions.toShort(zero, conv));
        assertEquals(0, CharacterConversions.toInt(zero, conv));
        assertEquals(0L, CharacterConversions.toLong(zero, conv));
        assertEquals(0.0f, CharacterConversions.toFloat(zero, conv), 0.0f);
        assertEquals(0.0d, CharacterConversions.toDouble(zero, conv), 0.0d);

        // char value Character.MAX_VALUE (65535)
        char max = Character.MAX_VALUE;
        // Expected overflow for byte and short according to Java casting rules
        byte expectedByte = (byte) max; // -1
        short expectedShort = (short) max; // -1
        assertEquals(expectedByte, CharacterConversions.toByte(max, conv));
        assertEquals(expectedShort, CharacterConversions.toShort(max, conv));
        assertEquals((int) max, CharacterConversions.toInt(max, conv));
        assertEquals((long) max, CharacterConversions.toLong(max, conv));
        assertEquals((float) max, CharacterConversions.toFloat(max, conv), 0.0f);
        assertEquals((double) max, CharacterConversions.toDouble(max, conv), 0.0d);
    }

    @Test
    public void testAtomicConversions() {
        Converter conv = dummyConverter();
        char c = 'B'; // 66

        AtomicInteger ai = CharacterConversions.toAtomicInteger(c, conv);
        assertEquals(66, ai.get());

        AtomicLong al = CharacterConversions.toAtomicLong(c, conv);
        assertEquals(66L, al.get());

        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean('t', conv);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean('n', conv);
        assertFalse(abFalse.get());
    }

    @Test
    public void testBigIntegerAndBigDecimal() {
        Converter conv = dummyConverter();

        char c = 'C'; // 67
        BigInteger bi = CharacterConversions.toBigInteger(c, conv);
        assertEquals(BigInteger.valueOf(67), bi);

        BigDecimal bd = CharacterConversions.toBigDecimal(c, conv);
        assertEquals(BigDecimal.valueOf(67), bd);
    }

    @Test
    public void testToBoolean_WithNonCharObject_ShouldThrowClassCastException() {
        Converter conv = dummyConverter();
        // The method casts the Object to char directly, so passing a non-Character should fail.
        try {
            CharacterConversions.toBoolean("notachar", conv);
            fail("Expected ClassCastException");
        } catch (ClassCastException expected) {
            // expected path
        }
    }

    @Test
    public void testNumericConversions_WithNonCharObject_ShouldThrowClassCastException() {
        Converter conv = dummyConverter();
        try {
            CharacterConversions.toInt("X", conv);
            fail("Expected ClassCastException");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
