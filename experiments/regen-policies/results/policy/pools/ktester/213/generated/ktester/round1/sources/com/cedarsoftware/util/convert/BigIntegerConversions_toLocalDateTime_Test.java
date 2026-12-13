package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigInteger;

// @ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toLocalDateTime_Test {

    private Converter converter;

    private final ConverterOptions options;

    final class ConverterOptions {
        // No options needed for the limited test scenario.
    }

    /* ---------------------------------------------------------------- *
 *  Conversion utilities.
 * ---------------------------------------------------------------- */
    public final class BigIntegerConversions {

        private BigIntegerConversions() {
        }

        /**
         * Convert a supported source object to {@link LocalDateTime}.
         *
         * @param source    the value to convert – may be {@code null}
         * @param converter a non‑null {@link Converter} (required for the
         *                  original library; here it is only validated)
         * @return a {@link LocalDateTime} representation of {@code source},
         *         or {@code null} if {@code source} is {@code null}
         * @throws NullPointerException     if {@code converter} is {@code null}
         * @throws IllegalArgumentException if {@code source} is of an
         *                                   unsupported type
         */
//         public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
//             if (converter == null)
//                 throw new NullPointerException("Converter must not be null");
//             if (source == null)
//                 // null source → null result
//                 return null;
//             // Direct identity conversion
//             if (source instanceof LocalDateTime)
//                 return (LocalDateTime) source;
//             // ZonedDateTime → strip zone
//             if (source instanceof ZonedDateTime)
//                 return ((ZonedDateTime) source).toLocalDateTime();
//             // OffsetDateTime → strip offset
//             if (source instanceof OffsetDateTime)
//                 return ((OffsetDateTime) source).toLocalDateTime();
//             // java.util.Date (includes java.sql.Timestamp and java.sql.Date)
//             if (source instanceof Date) {
//                 Instant instant = ((Date) source).toInstant();
//                 return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//             }
//             // java.time.Instant
//             if (source instanceof Instant)
//                 return LocalDateTime.ofInstant((Instant) source, ZoneId.systemDefault());
//             // java.time.LocalDate → start of day
//             if (source instanceof LocalDate)
//                 return ((LocalDate) source).atStartOfDay();
//             // java.time.LocalTime → combine with epoch date (1970‑01‑01)
//             if (source instanceof LocalTime)
//                 return LocalDateTime.of(LocalDate.ofEpochDay(0), (LocalTime) source);
//             // java.time.OffsetTime → interpret on epoch date, then apply offset
//             if (source instanceof OffsetTime) {
//                 OffsetTime ot = (OffsetTime) source;
//                 Instant instant = ot.atDate(LocalDate.ofEpochDay(0)).toInstant();
//                 return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
//             }
//             // java.util.Calendar (including GregorianCalendar)
//             if (source instanceof Calendar) {
//                 Calendar cal = (Calendar) source;
//                 Instant instant = Instant.ofEpochMilli(cal.getTimeInMillis());
//                 return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//             }
//             // java.math.BigInteger – interpreted as epoch seconds
//             if (source instanceof BigInteger) {
//                 BigInteger bi = (BigInteger) source;
//                 // Guard against a null divisor (should never happen, but
//                 // the original code accessed a field called "nanoseconds").
//                 if (bi == null)
//                     return null;
//                 Instant instant = Instant.ofEpochSecond(bi.longValue());
//                 return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//             }
//             // Anything else is unsupported
//             throw new IllegalArgumentException("Unsupported source type for LocalDateTime conversion: " + source.getClass());
//         }

        /* ---------------------------------------------------------------- *
     *  The following helper methods are not used directly by the test
     *  suite but are provided for completeness and to mirror the
     *  original library's structure.
     * ---------------------------------------------------------------- */
        /**
         * Convert a supported source object to {@link Instant}.
         *
         * @param source    the value to convert
         * @param converter a non‑null {@link Converter}
         * @return an {@link Instant} representation of {@code source}
         * @throws NullPointerException     if {@code converter} is {@code null}
         * @throws IllegalArgumentException if {@code source} is unsupported
         */
//         public static Instant toInstant(Object source, Converter converter) {
//             if (converter == null)
//                 throw new NullPointerException("Converter must not be null");
//             if (source == null)
//                 return null;
//             if (source instanceof Instant)
//                 return (Instant) source;
//             if (source instanceof Date)
//                 return ((Date) source).toInstant();
//             if (source instanceof ZonedDateTime)
//                 return ((ZonedDateTime) source).toInstant();
//             if (source instanceof OffsetDateTime)
//                 return ((OffsetDateTime) source).toInstant();
//             if (source instanceof Calendar)
//                 return Instant.ofEpochMilli(((Calendar) source).getTimeInMillis());
//             if (source instanceof BigInteger)
//                 return Instant.ofEpochSecond(((BigInteger) source).longValue());
//             if (source instanceof LocalDateTime)
//                 return ((LocalDateTime) source).atZone(ZoneId.systemDefault()).toInstant();
//             if (source instanceof LocalDate)
//                 return ((LocalDate) source).atStartOfDay(ZoneId.systemDefault()).toInstant();
//             if (source instanceof LocalTime) {
//                 LocalDate epoch = LocalDate.ofEpochDay(0);
//                 return LocalDateTime.of(epoch, (LocalTime) source).atZone(ZoneId.systemDefault()).toInstant();
//             }
//             if (source instanceof OffsetTime) {
//                 OffsetTime ot = (OffsetTime) source;
//                 return ot.atDate(LocalDate.ofEpochDay(0)).toInstant();
//             }
//             throw new IllegalArgumentException("Unsupported source type for Instant conversion: " + source.getClass());
//         }

        /**
         * Convert a supported source object to {@link ZonedDateTime}.
         *
         * @param source    the value to convert
         * @param converter a non‑null {@link Converter}
         * @return a {@link ZonedDateTime} representation of {@code source}
         * @throws NullPointerException     if {@code converter} is {@code null}
         * @throws IllegalArgumentException if {@code source} is unsupported
         */
        public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
            if (converter == null)
                throw new NullPointerException("Converter must not be null");
            Instant instant = toInstant(source, converter);
            if (instant == null)
                return null;
            // Use the system default zone unless the source already carries a zone.
            if (source instanceof ZonedDateTime)
                return (ZonedDateTime) source;
            if (source instanceof OffsetDateTime)
                return ((OffsetDateTime) source).toZonedDateTime();
            return instant.atZone(ZoneId.systemDefault());
        }
    }

    // -----------------------------------------------------------------
