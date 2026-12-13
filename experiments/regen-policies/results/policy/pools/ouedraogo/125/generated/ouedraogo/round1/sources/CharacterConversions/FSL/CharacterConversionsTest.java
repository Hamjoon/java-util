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

    // Helper to create a dummy Converter (its behavior is irrelevant for CharacterConversions)
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToStringWithVariousObjects() {
        Converter c = dummyConverter();

        // Normal object
        assertEquals("hello", CharacterConversions.toString("hello", c));

        // Character object – should use its toString()
        assertEquals("A", CharacterConversions.toString('A', c));

        // Integer object – concatenation forces toString()
        assertEquals("123", CharacterConversions.toString(123, c));

        // Null – "" + null yields "null"
        assertEquals("null", CharacterConversions.toString(null, c));
    }

    @Test
    public void testToBooleanTrueValues() {
        Converter c = dummyConverter();

        // Control character 0x01
        assertTrue(CharacterConversions.toBoolean((char) 1, c));

        // Lowercase t
        assertTrue(CharacterConversions.toBoolean('t', c));

        // Uppercase T
        assertTrue(CharacterConversions.toBoolean('T', c));

        // Digit 1
        assertTrue(CharacterConversions.toBoolean('1', c));

        // Lowercase y
        assertTrue(CharacterConversions.toBoolean('y', c));

        // Uppercase Y
        assertTrue(CharacterConversions.toBoolean('Y', c));
    }

    @Test
    public void testToBooleanFalseValues() {
        Converter c = dummyConverter();

        // Any other character should be false
        assertFalse(CharacterConversions.toBoolean('f', c));
        assertFalse(CharacterConversions.toBoolean('0', c));
        assertFalse(CharacterConversions.toBoolean('Z', c));
        assertFalse(CharacterConversions.toBoolean(' ', c));
        assertFalse(CharacterConversions.toBoolean('\n', c));
    }

    @Test
    public void testNumericConversions() {
        Converter c = dummyConverter();

        char ch = 'A'; // 65
        assertEquals((byte) 65, CharacterConversions.toByte(ch, c));
        assertEquals((short) 65, CharacterConversions.toShort(ch, c));
        assertEquals(65, CharacterConversions.toInt(ch, c));
        assertEquals(65L, CharacterConversions.toLong(ch, c));
        assertEquals(65.0f, CharacterConversions.toFloat(ch, c), 0.0f);
        assertEquals(65.0d, CharacterConversions.toDouble(ch, c), 0.0d);
    }

    @Test
    public void testNumericConversionsWithOverflow() {
        Converter c = dummyConverter();

        // Char value 0xFF (255) – byte overflow
        char ch255 = (char) 255;
        assertEquals((byte) -1, CharacterConversions.toByte(ch255, c));
        // Short overflow not possible because short range includes 0‑65535 after casting, but casting to short yields -1
        assertEquals((short) -1, CharacterConversions.toShort(ch255, c));

        // Max char value 0xFFFF (65535)
        char maxChar = Character.MAX_VALUE; // 65535
        assertEquals((byte) -1, CharacterConversions.toByte(maxChar, c)); // 65535 -> 0xFFFF -> low 8 bits 0xFF -> -1
        assertEquals((short) -1, CharacterConversions.toShort(maxChar, c));
        assertEquals(65535, CharacterConversions.toInt(maxChar, c));
        assertEquals(65535L, CharacterConversions.toLong(maxChar, c));
        assertEquals(65535.0f, CharacterConversions.toFloat(maxChar, c), 0.0f);
        assertEquals(65535.0d, CharacterConversions.toDouble(maxChar, c), 0.0d);
    }

    @Test
    public void testAtomicConversions() {
        Converter c = dummyConverter();

        char ch = 'B'; // 66
        AtomicInteger ai = CharacterConversions.toAtomicInteger(ch, c);
        assertNotNull(ai);
        assertEquals(66, ai.get());

        AtomicLong al = CharacterConversions.toAtomicLong(ch, c);
        assertNotNull(al);
        assertEquals(66L, al.get());

        // Boolean conversion – true for 't'
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean('t', c);
        assertTrue(abTrue.get());

        // Boolean conversion – false for 'z'
        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean('z', c);
        assertFalse(abFalse.get());
    }

    @Test
    public void testBigIntegerAndBigDecimalConversions() {
        Converter c = dummyConverter();

        char ch = 'C'; // 67
        BigInteger bi = CharacterConversions.toBigInteger(ch, c);
        assertNotNull(bi);
        assertEquals(BigInteger.valueOf(67), bi);

        BigDecimal bd = CharacterConversions.toBigDecimal(ch, c);
        assertNotNull(bd);
        assertEquals(BigDecimal.valueOf(67), bd);
    }
}
