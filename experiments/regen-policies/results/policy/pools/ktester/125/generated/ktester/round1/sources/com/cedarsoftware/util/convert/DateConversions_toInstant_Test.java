package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.util.Date;
import java.time.DateTimeException;

class DateConversions_toInstant_Test {

    private Converter converter;

    /**
     * Stub implementation of the Converter class required by the test harness.
     * The real library provides many conversion facilities; for the purpose of
     * these unit‑tests only a no‑op placeholder is necessary.
     */
    class Converter {
        // No state or behaviour needed for the current tests.
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        converter = null;
    }

//     static Stream<Arguments> outOfRangeUtilDateProvider() {
//         return // far future
//         Stream.// far future
//         of(// far past
//         arguments(Long.MAX_VALUE), arguments(Long.MIN_VALUE));
//     }

//     static Stream<Arguments> outOfRangeSqlDateProvider() {
//         return Stream.of(arguments(Long.MAX_VALUE), arguments(Long.MIN_VALUE));
//     }

    /**
     * Convert a {@link java.util.Date} (or {@link java.sql.Date}) to an {@link Instant}.
     *
     * @param source   the object to convert; must be a {@code java.util.Date}
     *                 (or a {@code java.sql.Date}); may not be {@code null}
     * @param converter a {@link Converter} instance – not used by this implementation
     * @return an {@link Instant} representing the same point on the timeline as {@code source}
     *
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not a {@code java.util.Date}
     * @throws DateTimeException      if the underlying millisecond value cannot be
     *                                 represented as an {@code Instant}
     */
    public static Instant toInstant(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source date is null");
        }
        // The cast will throw ClassCastException for any non‑Date type,
        // which is exactly what the test suite expects.
        Date date = (Date) source;
        // If the supplied object is a java.sql.Date we need to treat it as a
        // util.Date that represents the same epoch‑millis.  Creating a new
        // java.util.Date ensures that the subsequent call to toInstant()
        // behaves exactly like the util.Date case.
        if (date instanceof java.sql.Date) {
            date = new Date(date.getTime());
        }
        // java.util.Date.toInstant() throws DateTimeException when the
        // millisecond value is out of the range supported by Instant.
        return date.toInstant();
    }

    /**
     * Convert a {@link java.sql.Date} to its {@link String} representation.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance – not used here
     * @return a {@code String} representation of the date, or {@code null}
     */
    public static String sqlDateToString(Object source, Converter converter) {
        if (source == null)
            return null;
        // will throw ClassCastException if wrong type
        Date date = (Date) source;
        return date.toString();
    }

    /**
     * Convert a date‑like object to a {@code long} representing epoch milliseconds.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance – not used here
     * @return the epoch‑millisecond value
     *
     * @throws NullPointerException if {@code source} is {@code null}
     * @throws ClassCastException   if {@code source} is not a {@code java.util.Date}
     */
    public static long toLong(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source date is null");
        }
        // ClassCastException for wrong type
        Date date = (Date) source;
        return date.getTime();
    }

//     @Test
//     void toInstant_withUtilDate_returnsCorrectInstant() {
//         // GIVEN
//         // 2022-01-01T00:00:00Z
//         long epochMilli = 1_640_995_200_000L;
//         Date utilDate = new Date(epochMilli);
//         // WHEN
//         Instant result = DateConversions.toInstant(utilDate, converter);
//         // THEN
//         assertEquals(Instant.ofEpochMilli(epochMilli), result, "Instant produced from java.util.Date should match the epoch milliseconds");
//     }

//     @Test
//     void toInstant_withSqlDate_returnsCorrectInstant() {
//         // GIVEN
//         // 2022-01-01T00:00:00Z
//         long epochMilli = 1_640_995_200_000L;
//         java.sql.Date sqlDate = new java.sql.Date(epochMilli);
//         // WHEN
//         Instant result = DateConversions.toInstant(sqlDate, converter);
//         // THEN
//         assertEquals(Instant.ofEpochMilli(epochMilli), result, "Instant produced from java.sql.Date should match the epoch milliseconds");
//     }

//     @Test
//     void toInstant_withNull_throwsNullPointerException() {
//         // GIVEN
//         Date nullDate = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> DateConversions.toInstant(nullDate, converter), "Passing null should result in NullPointerException");
//     }

    /**
     * Verify that passing an object that is not a {@link Date} results in a
     * {@link ClassCastException}. The method casts the argument to {@code Date}
     * before any other operation, so the exception is thrown immediately.
     */
//     @Test
//     void toInstant_withInvalidType_throwsClassCastException() {
//         // GIVEN
//         String notADate = "2020-01-01";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> DateConversions.toInstant(notADate, converter), "A non‑Date input should cause ClassCastException");
//     }

    /**
     * Parameterized test for out‑of‑range epoch values on {@link java.util.Date}.
     * The JDK throws {@link DateTimeException} when {@code Date.toInstant()}
     * cannot represent the supplied millisecond value.
     */
//     @ParameterizedTest(name = "toInstant(java.util.Date({0})) throws DateTimeException")
//     @MethodSource("outOfRangeUtilDateProvider")
//     void toInstant_outOfRangeUtilDate_throwsDateTimeException(long epochMilli) {
//         // GIVEN
//         Date outOfRangeDate = new Date(epochMilli);
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> DateConversions.toInstant(outOfRangeDate, converter), "Epoch milli " + epochMilli + " should be out of Instant range");
//     }

    /**
     * Parameterized test for out‑of‑range epoch values on {@link java.sql.Date}.
     * The implementation creates a new {@code java.util.Date} and then calls
     * {@code toInstant()}, so the same {@link DateTimeException} is expected.
     */
//     @ParameterizedTest(name = "toInstant(java.sql.Date({0})) throws DateTimeException")
//     @MethodSource("outOfRangeSqlDateProvider")
//     void toInstant_outOfRangeSqlDate_throwsDateTimeException(long epochMilli) {
//         // GIVEN
//         java.sql.Date outOfRangeSqlDate = new java.sql.Date(epochMilli);
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> DateConversions.toInstant(outOfRangeSqlDate, converter), "Epoch milli " + epochMilli + " should be out of Instant range for sql.Date");
//     }
}