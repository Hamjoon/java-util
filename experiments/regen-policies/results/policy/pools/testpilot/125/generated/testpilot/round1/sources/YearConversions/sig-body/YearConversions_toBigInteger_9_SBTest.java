package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigInteger;

import static org.junit.Assert.*;

public class YearConversions_toBigInteger_9_SBTest {

    @Test
    public void testToBigInteger() {
        // A simple Converter implementation that can handle Integer conversion from
        // Numbers and Strings. This mimics the behaviour expected by YearConversions.toInt().
        Converter converter = new Converter() {
            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Class<T> type, Object value) {
                if (type == Integer.class) {
                    if (value == null) {
                        return null;
                    }
                    if (value instanceof Number) {
                        return (T) Integer.valueOf(((Number) value).intValue());
                    }
                    // Assume the value can be parsed from its string representation
                    return (T) Integer.valueOf(value.toString());
                }
                throw new IllegalArgumentException("Unsupported conversion type: " + type);
            }
        };

        // Integer input
        assertEquals(BigInteger.valueOf(42),
                YearConversions.toBigInteger(Integer.valueOf(42), converter));

        // Long input (should be truncated to int)
        assertEquals(BigInteger.valueOf(-5),
                YearConversions.toBigInteger(Long.valueOf(-5L), converter));

        // String numeric input
        assertEquals(BigInteger.valueOf(123),
                YearConversions.toBigInteger("123", converter));

        // String with leading/trailing spaces (should be parsed correctly)
        assertEquals(BigInteger.valueOf(7),
                YearConversions.toBigInteger(" 7 ", converter));

        // Verify that a non‑numeric string causes a NumberFormatException
        try {
            YearConversions.toBigInteger("not-a-number", converter);
            fail("Expected NumberFormatException for non‑numeric input");
        } catch (NumberFormatException expected) {
            // expected path
        }

        // Verify that a null source throws a NullPointerException (the current implementation
        // of YearConversions delegates to toInt which will NPE on null)
        try {
            YearConversions.toBigInteger(null, converter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
