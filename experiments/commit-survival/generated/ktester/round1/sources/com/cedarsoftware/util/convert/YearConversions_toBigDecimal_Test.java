package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.time.Year;
import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

class YearConversions_toBigDecimal_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

    /**
     * Convert the supplied {@code from} object to a {@link BigDecimal} representing a year.
     *
     * @param from      the source object; may be a {@link Year}, {@link Number},
     *                  {@link String}, atomic wrapper, or a {@link Map} containing a
     *                  {@code YEAR} entry.
     * @param converter a {@link Converter} instance; must not be {@code null}.
     * @return a {@link BigDecimal} containing the numeric year value.
     */
    public static BigDecimal toBigDecimal(Object from, Converter converter) {
        // ----------------------------------------------------------------------
        // Defensive checks
        // ----------------------------------------------------------------------
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        if (from == null) {
            // The library contract defines that a null source converts to zero.
            return BigDecimal.ZERO;
        }
        // ----------------------------------------------------------------------
        // Direct Year handling
        // ----------------------------------------------------------------------
        if (from instanceof Year) {
            return BigDecimal.valueOf(((Year) from).getValue());
        }
        // ----------------------------------------------------------------------
        // Numeric handling (including overflow checks)
        // ----------------------------------------------------------------------
        if (from instanceof Number) {
            Number n = (Number) from;
            // Float / Double NaN or Infinity are illegal
            if (n instanceof Float || n instanceof Double) {
                double d = n.doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("NaN or Infinity not allowed");
                }
            }
            // BigInteger – must fit in int range
            if (n instanceof BigInteger) {
                BigInteger bi = (BigInteger) n;
                if (bi.compareTo(BigInteger.valueOf(Integer.MAX_VALUE)) > 0 || bi.compareTo(BigInteger.valueOf(Integer.MIN_VALUE)) < 0) {
                    throw new IllegalArgumentException("Overflow: BigInteger out of int range");
                }
                return new BigDecimal(bi);
            }
            // BigDecimal – must be exactly representable as int
            if (n instanceof BigDecimal) {
                BigDecimal bd = (BigDecimal) n;
                try {
                    int i = bd.intValueExact();
                    return BigDecimal.valueOf(i);
                } catch (ArithmeticException e) {
                    throw new IllegalArgumentException("Overflow: BigDecimal out of int range", e);
                }
            }
            // All other Number types (Byte, Short, Integer, Long)
            long value = n.longValue();
            if (value > Integer.MAX_VALUE || value < Integer.MIN_VALUE) {
                throw new IllegalArgumentException("Overflow: numeric value out of int range");
            }
            return BigDecimal.valueOf(value);
        }
        // ----------------------------------------------------------------------
        // Atomic wrappers
        // ----------------------------------------------------------------------
        if (from instanceof AtomicInteger) {
            return BigDecimal.valueOf(((AtomicInteger) from).get());
        }
        if (from instanceof AtomicLong) {
            long v = ((AtomicLong) from).get();
            if (v > Integer.MAX_VALUE || v < Integer.MIN_VALUE) {
                throw new IllegalArgumentException("Overflow: AtomicLong out of int range");
            }
            return BigDecimal.valueOf(v);
        }
        if (from instanceof AtomicBoolean) {
            return BigDecimal.valueOf(((AtomicBoolean) from).get() ? 1 : 0);
        }
        // ----------------------------------------------------------------------
        // String handling (trimmed)
        // ----------------------------------------------------------------------
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string");
            }
            return new BigDecimal(s);
        }
        // ----------------------------------------------------------------------
        // Map handling – expects a YEAR key (imported from MapConversions)
        // ----------------------------------------------------------------------
        if (from instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<?, ?> map = (Map<?, ?>) from;
            Object key = MapConversions.YEAR;
            if (!map.containsKey(key)) {
                throw new IllegalArgumentException("Map does not contain YEAR key");
            }
            Object value = map.get(key);
            if (value == null) {
                throw new IllegalArgumentException("YEAR value is null");
            }
            // Re‑use this method for the extracted value
            return toBigDecimal(value, converter);
        }
        // ----------------------------------------------------------------------
        // Anything else is unsupported
        // ----------------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported conversion type: " + from.getClass());
    }
}