//     private static Stream<Object> unsupportedSources() {
//         return // String
//         Stream.// String
//         of(// Boolean
//         "2023-05-10T15:30:45", // Integer
//         Boolean.TRUE, // Double
//         Integer.valueOf(42), // UUID
//         Double.valueOf(3.1415), // int array
//         UUID.randomUUID(), // Enum
//         new int[] { 2023, 5, 10 }, java.time.Month.JANUARY);
//     }

    public ConverterOptions getOptions() {
        return options;
    }

    /**
     * Verify that a {@link LocalDateTime} passed directly is returned unchanged
     * (aside from possible zone normalisation performed by {@code toZonedDateTime}).
     */
//     @Test
//     void toLocalDateTime_fromLocalDateTime() {
//         // GIVEN
//         // truncate nanos for stable comparison
//         LocalDateTime now = LocalDateTime.now().withNano(0);
//         // WHEN
//         LocalDateTime result = BigIntegerConversions.toLocalDateTime(now, converter);
//         // THEN
//         assertEquals(now, result, "Converting a LocalDateTime should yield an equal LocalDateTime");
//     }

    /**
     * Verify conversion from {@link java.util.Date} to {@link LocalDateTime}.
     */
//     @Test
//     void toLocalDateTime_fromDate() {
//         // GIVEN
//         // A fixed instant for reproducibility
//         Instant instant = Instant.parse("2023-03-15T10:20:30.123Z");
//         Date date = Date.from(instant);
//         ZoneId zone = ZoneId.systemDefault();
//         LocalDateTime expected = instant.atZone(zone).toLocalDateTime();
//         // WHEN
//         LocalDateTime result = BigIntegerConversions.toLocalDateTime(date, converter);
//         // THEN
//         assertEquals(expected, result, "Date should be converted to the correct LocalDateTime in the system default zone");
//     }

    /**
     * Verify conversion from a {@link java.sql.Timestamp} to {@link LocalDateTime}.
     */
