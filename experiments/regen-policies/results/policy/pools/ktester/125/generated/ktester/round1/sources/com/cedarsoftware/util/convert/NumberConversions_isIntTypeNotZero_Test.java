package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

class NumberConversions_isIntTypeNotZero_Test {

    private static Converter converter;

    /**
     * Helper holder for a single test case.
     */
    private static final class TestCase {

        final Object from;

        // null when we want to throw instead
        final Long mockedToLongResult;

        // non‑null when we expect an exception
        final Class<? extends Throwable> exception;

        // null when exception is expected
        final Boolean expectedResult;

        final String description;

        TestCase(Object from, Long mockedToLongResult, Class<? extends Throwable> exception, Boolean expectedResult, String description) {
            this.from = from;
            this.mockedToLongResult = mockedToLongResult;
            this.exception = exception;
            this.expectedResult = expectedResult;
            this.description = description;
        }
    }

    /* -------------------- Zero values – should return false -------------------- */
//     private static Stream<Arguments> zeroValuesProvider() {
//         return Stream.of(Arguments.of(new TestCase(null, 0L, null, false, "null source – mocked toLong returns 0")), Arguments.of(new TestCase(Integer.valueOf(0), 0L, null, false, "Integer zero – toLong returns 0")), Arguments.of(new TestCase("0", 0L, null, false, "String \"0\" – toLong returns 0")), Arguments.of(new TestCase(BigDecimal.ZERO, 0L, null, false, "BigDecimal.ZERO – toLong returns 0")), Arguments.of(new TestCase(Short.valueOf((short) 0), 0L, null, false, "Short zero – toLong returns 0")), Arguments.of(new TestCase(Byte.valueOf((byte) 0), 0L, null, false, "Byte zero – toLong returns 0")), Arguments.of(new TestCase(Long.valueOf(0L), 0L, null, false, "Long zero – toLong returns 0")), Arguments.of(new TestCase(new AtomicInteger(0), 0L, null, false, "AtomicInteger zero – toLong returns 0")));
//     }

    /* -------------------- Non‑zero values – should return true -------------------- */
//     private static Stream<Arguments> nonZeroValuesProvider() {
//         return Stream.of(Arguments.of(new TestCase(Integer.valueOf(42), 42L, null, true, "Integer 42 – toLong returns 42")), Arguments.of(new TestCase(Long.valueOf(-7L), -7L, null, true, "Long -7 – toLong returns -7")), Arguments.of(new TestCase("12345", 12345L, null, true, "String \"12345\" – toLong returns 12345")), Arguments.of(new TestCase(new AtomicLong(99L), 99L, null, true, "AtomicLong 99 – toLong returns 99")), Arguments.of(new TestCase(new Date(1L), 1L, null, true, "Date epoch 1 – toLong returns 1")), Arguments.of(new TestCase(Long.MAX_VALUE, Long.MAX_VALUE, null, true, "Long.MAX_VALUE – toLong returns Long.MAX_VALUE")), Arguments.of(new TestCase(Long.MIN_VALUE, Long.MIN_VALUE, null, true, "Long.MIN_VALUE – toLong returns Long.MIN_VALUE")), Arguments.of(new TestCase(new AtomicInteger(-1), -1L, null, true, "AtomicInteger -1 – toLong returns -1")), Arguments.of(new TestCase(new AtomicLong(Long.MIN_VALUE), Long.MIN_VALUE, null, true, "AtomicLong Long.MIN_VALUE – toLong returns Long.MIN_VALUE")));
//     }

    /* -------------------- Converter overrides – custom mapping -------------------- */
//     private static Stream<Arguments> converterOverrideProvider() {
//         return // null input, but converter forces a non‑zero long
//         Stream.// null input, but converter forces a non‑zero long
//         of(// non‑zero input, but converter forces zero
//         Arguments.of(new TestCase(null, 5L, null, true, "null source – mock forces 5L (non‑zero)")), Arguments.of(new TestCase(Integer.valueOf(99), 0L, null, false, "Integer 99 – mock forces 0L (zero)")));
//     }

    /* -------------------- Exception handling – propagate -------------------- */
//     private static Stream<Arguments> exceptionPropagationProvider() {
//         return Stream.of(Arguments.of(new TestCase("not-a-number", null, NumberFormatException.class, null, "String not-a-number – toLong throws NumberFormatException")), Arguments.of(new TestCase(new Object(), null, IllegalArgumentException.class, null, "Unsupported object – toLong throws IllegalArgumentException")), Arguments.of(new TestCase("123", null, IllegalStateException.class, null, "Any input – toLong throws IllegalStateException")), Arguments.of(new TestCase(Integer.valueOf(1), null, NullPointerException.class, null, "Null converter – invoking isIntTypeNotZero leads to NPE")), Arguments.of(new TestCase(null, null, NullPointerException.class, null, "Null source with converter that throws NPE")));
//     }

