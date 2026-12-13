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
 * The tests cover:
 * <ul>
 *   <li>Typical values for each conversion method.</li>
 *   <li>Edge values (e.g. {@code char} extremes, sign‑extension cases).</li>
 *   <li>Invalid input scenarios that should result in {@link ClassCastException}.</li>
 *   <li>Behaviour when {@code null} is supplied (only {@code toString} tolerates it).</li>
 * </ul>
 *
 * The {@code Converter} argument is not used by the implementation, therefore {@code null}
 * is passed in all test cases for simplicity.
 */
public class CharacterConversionsTest {

    // ------------------------------------------------------------------------
    // toString
    // ------------------------------------------------------------------------
    @Test
    public void toString_WithNonNullObject_ReturnsObjectToString() {
        Character ch = 'A';
        String result = CharacterConversions.toString(ch, null);
        assertEquals("A", result);
    }

    @Test
    public void toString_WithNullObject_ReturnsLiteralNullString() {
        String result = CharacterConversions.toString(null, null);
        assertEquals("null", result);
    }

    // ------------------------------------------------------------------------
    // toBoolean
    // ------------------------------------------------------------------------
    @Test
    public void toBoolean_TrueCharacters_ReturnTrue() {
        Object[] trueValues = { 't', 'T', '1', 'y', 'Y', (char) 1 };
        for (Object o : trueValues) {
            assertTrue("Expected true for '" + o + "'", CharacterConversions.toBoolean(o, null));
        }
    }

    @Test
    public void toBoolean_FalseCharacters_ReturnFalse() {
        Object[] falseValues = { 'f', 'F', '0', 'n', 'N', 'a', (char) 0 };
        for (Object o : falseValues) {
            assertFalse("Expected false for '" + o + "'", CharacterConversions.toBoolean(o, null));
        }
    }

    @Test(expected = ClassCastException.class)
    public void toBoolean_NonCharacterInput_ThrowsClassCastException() {
        // Integer cannot be cast to char
        CharacterConversions.toBoolean(Integer.valueOf(5), null);
    }

    @Test(expected = ClassCastException.class)
    public void toBoolean_NullInput_ThrowsClassCastException() {
        CharacterConversions.toBoolean(null, null);
    }

    // ------------------------------------------------------------------------
    // toByte
    // ------------------------------------------------------------------------
    @Test
    public void toByte_StandardChar_TruncatesToLowByte() {
        char ch = 0x1234; // 4660 decimal -> low byte 0x34 (52)
        byte expected = (byte) 0x34;
        assertEquals(expected, CharacterConversions.toByte(ch, null));
    }

    @Test
    public void toByte_Char255_ProducesMinusOne() {
        char ch = (char) 255; // 0x00FF
        assertEquals((byte) -1, CharacterConversions.toByte(ch, null));
    }

    @Test(expected = ClassCastException.class)
    public void toByte_NonCharInput_ThrowsClassCastException() {
        CharacterConversions.toByte("X", null);
    }

    // ------------------------------------------------------------------------
    // toShort
    // ------------------------------------------------------------------------
    @Test
    public void toShort_CharWithinPositiveRange() {
        char ch = 12345;
        assertEquals((short) 12345, CharacterConversions.toShort(ch, null));
    }

    @Test
    public void toShort_CharAbove32767_WrapsToNegative() {
        char ch = (char) 40000; // 0x9C40 -> short -25536
        assertEquals((short) -25536, CharacterConversions.toShort(ch, null));
    }

    @Test(expected = ClassCastException.class)
    public void toShort_NonCharInput_ThrowsClassCastException() {
        CharacterConversions.toShort(Boolean.TRUE, null);
    }

    // ------------------------------------------------------------------------
    // toInt
    // ------------------------------------------------------------------------
    @Test
    public void toInt_CharReturnsNumericValue() {
        char ch = 'Z';
        assertEquals((int) ch, CharacterConversions.toInt(ch, null));
    }

    @Test(expected = ClassCastException.class)
    public void toInt_NonCharInput_ThrowsClassCastException() {
        CharacterConversions.toInt(new Object(), null);
    }

    // ------------------------------------------------------------------------
    // toLong
    // ------------------------------------------------------------------------
    @Test
    public void toLong_CharReturnsLongValue() {
        char ch = (char) 65535;
        assertEquals((long) ch, CharacterConversions.toLong(ch, null));
    }

    @Test(expected = ClassCastException.class)
    public void toLong_NonCharInput_ThrowsClassCastException() {
        CharacterConversions.toLong(3.14, null);
    }