//     @Test
//     void toLocalDateTime_fromTimestamp() {
//         // GIVEN
//         Timestamp ts = Timestamp.valueOf("2022-12-01 08:15:30.456789");
//         // Timestamp stores nanoseconds; the conversion should preserve them.
//         LocalDateTime expected = ts.toLocalDateTime();
//         // WHEN
//         LocalDateTime result = BigIntegerConversions.toLocalDateTime(ts, converter);
//         // THEN
//         assertEquals(expected, result, "Timestamp should be converted to an identical LocalDateTime");
//     }

    /**
     * Verify conversion from a {@link java.math.BigInteger} representing epoch seconds.
     * The {@code BigIntegerConversions} class treats a BigInteger as a number of
     * seconds since the epoch when converting to a date‑time type.
     */
//     @Test
//     void toLocalDateTime_fromBigIntegerEpochSeconds() {
//         // GIVEN – epoch seconds for 2023‑05‑10T15:33:20Z
//         BigInteger bigInt = BigInteger.valueOf(1_684_000_000L);
//         // Force UTC to avoid dependence on the host zone
//         TimeZone original = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//         try {
//             LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 33, 20);
//             // WHEN
//             LocalDateTime result = BigIntegerConversions.toLocalDateTime(bigInt, converter);
//             // THEN
//             assertEquals(expected, result, "BigInteger interpreted as epoch seconds should be converted correctly");
//         } finally {
//             TimeZone.setDefault(original);
//         }
//     }

    /**
     * Verify that passing {@code null} returns {@code null} rather than throwing.
     * The conversion chain should short‑circuit for a null source.
     */
//     @Test
//     void toLocalDateTime_fromNull() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         LocalDateTime result = BigIntegerConversions.toLocalDateTime(source, converter);
//         // THEN
//         assertNull(result, "Converting a null source should yield null");
//     }

//     @Test
//     void toLocalDateTime_fromZonedDateTime() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("Europe/Paris"));
//         LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
//         // WHEN
//         LocalDateTime result = BigIntegerConversions.toLocalDateTime(zdt, converter);
//         // THEN
//         assertEquals(expected, result, "ZonedDateTime should be converted to its LocalDateTime part, discarding the zone");
//     }

//     @Test
//     void toLocalDateTime_fromOffsetDateTime() {
//         // GIVEN
//         OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.ofHours(2));
//         LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
//         // WHEN
//         LocalDateTime result = BigIntegerConversions.toLocalDateTime(odt, converter);
//         // THEN
//         assertEquals(expected, result, "OffsetDateTime should be converted to the same local date‑time, ignoring the offset");
//     }

//     @Test
//     void toLocalDateTime_fromDate_UtcZone() {
//         // GIVEN – force UTC as the default zone for deterministic behaviour
//         TimeZone original = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//         try {
//             Date date = Date.from(Instant.parse("2023-05-10T15:30:45Z"));
//             LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
//             // WHEN
//             LocalDateTime result = BigIntegerConversions.toLocalDateTime(date, converter);
//             // THEN
//             assertEquals(expected, result, "Date should be interpreted as an instant in UTC and converted correctly");
//         } finally {
//             TimeZone.setDefault(original);
//         }
//     }

