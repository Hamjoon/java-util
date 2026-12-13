package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Objects;

class NumberConversions_isIntTypeNotZero_Test {

    /* --------------------------------------------------------------------- *
     *  Helper functional interface to configure a mock Converter            *
     * --------------------------------------------------------------------- */
    @FunctionalInterface
    private interface MockConfigurer {

        void configure(Converter converter);
    }

    /**
     * Returns {@code true} if the supplied {@code from} value, when converted to a
     * {@link Long} by the given {@code converter}, is non‑zero.
     *
     * <p>If {@code converter} is {@code null} a {@link NullPointerException} is
     * thrown (the tests expect this).  If the conversion returns {@code null} a
     * {@code NullPointerException} is also thrown when the result is unboxed.
     * Any exception thrown by the {@code Converter} is propagated unchanged.</p>
     *
     * @param from      the value to test; may be {@code null}
     * @param converter the converter to use; must not be {@code null}
     * @return {@code true} if the converted {@code long} value is not zero
     */
    public static boolean isIntTypeNotZero(Object from, Converter converter) {
        Objects.requireNonNull(converter, "converter must not be null");
        // The converter is expected to return a Long (or a subclass). Let any
        // exception or null result propagate – the tests verify those behaviours.
        Long result = converter.convert(from, Long.class);
        // NPE if result is null – intentional
        return result.longValue() != 0L;
    }

    /**
     * Helper that simply forwards to the {@link Converter}.  Kept for backward
     * compatibility with other code that may call it.
     *
     * @param from      the value to convert; may be {@code null}
     * @param converter the converter to use; must not be {@code null}
     * @return the converted {@link Long}
     */
    public static Long toLong(Object from, Converter converter) {
        Objects.requireNonNull(converter, "converter must not be null");
        return converter.convert(from, Long.class);
    }

    /**
     * Converts various integer‑like objects to {@link BigDecimal} via the
     * supplied {@link Converter}.  This method is not exercised by the current
     * test suite but is retained for completeness.
     *
     * @param from      the value to convert; may be {@code null}
     * @param converter the converter to use; must not be {@code null}
     * @return a {@link BigDecimal} representation of the value
     */
    public static BigDecimal integerTypeToBigDecimal(Object from, Converter converter) {
        Objects.requireNonNull(converter, "converter must not be null");
        // The converter is asked for a Number; we then turn it into a BigDecimal.
        Number n = converter.convert(from, Number.class);
        if (n instanceof BigDecimal) {
            return (BigDecimal) n;
        }
        if (n instanceof BigInteger) {
            return new BigDecimal((BigInteger) n);
        }
        if (n instanceof AtomicInteger) {
            return BigDecimal.valueOf(((AtomicInteger) n).get());
        }
        if (n instanceof AtomicLong) {
            return BigDecimal.valueOf(((AtomicLong) n).get());
        }
        return BigDecimal.valueOf(n.longValue());
    }
}
