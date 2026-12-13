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

    /** Helper to create a minimal, functional Converter instance. */
    private static Converter createConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_withVariousObjects() {
        Converter converter = createConverter();

        // Normal string
        assertEquals("hello", CharacterConversions.toString("hello", converter));

        // Character object – should become its string representation
        assertEquals("A", CharacterConversions.toString('A', converter));

        // Integer object – concatenated via "" + from
        assertEquals("123", CharacterConversions.toString(123, converter));

        // Null handling – "" + null yields the literal "null"
        assertEquals("null", CharacterConversions.toString(null, converter));

        // Custom object with overridden toString()
        Object obj = new Object() {
            @Override
            public String toString() {
                return "custom";
            }
        };
        assertEquals("custom", CharacterConversions.toString(obj, converter));
    }

    @Test
    public void testToBoolean_trueValues() {
        Converter converter = createConverter();

        // char value 1 (control character)
        assertTrue(CharacterConversions.toBoolean((char) 1, converter));

        // lower case true letters
        assertTrue(CharacterConversions.toBoolean('t', converter));
        assertTrue(CharacterConversions.toBoolean('y', converter));

        // upper case true letters
        assertTrue(CharacterConversions.toBoolean('T', converter));
        assertTrue(CharacterConversions.toBoolean('Y', converter));

        // digit '1'
        assertTrue(CharacterConversions.toBoolean('1', converter));
    }

    @Test
    public void testToBoolean_falseValues() {
        Converter converter = createConverter();

        // some random characters that are not in the true set
        assertFalse(CharacterConversions.toBoolean('0', converter));
        assertFalse(CharacterConversions.toBoolean('f', converter));
        assertFalse(CharacterConversions.toBoolean('F', converter));
        assertFalse(CharacterConversions.toBoolean('n', converter));
        assertFalse(CharacterConversions.toBoolean('N', converter));
        assertFalse(CharacterConversions.toBoolean('2', converter));
        assertFalse(CharacterConversions.toBoolean(' ', converter));
        assertFalse(CharacterConversions.toBoolean('\n', converter));
    }

    @Test
    public void testNumericConversions_basicValues() {
        Converter converter = createConverter();

        char c = 'A'; // Unicode 65

        assertEquals((byte) 65, CharacterConversions.toByte(c, converter));
        assertEquals((short) 65, CharacterConversions.toShort(c, converter));
        assertEquals(65, CharacterConversions.toInt(c, converter));
        assertEquals(65L, CharacterConversions.toLong(c, converter));
        assertEquals(65.0f, CharacterConversions.toFloat(c, converter), 0.0f);
        assertEquals(65.0d, CharacterConversions.toDouble(c, converter), 0.0d);
    }

    @Test
    public void testNumericConversions_overflowBehaviour() {
        Converter converter = createConverter();

        // Char value larger than byte range (e.g., 300)
        char largeChar = (char) 300; // 0x012C, low 8 bits = 44
        assertEquals((byte) 44, CharacterConversions.toByte(largeChar, converter));

        // Char value larger than short range (e.g., 70000)
        char veryLargeChar = (char) 0xFFFF; // 65535
        // short casts keep low 16 bits, which for 65535 is -1 (signed short)
        assertEquals((short) -1, CharacterConversions.toShort(veryLargeChar, converter));

        // Ensure int, long, float, double keep the full unsigned value
        assertEquals(65535, CharacterConversions.toInt(veryLargeChar, converter));
        assertEquals(65535L, CharacterConversions.toLong(veryLargeChar, converter));
        assertEquals(65535.0f, CharacterConversions.toFloat(veryLargeChar, converter), 0.0f);
        assertEquals(65535.0d, CharacterConversions.toDouble(veryLargeChar, converter), 0.0d);
    }

    @Test
    public void testAtomicConversions() {
        Converter converter = createConverter();

        char c = 'B'; // 66

        AtomicInteger ai = CharacterConversions.toAtomicInteger(c, converter);
        assertNotNull(ai);
        assertEquals(66, ai.get());

        AtomicLong al = CharacterConversions.toAtomicLong(c, converter);
        assertNotNull(al);
        assertEquals(66L, al.get());

        // AtomicBoolean should reflect toBoolean logic
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean('t', converter);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean('z', converter);
        assertFalse(abFalse.get());
    }

    @Test
    public void testBigIntegerAndBigDecimalConversions() {
        Converter converter = createConverter();

        char c = 'C'; // 67

        BigInteger bi = CharacterConversions.toBigInteger(c, converter);
        assertNotNull(bi);
        assertEquals(BigInteger.valueOf(67), bi);

        BigDecimal bd = CharacterConversions.toBigDecimal(c, converter);
        assertNotNull(bd);
        assertEquals(BigDecimal.valueOf(67), bd);
    }

    @Test
    public void testAllConversions_withZeroAndMaxChar() {
        Converter converter = createConverter();

        // Zero character
        char zero = (char) 0;
        assertEquals((byte) 0, CharacterConversions.toByte(zero, converter));
        assertEquals((short) 0, CharacterConversions.toShort(zero, converter));
        assertEquals(0, CharacterConversions.toInt(zero, converter));
        assertEquals(0L, CharacterConversions.toLong(zero, converter));
        assertEquals(0.0f, CharacterConversions.toFloat(zero, converter), 0.0f);
        assertEquals(0.0d, CharacterConversions.toDouble(zero, converter), 0.0d);
        assertEquals(BigInteger.ZERO, CharacterConversions.toBigInteger(zero, converter));
        assertEquals(BigDecimal.ZERO, CharacterConversions.toBigDecimal(zero, converter));
        assertFalse(CharacterConversions.toBoolean(zero, converter));

        // Max char value (65535)
        char max = Character.MAX_VALUE;
        assertEquals((byte) (max & 0xFF), CharacterConversions.toByte(max, converter));
        assertEquals((short) max, CharacterConversions.toShort(max, converter));
        assertEquals((int) max, CharacterConversions.toInt(max, converter));
        assertEquals((long) max, CharacterConversions.toLong(max, converter));
        assertEquals((float) max, CharacterConversions.toFloat(max, converter), 0.0f);
        assertEquals((double) max, CharacterConversions.toDouble(max, converter), 0.0d);
        assertEquals(BigInteger.valueOf(max), CharacterConversions.toBigInteger(max, converter));
        assertEquals(BigDecimal.valueOf(max), CharacterConversions.toBigDecimal(max, converter));
    }
}
