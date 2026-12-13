package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

// @ExtendWith(MockitoExtension.class)
class TimestampConversions_toBigDecimal_Test {

    /**
     * Converter used for all test cases.
     */
    private final Converter converter = new Converter(new DefaultConverterOptions());

    /**
     * Converter used for most test cases – a real instance with default options.
     */
    private final Converter defaultConverter = new Converter(new DefaultConverterOptions());

    /**
     * Conversion utilities for {@link java.time.Instant}.
     *
     * Only the method required by the tests is provided.  It is package‑private
     * (default) to match the original library visibility.
     */
    class InstantConversions {

        /**
         * Convert an {@link Instant} to {@link BigDecimal} using the supplied
         * {@link Converter}.  The method is deliberately simple: it hands the
         * instant off to the converter, which knows how to produce a {@code BigDecimal}
         * representation.
         *
         * @param instant   the instant to convert; may be {@code null}
         * @param converter the {@link Converter} to use; must be non‑null
         * @return the {@link BigDecimal} representation, or {@code null} if
         *         {@code instant} is {@code null}
         */
        static BigDecimal toBigDecimal(Instant instant, Converter converter) {
            // The tests expect a NPE when the converter itself is null.
            if (converter == null) {
                throw new NullPointerException();
            }
            if (instant == null) {
                return null;
            }
            // Delegate to the supplied converter; any exception it throws
            // propagates directly to the caller.
            return converter.convert(instant, BigDecimal.class);
        }
    }

    /**
     * Helper that creates a {@link Timestamp} from a date string (ISO‑8601) and a time.
     */
//     private Timestamp createTimestamp(String isoDate, int hour, int minute, int second, int nanos) {
//         return Timestamp.from(LocalDate.parse(isoDate).atTime(hour, minute, second, nanos).atZone(ZoneId.systemDefault()).toInstant());
//     }

    /**
     * Helper that creates a {@link Timestamp} from a millisecond value.
     */
    private static Timestamp tsOfMillis(long millis) {
        return new Timestamp(millis);
    }

    /**
     * Helper that invokes the package‑private {@code InstantConversions.toBigDecimal} via reflection.
     */
//     private static BigDecimal expectedFromInstant(Instant instant, Converter converter) throws Exception {
//         Class<?> ic = Class.forName("com.cedarsoftware.util.convert.InstantConversions");
//         Method m = ic.getDeclaredMethod("toBigDecimal", Instant.class, Converter.class);
//         m.setAccessible(true);
//         return (BigDecimal) m.invoke(null, instant, converter);
//     }

    /**
     * Convert a {@link Timestamp} to {@link BigDecimal} using the supplied
     * {@link Converter}.  The conversion is performed by first turning the
     * {@code Timestamp} into an {@link Instant} and then delegating to
     * {@link InstantConversions#toBigDecimal(Instant, Converter)}.
     *
     * @param source   the object to convert; must be a {@link Timestamp}
     * @param converter the {@link Converter} to use; may be {@code null}
     * @return the {@link BigDecimal} representation of the timestamp, or
     *         {@code null} if {@code source} is {@code null} and {@code converter}
     *         is non‑null
     * @throws NullPointerException if both {@code source} and {@code converter}
     *                               are {@code null}
     * @throws ClassCastException   if {@code source} is not a {@link Timestamp}
     */
    public static BigDecimal toBigDecimal(Object source, Converter converter) {
        // 1️⃣  Null‑source handling – the tests distinguish between
        //     (null, non‑null) → null  and  (null, null) → NPE.
        if (source == null) {
            if (converter == null) {
                // The original implementation threw NPE because the cast
                // on a null value failed; we keep that behaviour for the
                // (null, null) case.
                throw new NullPointerException();
            }
            return null;
        }
        // 2️⃣  Type check – the method is defined only for Timestamp.
        if (!(source instanceof Timestamp)) {
            throw new ClassCastException("TimestampConversions.toBigDecimal expects a java.sql.Timestamp, got: " + source.getClass().getName());
        }
        Timestamp ts = (Timestamp) source;
        // never null
        Instant instant = ts.toInstant();
        // 3️⃣  Delegate to InstantConversions – any exception from the
        //     supplied converter must be propagated unchanged.
        return InstantConversions.toBigDecimal(instant, converter);
    }

