package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicBooleanConversionsTest {

    // Helper method to create a default Converter – the constructor signature is known from the API.
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToByte_trueAndFalse() {
        Converter conv = defaultConverter();

        assertEquals(CommonValues.BYTE_ONE, AtomicBooleanConversions.toByte(new AtomicBoolean(true), conv));
        assertEquals(CommonValues.BYTE_ZERO, AtomicBooleanConversions.toByte(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToShort_trueAndFalse() {
        Converter conv = defaultConverter();

        assertEquals(CommonValues.SHORT_ONE, AtomicBooleanConversions.toShort(new AtomicBoolean(true), conv));
        assertEquals(CommonValues.SHORT_ZERO, AtomicBooleanConversions.toShort(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToInt_trueAndFalse() {
        Converter conv = defaultConverter();

        assertEquals(CommonValues.INTEGER_ONE, AtomicBooleanConversions.toInt(new AtomicBoolean(true), conv));
        assertEquals(CommonValues.INTEGER_ZERO, AtomicBooleanConversions.toInt(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToLong_trueAndFalse() {
        Converter conv = defaultConverter();

        assertEquals(CommonValues.LONG_ONE, AtomicBooleanConversions.toLong(new AtomicBoolean(true), conv));
        assertEquals(CommonValues.LONG_ZERO, AtomicBooleanConversions.toLong(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToFloat_trueAndFalse() {
        Converter conv = defaultConverter();

        assertEquals(CommonValues.FLOAT_ONE, AtomicBooleanConversions.toFloat(new AtomicBoolean(true), conv));
        assertEquals(CommonValues.FLOAT_ZERO, AtomicBooleanConversions.toFloat(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToDouble_trueAndFalse() {
        Converter conv = defaultConverter();

        assertEquals(CommonValues.DOUBLE_ONE, AtomicBooleanConversions.toDouble(new AtomicBoolean(true), conv));
        assertEquals(CommonValues.DOUBLE_ZERO, AtomicBooleanConversions.toDouble(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToBoolean_trueAndFalse() {
        Converter conv = defaultConverter();

        assertTrue(AtomicBooleanConversions.toBoolean(new AtomicBoolean(true), conv));
        assertFalse(AtomicBooleanConversions.toBoolean(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToAtomicBoolean_returnsNewInstance() {
        Converter conv = defaultConverter();

        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, conv);

        // Must be equal in value but not the same reference
        assertEquals(original.get(), result.get());
        assertNotSame(original, result);
    }

    @Test
    public void testToAtomicInteger_trueAndFalse() {
        Converter conv = defaultConverter();

        AtomicInteger trueResult = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(true), conv);
        AtomicInteger falseResult = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(false), conv);

        assertEquals(1, trueResult.get());
        assertEquals(0, falseResult.get());
    }

    @Test
    public void testToAtomicLong_trueAndFalse() {
        Converter conv = defaultConverter();

        AtomicLong trueResult = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(true), conv);
        AtomicLong falseResult = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(false), conv);

        assertEquals(1L, trueResult.get());
        assertEquals(0L, falseResult.get());
    }

    @Test
    public void testToCharacter_usesConverterOptions() {
        Converter conv = defaultConverter();
        ConverterOptions opts = conv.getOptions();

        char expectedTrue = opts.trueChar();
        char expectedFalse = opts.falseChar();

        assertEquals(expectedTrue, (char) AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), conv));
        assertEquals(expectedFalse, (char) AtomicBooleanConversions.toCharacter(new AtomicBoolean(false), conv));
    }

    @Test
    public void testToBigDecimal_trueAndFalse() {
        Converter conv = defaultConverter();

        BigDecimal trueResult = AtomicBooleanConversions.toBigDecimal(new AtomicBoolean(true), conv);
        BigDecimal falseResult = AtomicBooleanConversions.toBigDecimal(new AtomicBoolean(false), conv);

        assertEquals(BigDecimal.ONE, trueResult);
        assertEquals(BigDecimal.ZERO, falseResult);
    }

    @Test
    public void testToBigInteger_trueAndFalse() {
        Converter conv = defaultConverter();

        BigInteger trueResult = AtomicBooleanConversions.toBigInteger(new AtomicBoolean(true), conv);
        BigInteger falseResult = AtomicBooleanConversions.toBigInteger(new AtomicBoolean(false), conv);

        assertEquals(BigInteger.ONE, trueResult);
        assertEquals(BigInteger.ZERO, falseResult);
    }

    @Test(expected = NullPointerException.class)
    public void testNullInputThrowsNPE() {
        Converter conv = defaultConverter();
        // All conversion methods cast the input to AtomicBoolean without a null check.
        AtomicBooleanConversions.toByte(null, conv);
    }
}