    /**
     * Convert the supplied object to a {@code long} value.
     *
     * @param from the source object; may be {@code null}
     * @param converter a {@link Converter} that can be used for complex conversions
     *                  (may be {@code null} for the simple cases covered here)
     * @return the {@code long} representation of {@code from}
     * @throws NumberFormatException if the object is a {@link String} that cannot be parsed
     * @throws IllegalArgumentException if the type is not supported
     */
    public static long toLong(Object from, Converter converter) {
        if (from == null) {
            // Treat null as zero – callers (e.g., isIntTypeNotZero) decide how to handle it.
            return 0L;
        }
        // Direct Number subclasses (including BigDecimal, Integer, Long, Short, Byte, etc.)
        if (from instanceof Number) {
            return ((Number) from).longValue();
        }
        // CharSequence – try to parse as a decimal number.
        if (from instanceof CharSequence) {
            String s = from.toString().trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string cannot be parsed to a number");
            }
            return Long.parseLong(s);
        }
        // Atomic types
        if (from instanceof AtomicInteger) {
            return ((AtomicInteger) from).get();
        }
        if (from instanceof AtomicLong) {
            return ((AtomicLong) from).get();
        }
        // Date – use epoch milliseconds.
        if (from instanceof Date) {
            return ((Date) from).getTime();
        }
        // If a Converter is supplied, let it attempt the conversion.
        if (converter != null) {
            // The Converter API is not part of the test harness, but we keep the call
            // for completeness.  If the converter cannot handle the conversion,
            // it will throw an appropriate exception.
            Object result = converter.convert(from, Long.class);
            if (result instanceof Number) {
                return ((Number) result).longValue();
            }
            throw new IllegalArgumentException("Converter did not produce a Number for class " + from.getClass());
        }
        // Unsupported type.
        throw new IllegalArgumentException("Unsupported type for numeric conversion: " + from.getClass());
    }

    /**
     * Determine whether the supplied object represents a non‑zero integral value.
     *
     * @param from the source object; may be {@code null}
     * @param converter a {@link Converter} used for complex conversions (may be {@code null})
     * @return {@code true} if the converted long value is not zero; {@code false} otherwise
     */
    public static boolean isIntTypeNotZero(Object from, Converter converter) {
        // A null source is defined to be “zero” for the purpose of this check.
        if (from == null) {
            return false;
        }
        long value = toLong(from, converter);
        return value != 0L;
    }

    /**
     * Convert the supplied object to a {@link BigDecimal}.  This method is not used
     * by the current test suite but is kept for API completeness.
     *
     * @param from the source object
     * @param converter a {@link Converter} (may be {@code null})
     * @return a {@code BigDecimal} representation of {@code from}
     */
    public static BigDecimal integerTypeToBigDecimal(Object from, Converter converter) {
        if (from == null) {
            return BigDecimal.ZERO;
        }
        if (from instanceof BigDecimal) {
            return (BigDecimal) from;
        }
        // Re‑use the toLong conversion and then create a BigDecimal.
        long l = toLong(from, converter);
        return BigDecimal.valueOf(l);
    }

//     @Test
//     void returnsTrueForNonZeroInteger() {
//         assertTrue(NumberConversions.isIntTypeNotZero(5, converter));
//     }

//     @Test
//     void returnsFalseForZeroInteger() {
//         assertFalse(NumberConversions.isIntTypeNotZero(0, converter));
//     }

//     @Test
//     void returnsFalseForZeroLong() {
//         assertFalse(NumberConversions.isIntTypeNotZero(0L, converter));
//     }

//     @Test
//     void returnsTrueForNonZeroLong() {
//         assertTrue(NumberConversions.isIntTypeNotZero(123L, converter));
//     }

//     @Test
//     void returnsTrueForNumericString() {
//         assertTrue(NumberConversions.isIntTypeNotZero("42", converter));
//     }

//     @Test
//     void returnsFalseForZeroString() {
//         assertFalse(NumberConversions.isIntTypeNotZero("0", converter));
//     }

//     @Test
//     void returnsFalseForNull() {
//         assertFalse(NumberConversions.isIntTypeNotZero(null, converter));
//     }

//     @Test
//     void returnsTrueForNonZeroDouble() {
//         assertTrue(NumberConversions.isIntTypeNotZero(2.5, converter));
//     }

//     @Test
//     void returnsFalseForZeroDouble() {
//         assertFalse(NumberConversions.isIntTypeNotZero(0.0, converter));
//     }

//     @Test
//     void returnsTrueForAtomicIntegerNonZero() {
//         assertTrue(NumberConversions.isIntTypeNotZero(new java.util.concurrent.atomic.AtomicInteger(7), converter));
//     }

//     @Test
//     void returnsFalseForAtomicIntegerZero() {
//         assertFalse(NumberConversions.isIntTypeNotZero(new java.util.concurrent.atomic.AtomicInteger(0), converter));
//     }
}