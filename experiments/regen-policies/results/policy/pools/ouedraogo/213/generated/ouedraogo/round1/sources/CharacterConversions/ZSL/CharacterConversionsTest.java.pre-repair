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

    // a reusable Converter instance – the methods under test do not depend on its state
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    @Test
    public void testToString_WithVariousObjects() {
        // null should become the literal string "null"
        assertEquals("null", CharacterConversions.toString(null, CONVERTER));

        // a Character instance – the concatenation uses its toString()
        Character ch = 'Z';
        assertEquals("Z", CharacterConversions.toString(ch, CONVERTER));

        // an Integer – concatenation forces toString()
        Integer i = 123;
        assertEquals("123", CharacterConversions.toString(i, CONVERTER));

        // a custom object with overridden toString()
        Object o = new Object() {
            @Override public String toString() {
                return "CustomObject";
            }
        };
        assertEquals("CustomObject", CharacterConversions.toString(o, CONVERTER));
    }

    @Test
    public void testToBoolean_TrueValues() {
        // Control characters that should be interpreted as true
        assertTrue(CharacterConversions.toBoolean((char) 1, CONVERTER));
        assertTrue(CharacterConversions.toBoolean('t', CONVERTER));
        assertTrue(CharacterConversions.toBoolean('T', CONVERTER));
        assertTrue(CharacterConversions.toBoolean('1', CONVERTER));
        assertTrue(CharacterConversions.toBoolean('y', CONVERTER));
        assertTrue(CharacterConversions.toBoolean('Y', CONVERTER));
    }

    @Test
    public void testToBoolean_FalseValues() {
        // A selection of characters that must evaluate to false
        assertFalse(CharacterConversions.toBoolean('0', CONVERTER));
        assertFalse(CharacterConversions.toBoolean('n', CONVERTER));
        assertFalse(CharacterConversions.toBoolean('N', CONVERTER));
        assertFalse(CharacterConversions.toBoolean('f', CONVERTER));
        assertFalse(CharacterConversions.toBoolean('F', CONVERTER));
        assertFalse(CharacterConversions.toBoolean('a', CONVERTER));
        assertFalse(CharacterConversions.toBoolean(' ', CONVERTER));
    }

    @Test
    public void testToByte_WithNormalAndOverflowValues() {
        // Normal range (0‑127)
        assertEquals((byte) 65, CharacterConversions.toByte('A', CONVERTER));

        // Value > 127 causes signed overflow
        char overflowChar = (char) 200; // 0xC8
        assertEquals((byte) -56, CharacterConversions.toByte(overflowChar, CONVERTER));
    }

    @Test
    public void testToShort_WithNormalAndOverflowValues() {
        // Normal range
        assertEquals((short) 3000, CharacterConversions.toShort((char) 3000, CONVERTER));

        // Overflow: char 40000 -> short -25536
        char overflowChar = (char) 40000;
        assertEquals((short) -25536, CharacterConversions.toShort(overflowChar, CONVERTER));
    }

    @Test
    public void testToInt() {
        // Direct widening conversion – value should be identical to the char's numeric value
        assertEquals(65, CharacterConversions.toInt('A', CONVERTER));
        assertEquals(0, CharacterConversions.toInt('\0', CONVERTER));
        assertEquals(65535, CharacterConversions.toInt('\uFFFF', CONVERTER));
    }

    @Test
    public void testToLong() {
        assertEquals(65L, CharacterConversions.toLong('A', CONVERTER));
        assertEquals(0L, CharacterConversions.toLong('\0', CONVERTER));
        assertEquals(65535L, CharacterConversions.toLong('\uFFFF', CONVERTER));
    }

    @Test
    public void testToFloat() {
        assertEquals(65.0f, CharacterConversions.toFloat('A', CONVERTER), 0.0f);
        assertEquals(0.0f, CharacterConversions.toFloat('\0', CONVERTER), 0.0f);
        assertEquals(65535.0f, CharacterConversions.toFloat('\uFFFF', CONVERTER), 0.0f);
    }

    @Test
    public void testToDouble() {
        assertEquals(65.0d, CharacterConversions.toDouble('A', CONVERTER), 0.0d);
        assertEquals(0.0d, CharacterConversions.toDouble('\0', CONVERTER), 0.0d);
        assertEquals(65535.0d, CharacterConversions.toDouble('\uFFFF', CONVERTER), 0.0d);
    }

    @Test
    public void testToAtomicInteger() {
        AtomicInteger ai = CharacterConversions.toAtomicInteger('A', CONVERTER);
        assertNotNull(ai);
        assertEquals(65, ai.get());

        // Verify that the returned object is a distinct instance each call
        AtomicInteger ai2 = CharacterConversions.toAtomicInteger('B', CONVERTER);
        assertNotSame(ai, ai2);
        assertEquals(66, ai2.get());
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong al = CharacterConversions.toAtomicLong('A', CONVERTER);
        assertNotNull(al);
        assertEquals(65L, al.get());

        AtomicLong al2 = CharacterConversions.toAtomicLong('\uFFFF', CONVERTER);
        assertEquals(65535L, al2.get());
    }

    @Test
    public void testToAtomicBoolean() {
        // True cases
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean('t', CONVERTER);
        assertTrue(abTrue.get());

        // False cases
        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean('n', CONVERTER);
        assertFalse(abFalse.get());
    }

    @Test
    public void testToBigInteger() {
        BigInteger bi = CharacterConversions.toBigInteger('A', CONVERTER);
        assertEquals(BigInteger.valueOf(65L), bi);

        // Edge value
        BigInteger max = CharacterConversions.toBigInteger('\uFFFF', CONVERTER);
        assertEquals(BigInteger.valueOf(65535L), max);
    }

    @Test
    public void testToBigDecimal() {
        BigDecimal bd = CharacterConversions.toBigDecimal('A', CONVERTER);
        assertEquals(BigDecimal.valueOf(65L), bd);

        // Edge value
        BigDecimal max = CharacterConversions.toBigDecimal('\uFFFF', CONVERTER);
        assertEquals(BigDecimal.valueOf(65535L), max);
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidSourceObjectThrowsClassCastException() {
        // Passing a non‑Character object should cause a ClassCastException when casting to char
        CharacterConversions.toInt(Integer.valueOf(123), CONVERTER);
    }
}