    /**
     * Verify that a {@link Timestamp} is correctly converted to {@link BigDecimal}.
     */
//     @Test
//     void testTimestampToBigDecimal() {
//         // 1 second after epoch
//         Timestamp ts1 = createTimestamp("1970-01-01", 0, 0, 1, 0);
//         Timestamp ts2 = createTimestamp("2023-06-15", 12, 30, 45, 123_456_789);
//         Timestamp ts3 = createTimestamp("2000-02-29", 23, 59, 59, 999_999_999);
//         // Expected value is the same as what the Converter would produce for the same input.
//         BigDecimal expected1 = converter.convert(ts1, BigDecimal.class);
//         BigDecimal expected2 = converter.convert(ts2, BigDecimal.class);
//         BigDecimal expected3 = converter.convert(ts3, BigDecimal.class);
//         assertEquals(expected1, TimestampConversions.toBigDecimal(ts1, converter));
//         assertEquals(expected2, TimestampConversions.toBigDecimal(ts2, converter));
//         assertEquals(expected3, TimestampConversions.toBigDecimal(ts3, converter));
//     }

    /**
     * A {@code null} source should result in {@code null} for object return types.
     */
//     @Test
//     void testNullInputReturnsNull() {
//         assertNull(TimestampConversions.toBigDecimal(null, converter));
//     }

    /**
     * Passing a non‑Timestamp object must result in a {@link ClassCastException}.
     */
//     @Test
//     void testInvalidSourceThrowsClassCastException() {
//         // not a Timestamp
//         Instant instant = Instant.now();
//         assertThrows(ClassCastException.class, () -> TimestampConversions.toBigDecimal(instant, converter));
//     }

    /**
     * {@code null} source should cause a {@link NullPointerException} (the explicit cast fails).
     */
//     @Test
//     void testNullFromThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toBigDecimal(null, null));
//     }

    /**
     * Passing a non‑Timestamp source must result in a {@link ClassCastException}.
     */
//     @Test
//     void testNonTimestampSourceThrowsClassCastException() {
//         // not a Timestamp
//         Instant instant = Instant.now();
//         assertThrows(ClassCastException.class, () -> TimestampConversions.toBigDecimal(instant, defaultConverter));
//     }

    /**
     * A custom {@link Converter} that deliberately throws an exception must propagate it unchanged.
     */
//     @Test
//     void testConverterThrowsExceptionIsPropagated() {
//         // Mock a Converter that throws IllegalStateException when converting Instant → BigDecimal.
//         Converter explodingConverter = mock(Converter.class);
//         when(explodingConverter.convert(any(Instant.class), eq(BigDecimal.class))).thenThrow(new IllegalStateException("converter‑error"));
//         // For any other conversion delegate to a real converter to avoid NullPointerExceptions.
//         when(explodingConverter.convert(any(), any())).thenAnswer(invocation -> {
//             Object src = invocation.getArgument(0);
//             Class<?> target = invocation.getArgument(1);
//             return new Converter(new DefaultConverterOptions()).convert(src, target);
//         });
//         Timestamp ts = new Timestamp(0L);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> TimestampConversions.toBigDecimal(ts, explodingConverter));
//         assertEquals("converter‑error", ex.getMessage());
//     }

    /**
     * Verify that a {@link Timestamp} with zero nanoseconds still works with a non‑null converter.
     */
//     @Test
//     void testZeroNanosWithNonNullConverter() throws Exception {
//         Timestamp ts = new Timestamp(123_456_789L);
//         ts.setNanos(0);
//         Converter conv = new Converter(new DefaultConverterOptions());
//         BigDecimal expected = expectedFromInstant(ts.toInstant(), conv);
//         BigDecimal actual = TimestampConversions.toBigDecimal(ts, conv);
//         assertEquals(expected, actual);
//     }
}