    // ------------------------------------------------------------------------
    // toFloat
    // ------------------------------------------------------------------------
    @Test
    public void toFloat_CharReturnsFloatValue() {
        char ch = (char) 123;
        assertEquals((float) ch, CharacterConversions.toFloat(ch, null), 0.0f);
    }

    @Test(expected = ClassCastException.class)
    public void toFloat_NonCharInput_ThrowsClassCastException() {
        CharacterConversions.toFloat(Boolean.FALSE, null);
    }

    // ------------------------------------------------------------------------
    // toDouble
    // ------------------------------------------------------------------------
    @Test
    public void toDouble_CharReturnsDoubleValue() {
        char ch = (char) 456;
        assertEquals((double) ch, CharacterConversions.toDouble(ch, null), 0.0);
    }

    @Test(expected = ClassCastException.class)
    public void toDouble_NonCharInput_ThrowsClassCastException() {
        CharacterConversions.toDouble(Long.valueOf(10), null);
    }

    // ------------------------------------------------------------------------
    // toAtomicInteger
    // ------------------------------------------------------------------------
    @Test
    public void toAtomicInteger_CharCreatesCorrectAtomicInteger() {
        char ch = (char) 77;
        AtomicInteger ai = CharacterConversions.toAtomicInteger(ch, null);
        assertEquals(77, ai.get());
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicInteger_NonCharInput_ThrowsClassCastException() {
        CharacterConversions.toAtomicInteger(new int[]{1,2}, null);
    }

    // ------------------------------------------------------------------------
    // toAtomicLong
    // ------------------------------------------------------------------------
    @Test
    public void toAtomicLong_CharCreatesCorrectAtomicLong() {
        char ch = (char) 5000;
        AtomicLong al = CharacterConversions.toAtomicLong(ch, null);
        assertEquals(5000L, al.get());
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicLong_NonCharInput_ThrowsClassCastException() {
        CharacterConversions.toAtomicLong(Double.valueOf(2.5), null);
    }

    // ------------------------------------------------------------------------
    // toAtomicBoolean
    // ------------------------------------------------------------------------
    @Test
    public void toAtomicBoolean_TrueCharCreatesTrueAtomicBoolean() {
        AtomicBoolean ab = CharacterConversions.toAtomicBoolean('Y', null);
        assertTrue(ab.get());
    }

    @Test
    public void toAtomicBoolean_FalseCharCreatesFalseAtomicBoolean() {
        AtomicBoolean ab = CharacterConversions.toAtomicBoolean('n', null);
        assertFalse(ab.get());
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicBoolean_NonCharInput_ThrowsClassCastException() {
        CharacterConversions.toAtomicBoolean(Boolean.TRUE, null);
    }

    // ------------------------------------------------------------------------
    // toBigInteger
    // ------------------------------------------------------------------------
    @Test
    public void toBigInteger_CharCreatesCorrectBigInteger() {
        char ch = (char) 12345;
        BigInteger bi = CharacterConversions.toBigInteger(ch, null);
        assertEquals(BigInteger.valueOf(12345), bi);
    }

    @Test(expected = ClassCastException.class)
    public void toBigInteger_NonCharInput_ThrowsClassCastException() {
        CharacterConversions.toBigInteger("123", null);
    }

    // ------------------------------------------------------------------------
    // toBigDecimal
    // ------------------------------------------------------------------------
    @Test
    public void toBigDecimal_CharCreatesCorrectBigDecimal() {
        char ch = (char) 300;
        BigDecimal bd = CharacterConversions.toBigDecimal(ch, null);
        assertEquals(BigDecimal.valueOf(300), bd);
    }

    @Test(expected = ClassCastException.class)
    public void toBigDecimal_NonCharInput_ThrowsClassCastException() {
        CharacterConversions.toBigDecimal(Boolean.FALSE, null);
    }

    // ------------------------------------------------------------------------
    // Additional edge case: verify that the same Converter instance can be reused
    // ------------------------------------------------------------------------
    @Test
    public void reuseSameConverterInstanceAcrossMethods() {
        Converter dummy = new Converter(new ConverterOptions());
        char ch = 'K';

        assertEquals("K", CharacterConversions.toString(ch, dummy));
        assertEquals(75, CharacterConversions.toInt(ch, dummy));
        assertTrue(CharacterConversions.toBoolean(ch, dummy));
        assertEquals(BigInteger.valueOf(75), CharacterConversions.toBigInteger(ch, dummy));
    }
}
