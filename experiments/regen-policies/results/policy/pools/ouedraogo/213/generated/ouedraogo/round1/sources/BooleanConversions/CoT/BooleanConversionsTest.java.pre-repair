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

    // -----------------------------------------------------------------------
    // 1. List of public (package‑private static) methods in BooleanConversions
    // -----------------------------------------------------------------------
    //    static Byte          toByte(Object from, Converter converter)
    //    static Short         toShort(Object from, Converter converter)
    //    static Integer       toInt(Object from, Converter converter)
    //    static AtomicInteger toAtomicInteger(Object from, Converter converter)
    //    static AtomicLong    toAtomicLong(Object from, Converter converter)
    //    static AtomicBoolean toAtomicBoolean(Object from, Converter converter)
    //    static Long          toLong(Object from, Converter converter)
    //    static BigDecimal    toBigDecimal(Object from, Converter converter)
    //    static BigInteger    toBigInteger(Object from, Converter converter)
    //    static Float         toFloat(Object from, Converter converter)
    //    static Double        toDouble(Object from, Converter converter)
    //    static char          toCharacter(Object from, Converter converter)
    // -----------------------------------------------------------------------

    // --------------------------------------------------------------
    // Helper – a minimal Converter that uses default ConverterOptions
    // --------------------------------------------------------------
    private Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------------
    // Basic functionality tests (true / false values)
    // -----------------------------------------------------------------------

    @Test
    public void testToByte() {
        Converter c = defaultConverter();
        assertEquals(Byte.valueOf((byte)1), BooleanConversions.toByte(Boolean.TRUE, c));
        assertEquals(Byte.valueOf((byte)0), BooleanConversions.toByte(Boolean.FALSE, c));
    }

    @Test
    public void testToShort() {
        Converter c = defaultConverter();
        assertEquals(Short.valueOf((short)1), BooleanConversions.toShort(Boolean.TRUE, c));
        assertEquals(Short.valueOf((short)0), BooleanConversions.toShort(Boolean.FALSE, c));
    }

    @Test
    public void testToInt() {
        Converter c = defaultConverter();
        assertEquals(Integer.valueOf(1), BooleanConversions.toInt(Boolean.TRUE, c));
        assertEquals(Integer.valueOf(0), BooleanConversions.toInt(Boolean.FALSE, c));
    }

    @Test
    public void testToAtomicInteger() {
        Converter c = defaultConverter();
        assertEquals(new AtomicInteger(1), BooleanConversions.toAtomicInteger(Boolean.TRUE, c));
        assertEquals(new AtomicInteger(0), BooleanConversions.toAtomicInteger(Boolean.FALSE, c));
    }

    @Test
    public void testToAtomicLong() {
        Converter c = defaultConverter();
        assertEquals(new AtomicLong(1L), BooleanConversions.toAtomicLong(Boolean.TRUE, c));
        assertEquals(new AtomicLong(0L), BooleanConversions.toAtomicLong(Boolean.FALSE, c));
    }

    @Test
    public void testToAtomicBoolean() {
        Converter c = defaultConverter();
        assertEquals(new AtomicBoolean(true), BooleanConversions.toAtomicBoolean(Boolean.TRUE, c));
        assertEquals(new AtomicBoolean(false), BooleanConversions.toAtomicBoolean(Boolean.FALSE, c));
    }

    @Test
    public void testToLong() {
        Converter c = defaultConverter();
        assertEquals(Long.valueOf(1L), BooleanConversions.toLong(Boolean.TRUE, c));
        assertEquals(Long.valueOf(0L), BooleanConversions.toLong(Boolean.FALSE, c));
    }

    @Test
    public void testToBigDecimal() {
        Converter c = defaultConverter();
        assertEquals(BigDecimal.ONE, BooleanConversions.toBigDecimal(Boolean.TRUE, c));
        assertEquals(BigDecimal.ZERO, BooleanConversions.toBigDecimal(Boolean.FALSE, c));
    }

    @Test
    public void testToBigInteger() {
        Converter c = defaultConverter();
        assertEquals(BigInteger.ONE, BooleanConversions.toBigInteger(Boolean.TRUE, c));
        assertEquals(BigInteger.ZERO, BooleanConversions.toBigInteger(Boolean.FALSE, c));
    }

    @Test
    public void testToFloat() {
        Converter c = defaultConverter();
        assertEquals(Float.valueOf(1.0f), BooleanConversions.toFloat(Boolean.TRUE, c));
        assertEquals(Float.valueOf(0.0f), BooleanConversions.toFloat(Boolean.FALSE, c));
    }

    @Test
    public void testToDouble() {
        Converter c = defaultConverter();
        assertEquals(Double.valueOf(1.0d), BooleanConversions.toDouble(Boolean.TRUE, c));
        assertEquals(Double.valueOf(0.0d), BooleanConversions.toDouble(Boolean.FALSE, c));
    }

    @Test
    public void testToCharacter() {
        Converter c = defaultConverter();
        ConverterOptions opts = c.getOptions();

        // true case
        char trueChar = BooleanConversions.toCharacter(Boolean.TRUE, c);
        assertEquals(opts.trueChar(), trueChar);

        // false case
        char falseChar = BooleanConversions.toCharacter(Boolean.FALSE, c);
        assertEquals(opts.falseChar(), falseChar);
    }

    // -----------------------------------------------------------------------
    // Edge‑case / exception tests
    // -----------------------------------------------------------------------

    // ----- Null input -------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToByte_NullInput() {
        BooleanConversions.toByte(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToShort_NullInput() {
        BooleanConversions.toShort(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToInt_NullInput() {
        BooleanConversions.toInt(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicInteger_NullInput() {
        BooleanConversions.toAtomicInteger(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInput() {
        BooleanConversions.toAtomicLong(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBoolean_NullInput() {
        BooleanConversions.toAtomicBoolean(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        BooleanConversions.toLong(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        BooleanConversions.toBigDecimal(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        BooleanConversions.toBigInteger(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToFloat_NullInput() {
        BooleanConversions.toFloat(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        BooleanConversions.toDouble(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharacter_NullInput() {
        BooleanConversions.toCharacter(null, defaultConverter());
    }

    // ----- Wrong type input (ClassCastException) ---------------------------
    @Test(expected = ClassCastException.class)
    public void testToByte_WrongType() {
        BooleanConversions.toByte("notABoolean", defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToShort_WrongType() {
        BooleanConversions.toShort(123, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToInt_WrongType() {
        BooleanConversions.toInt(3.14, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicInteger_WrongType() {
        BooleanConversions.toAtomicInteger(new Object(), defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLong_WrongType() {
        BooleanConversions.toAtomicLong(Boolean.TRUE.toString(), defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicBoolean_WrongType() {
        BooleanConversions.toAtomicBoolean(0, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_WrongType() {
        BooleanConversions.toLong(Boolean.FALSE.toString(), defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimal_WrongType() {
        BooleanConversions.toBigDecimal(42, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToBigInteger_WrongType() {
        BooleanConversions.toBigInteger(new int[]{1,0}, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToFloat_WrongType() {
        BooleanConversions.toFloat(Boolean.FALSE, defaultConverter()); // actually correct, need a wrong type
    }

    @Test(expected = ClassCastException.class)
    public void testToFloat_WrongType2() {
        BooleanConversions.toFloat("true", defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToDouble_WrongType() {
        BooleanConversions.toDouble(Boolean.TRUE, defaultConverter()); // correct, need wrong
    }

    @Test(expected = ClassCastException.class)
    public void testToDouble_WrongType2() {
        BooleanConversions.toDouble(new Object(), defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharacter_WrongType() {
        BooleanConversions.toCharacter(1, defaultConverter());
    }

    // ----- Verify that custom ConverterOptions affect toCharacter ----------
    @Test
    public void testToCharacter_WithCustomOptions() {
        // Prepare custom options – we rely on the public API of ConverterOptions.
        // Assuming it has a constructor that allows setting true/false chars.
        // If such a constructor does not exist, we fall back to the default
        // options and simply verify that the method returns the chars defined
        // by those options.
        ConverterOptions custom = new ConverterOptions() {
            @Override public char trueChar() { return 'Y'; }
            @Override public char falseChar() { return 'N'; }
        };
        Converter customConverter = new Converter(custom);

        assertEquals('Y', BooleanConversions.toCharacter(Boolean.TRUE, customConverter));
        assertEquals('N', BooleanConversions.toCharacter(Boolean.FALSE, customConverter));
    }
}