//     @Test
//     void toLocalDateTime_fromInstant_UtcZone() {
//         // GIVEN – ensure UTC default zone
//         TimeZone original = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//         try {
//             Instant instant = Instant.parse("2023-05-10T15:30:45Z");
//             LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
//             // WHEN
//             LocalDateTime result = BigIntegerConversions.toLocalDateTime(instant, converter);
//             // THEN
//             assertEquals(expected, result, "Instant should be converted to LocalDateTime using the default UTC zone");
//         } finally {
//             TimeZone.setDefault(original);
//         }
//     }

//     @Test
//     void toLocalDateTime_fromLocalDate() {
//         // GIVEN
//         LocalDate date = LocalDate.of(2023, 5, 10);
//         LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 0, 0);
//         // WHEN
//         LocalDateTime result = BigIntegerConversions.toLocalDateTime(date, converter);
//         // THEN
//         assertEquals(expected, result, "LocalDate should be interpreted as start of day (midnight)");
//     }

//     @Test
//     void toLocalDateTime_fromLocalTime() {
//         // GIVEN
//         LocalTime time = LocalTime.of(15, 30, 45);
//         LocalDateTime expected = LocalDateTime.of(1970, 1, 1, 15, 30, 45);
//         // WHEN
//         LocalDateTime result = BigIntegerConversions.toLocalDateTime(time, converter);
//         // THEN
//         assertEquals(expected, result, "LocalTime should be combined with the epoch date (1970‑01‑01)");
//     }

//     @Test
//     void toLocalDateTime_fromCalendar_NonUtcZone() {
//         // GIVEN – Calendar in America/New_York (UTC‑4 at the given date)
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         cal.set(2023, Calendar.MAY, 10, 15, 30, 45);
//         cal.set(Calendar.MILLISECOND, 0);
//         // Force UTC as the default zone for the conversion result
//         TimeZone original = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//         try {
//             LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 19, 30, 45);
//             // WHEN
//             LocalDateTime result = BigIntegerConversions.toLocalDateTime(cal, converter);
//             // THEN
//             assertEquals(expected, result, "Calendar with America/New_York zone should be converted to the equivalent UTC LocalDateTime");
//         } finally {
//             TimeZone.setDefault(original);
//         }
//     }

//     @Test
//     void toLocalDateTime_fromSqlDate_UtcZone() {
//         // GIVEN – force UTC default zone
//         TimeZone original = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//         try {
//             java.sql.Date sqlDate = java.sql.Date.valueOf("2023-05-10");
//             LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 0, 0);
//             // WHEN
//             LocalDateTime result = BigIntegerConversions.toLocalDateTime(sqlDate, converter);
//             // THEN
//             assertEquals(expected, result, "java.sql.Date should be interpreted as midnight UTC of that date");
//         } finally {
//             TimeZone.setDefault(original);
//         }
//     }

//     @Test
//     void toLocalDateTime_fromOffsetTime() {
//         // GIVEN
//         OffsetTime ot = OffsetTime.of(15, 30, 45, 0, ZoneOffset.ofHours(2));
//         // Offset is removed, resulting in 13:30:45 UTC on the epoch date
//         LocalDateTime expected = LocalDateTime.of(1970, 1, 1, 13, 30, 45);
//         // WHEN
//         LocalDateTime result = BigIntegerConversions.toLocalDateTime(ot, converter);
//         // THEN
//         assertEquals(expected, result, "OffsetTime should be interpreted on the epoch date with offset removed");
//     }

//     @Test
//     void toLocalDateTime_nullSource_throwsNPE() {
//         // GIVEN
//         Object source = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toLocalDateTime(source, converter), "Passing a null source should result in NullPointerException");
//     }

//     @Test
//     void toLocalDateTime_nullConverter_throwsNPE() {
//         // GIVEN
//         LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
//         Converter nullConverter = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toLocalDateTime(ldt, nullConverter), "Passing a null Converter should result in NullPointerException");
//     }

//     @ParameterizedTest(name = "{index} => source={0}")
//     @MethodSource("unsupportedSources")
//     void toLocalDateTime_unsupportedSource_throwsIAE(Object source) {
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalDateTime(source, converter), "Unsupported source type should trigger IllegalArgumentException");
//     }
}