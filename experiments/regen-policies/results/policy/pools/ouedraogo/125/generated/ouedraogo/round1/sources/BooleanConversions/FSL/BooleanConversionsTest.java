package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class BooleanConversionsTest {

    // ---------- Byte ----------
    @Test
    public void testToByteTrue() {
        Byte result = BooleanConversions.toByte(Boolean.TRUE, new Converter(new ConverterOptions()));
        assertEquals(Byte.valueOf((byte) 1), result);
    }

    @Test
    public void testToByteFalse() {
        Byte result = BooleanConversions.toByte(Boolean.FALSE, new Converter(new ConverterOptions()));
        assertEquals(Byte.valueOf((byte) 0), result);
    }

    // ---------- Short ----------
    @Test
    public void testToShortTrue() {
        Short result = BooleanConversions.toShort(Boolean.TRUE, new Converter(new ConverterOptions()));
        assertEquals(Short.valueOf((short) 1), result);
    }

    @Test
    public void testToShortFalse() {
        Short result = BooleanConversions.toShort(Boolean.FALSE, new Converter(new ConverterOptions()));
        assertEquals(Short.valueOf((short) 0), result);
    }

    // ---------- Integer ----------
    @Test
    public void testToIntTrue() {
        Integer result = BooleanConversions.toInt(Boolean.TRUE, new Converter(new ConverterOptions()));
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testToIntFalse() {
        Integer result = BooleanConversions.toInt(Boolean.FALSE, new Converter(new ConverterOptions()));
        assertEquals(Integer.valueOf(0), result);
    }

    // ---------- AtomicInteger ----------
    @Test
    public void testToAtomicIntegerTrue() {
        AtomicInteger ai = BooleanConversions.toAtomicInteger(Boolean.TRUE, new Converter(new ConverterOptions()));
        assertEquals(1, ai.get());
    }

    @Test
    public void testToAtomicIntegerFalse() {
        AtomicInteger ai = BooleanConversions.toAtomicInteger(Boolean.FALSE, new Converter(new ConverterOptions()));
        assertEquals(0, ai.get());
    }

    // ---------- AtomicLong ----------
    @Test
    public void testToAtomicLongTrue() {
        AtomicLong al = BooleanConversions.toAtomicLong(Boolean.TRUE, new Converter(new ConverterOptions()));
        assertEquals(1L, al.get());
    }

    @Test
    public void testToAtomicLongFalse() {
        AtomicLong al = BooleanConversions.toAtomicLong(Boolean.FALSE, new Converter(new ConverterOptions()));
        assertEquals(0L, al.get());
    }

    // ---------- AtomicBoolean ----------
    @Test
    public void testToAtomicBooleanTrue() {
        AtomicBoolean ab = BooleanConversions.toAtomicBoolean(Boolean.TRUE, new Converter(new ConverterOptions()));
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBooleanFalse() {
        AtomicBoolean ab = BooleanConversions.toAtomicBoolean(Boolean.FALSE, new Converter(new ConverterOptions()));
        assertFalse(ab.get());
    }

    // ---------- Long ----------
    @Test
    public void testToLongTrue() {
        Long result = BooleanConversions.toLong(Boolean.TRUE, new Converter(new ConverterOptions()));
        assertEquals(Long.valueOf(1L), result);
    }

    @Test
    public void testToLongFalse() {
        Long result = BooleanConversions.toLong(Boolean.FALSE, new Converter(new ConverterOptions()));
        assertEquals(Long.valueOf(0L), result);
    }

    // ---------- BigDecimal ----------
    @Test
    public void testToBigDecimalTrue() {
        BigDecimal bd = BooleanConversions.toBigDecimal(Boolean.TRUE, new Converter(new ConverterOptions()));
        assertEquals(BigDecimal.ONE, bd);
    }

    @Test
    public void testToBigDecimalFalse() {
        BigDecimal bd = BooleanConversions.toBigDecimal(Boolean.FALSE, new Converter(new ConverterOptions()));
        assertEquals(BigDecimal.ZERO, bd);
    }

    // ---------- BigInteger ----------
    @Test
    public void testToBigIntegerTrue() {
        BigInteger bi = BooleanConversions.toBigInteger(Boolean.TRUE, new Converter(new ConverterOptions()));
        assertEquals(BigInteger.ONE, bi);
    }

    @Test
    public void testToBigIntegerFalse() {
        BigInteger bi = BooleanConversions.toBigInteger(Boolean.FALSE, new Converter(new ConverterOptions()));
        assertEquals(BigInteger.ZERO, bi);
    }

    // ---------- Float ----------
    @Test
    public void testToFloatTrue() {
        Float f = BooleanConversions.toFloat(Boolean.TRUE, new Converter(new ConverterOptions()));
        assertEquals(Float.valueOf(1.0f), f);
    }

    @Test
    public void testToFloatFalse() {
        Float f = BooleanConversions.toFloat(Boolean.FALSE, new Converter(new ConverterOptions()));
        assertEquals(Float.valueOf(0.0f), f);
    }

    // ---------- Double ----------
    @Test
    public void testToDoubleTrue() {
        Double d = BooleanConversions.toDouble(Boolean.TRUE, new Converter(new ConverterOptions()));
        assertEquals(Double.valueOf(1.0), d);
    }

    @Test
    public void testToDoubleFalse() {
        Double d = BooleanConversions.toDouble(Boolean.FALSE, new Converter(new ConverterOptions()));
        assertEquals(Double.valueOf(0.0), d);
    }

    // ---------- Character ----------
    @Test
    public void testToCharacterTrueUsesTrueChar() {
        // Create a ConverterOptions with custom true/false characters
        ConverterOptions options = new ConverterOptions() {
            @Override
            public char trueChar() { return 'Y'; }

            @Override
            public char falseChar() { return 'N'; }
        };
        Converter converter = new Converter(options);
        char c = BooleanConversions.toCharacter(Boolean.TRUE, converter);
        assertEquals('Y', c);
    }

    @Test
    public void testToCharacterFalseUsesFalseChar() {
        ConverterOptions options = new ConverterOptions() {
            @Override
            public char trueChar() { return 'Y'; }

            @Override
            public char falseChar() { return 'N'; }
        };
        Converter converter = new Converter(options);
        char c = BooleanConversions.toCharacter(Boolean.FALSE, converter);
        assertEquals('N', c);
    }

    // ---------- Invalid Input ----------
    @Test(expected = ClassCastException.class)
    public void testToByteWithNonBooleanThrows() {
        BooleanConversions.toByte("not a boolean", new Converter(new ConverterOptions()));
    }

    @Test(expected = NullPointerException.class)
    public void testToIntWithNullThrowsNPE() {
        BooleanConversions.toInt(null, new Converter(new ConverterOptions()));
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacterWithNullConverterThrowsNPE() {
        // The method itself does not dereference the converter directly, but it calls converter.getOptions()
        // which will throw NPE if converter is null.
        BooleanConversions.toCharacter(Boolean.TRUE, null);
    }
}
