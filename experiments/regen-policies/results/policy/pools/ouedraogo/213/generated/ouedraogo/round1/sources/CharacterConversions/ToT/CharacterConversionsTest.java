package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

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
 *   <li>Typical values for every conversion method.</li>
 *   <li>Edge values (e.g., {@code 0} and {@code Character.MAX_VALUE}).</li>
 *   <li>Null handling – all methods should throw {@link NullPointerException}
 *       when the source object is {@code null} because they cast the argument
 *       to {@code char}.</li>
 *   <li>Wrong‑type handling – passing an object that is not a {@link Character}
 *       results in {@link ClassCastException}.</li>
 * </ul>
 *
 * <p>Only the public API of {@link Converter} is used (a dummy instance is
 * created with {@code null} options because the conversion methods ignore the
 * {@code Converter} argument).</p>
 */
public class CharacterConversionsTest {

    /** A dummy {@link Converter} – the conversion methods under test never use it. */
    private final Converter dummyConverter = new Converter(null);

    /** Convenience wrapper so the code reads “Character object” instead of “new Character”. */
    private static Character chr(char c) {
        return Character.valueOf(c);
    }

    /* --------------------------------------------------------------
     *  toString()
     * -------------------------------------------------------------- */

    @Test
    public void toString_TypicalCharacters() {
        assertEquals("a", CharacterConversions.toString(chr('a'), dummyConverter));
        assertEquals("Z", CharacterConversions.toString(chr('Z'), dummyConverter));
    }

    @Test
    public void toString_NonCharacterObject() {
        // The method is defined for Object, it simply concatenates.
        assertEquals("123", CharacterConversions.toString(123, dummyConverter));
        assertEquals("true", CharacterConversions.toString(Boolean.TRUE, dummyConverter));
    }

    @Test(expected = NullPointerException.class)
    public void toString_NullSource() {
        CharacterConversions.toString(null, dummyConverter);
    }

    /* --------------------------------------------------------------
     *  toBoolean()
     * -------------------------------------------------------------- */

    @Test
    public void toBoolean_TrueValues() {
        assertTrue(CharacterConversions.toBoolean(chr((char) 1), dummyConverter));
        assertTrue(CharacterConversions.toBoolean(chr('t'), dummyConverter));
        assertTrue(CharacterConversions.toBoolean(chr('T'), dummyConverter));
        assertTrue(CharacterConversions.toBoolean(chr('1'), dummyConverter));
        assertTrue(CharacterConversions.toBoolean(chr('y'), dummyConverter));
        assertTrue(CharacterConversions.toBoolean(chr('Y'), dummyConverter));
    }

    @Test
    public void toBoolean_FalseValues() {
        assertFalse(CharacterConversions.toBoolean(chr('f'), dummyConverter));
        assertFalse(CharacterConversions.toBoolean(chr('0'), dummyConverter));
        assertFalse(CharacterConversions.toBoolean(chr('n'), dummyConverter));
        assertFalse(CharacterConversions.toBoolean(chr(' '), dummyConverter));
        assertFalse(CharacterConversions.toBoolean(chr('a'), dummyConverter));
    }

    @Test(expected = NullPointerException.class)
    public void toBoolean_NullSource() {
        CharacterConversions.toBoolean(null, dummyConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toBoolean_WrongType() {
        CharacterConversions.toBoolean(Integer.valueOf(1), dummyConverter);
    }

    /* --------------------------------------------------------------
     *  Numeric primitive conversions
     * -------------------------------------------------------------- */

    @Test
    public void numericConversions_TypicalValue() {
        char c = 'A'; // 65
        assertEquals((byte) 65, CharacterConversions.toByte(chr(c), dummyConverter));
        assertEquals((short) 65, CharacterConversions.toShort(chr(c), dummyConverter));
        assertEquals(65, CharacterConversions.toInt(chr(c), dummyConverter));
        assertEquals(65L, CharacterConversions.toLong(chr(c), dummyConverter));
        assertEquals(65.0f, CharacterConversions.toFloat(chr(c), dummyConverter), 0.0f);
        assertEquals(65.0d, CharacterConversions.toDouble(chr(c), dummyConverter), 0.0d);
    }

    @Test
    public void numericConversions_EdgeValues() {
        // Minimum char value
        char min = 0;
        assertEquals((byte) 0, CharacterConversions.toByte(chr(min), dummyConverter));
        assertEquals((short) 0, CharacterConversions.toShort(chr(min), dummyConverter));
        assertEquals(0, CharacterConversions.toInt(chr(min), dummyConverter));
        assertEquals(0L, CharacterConversions.toLong(chr(min), dummyConverter));
        assertEquals(0.0f, CharacterConversions.toFloat(chr(min), dummyConverter), 0.0f);
        assertEquals(0.0d, CharacterConversions.toDouble(chr(min), dummyConverter), 0.0d);

        // Maximum char value (65535).  Casting to byte/short truncates higher bits – this is
        // exactly what Java does, so we assert the same result.
        char max = Character.MAX_VALUE;
        assertEquals((byte) max, CharacterConversions.toByte(chr(max), dummyConverter));
        assertEquals((short) max, CharacterConversions.toShort(chr(max), dummyConverter));
        assertEquals((int) max, CharacterConversions.toInt(chr(max), dummyConverter));
        assertEquals((long) max, CharacterConversions.toLong(chr(max), dummyConverter));
        assertEquals((float) max, CharacterConversions.toFloat(chr(max), dummyConverter), 0.0f);
        assertEquals((double) max, CharacterConversions.toDouble(chr(max), dummyConverter), 0.0d);
    }

    @Test(expected = NullPointerException.class)
    public void numericConversions_NullSource() {
        CharacterConversions.toInt(null, dummyConverter);
    }

    @Test(expected = ClassCastException.class)
    public void numericConversions_WrongType() {
        CharacterConversions.toLong("not a char", dummyConverter);
    }

    /* --------------------------------------------------------------
     *  Atomic conversions
     * -------------------------------------------------------------- */

    @Test
    public void atomicConversions_Typical() {
        char c = 'b'; // 98
        AtomicInteger ai = CharacterConversions.toAtomicInteger(chr(c), dummyConverter);
        assertEquals(98, ai.get());

        AtomicLong al = CharacterConversions.toAtomicLong(chr(c), dummyConverter);
        assertEquals(98L, al.get());

        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean(chr('t'), dummyConverter);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean(chr('f'), dummyConverter);
        assertFalse(abFalse.get());
    }

    @Test
    public void atomicConversions_EdgeValues() {
        AtomicInteger aiMax = CharacterConversions.toAtomicInteger(chr(Character.MAX_VALUE), dummyConverter);
        assertEquals((int) Character.MAX_VALUE, aiMax.get());

        AtomicLong alZero = CharacterConversions.toAtomicLong(chr((char) 0), dummyConverter);
        assertEquals(0L, alZero.get());
    }

    @Test(expected = NullPointerException.class)
    public void atomicConversions_NullSource() {
        CharacterConversions.toAtomicInteger(null, dummyConverter);
    }

    @Test(expected = ClassCastException.class)
    public void atomicConversions_WrongType() {
        CharacterConversions.toAtomicLong(Boolean.TRUE, dummyConverter);
    }

    /* --------------------------------------------------------------
     *  BigInteger / BigDecimal conversions
     * -------------------------------------------------------------- */

    @Test
    public void bigNumberConversions_Typical() {
        char c = 'C'; // 67
        BigInteger bi = CharacterConversions.toBigInteger(chr(c), dummyConverter);
        assertEquals(BigInteger.valueOf(67), bi);

        BigDecimal bd = CharacterConversions.toBigDecimal(chr(c), dummyConverter);
        assertEquals(BigDecimal.valueOf(67), bd);
    }

    @Test
    public void bigNumberConversions_EdgeValues() {
        BigInteger biMax = CharacterConversions.toBigInteger(chr(Character.MAX_VALUE), dummyConverter);
        assertEquals(BigInteger.valueOf(Character.MAX_VALUE), biMax);

        BigDecimal bdZero = CharacterConversions.toBigDecimal(chr((char) 0), dummyConverter);
        assertEquals(BigDecimal.valueOf(0), bdZero);
    }

    @Test(expected = NullPointerException.class)
    public void bigNumberConversions_NullSource() {
        CharacterConversions.toBigDecimal(null, dummyConverter);
    }

    @Test(expected = ClassCastException.class)
    public void bigNumberConversions_WrongType() {
        CharacterConversions.toBigInteger(12345, dummyConverter);
    }
}
