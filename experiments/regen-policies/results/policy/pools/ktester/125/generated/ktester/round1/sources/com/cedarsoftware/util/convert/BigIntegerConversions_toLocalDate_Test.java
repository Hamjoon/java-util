package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.*;

class BigIntegerConversions_toLocalDate_Test {

    private static Converter converter;

//     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

//     static Stream<Arguments> provideLocalDate() {
//         return Stream.of(Arguments.of(LocalDate.of(2023, 3, 15), LocalDate.of(2023, 3, 15)));
//     }

//     static Stream<Arguments> provideSqlDate() {
//         // java.sql.Date is used explicitly to avoid the java.util.Date import conflict.
//         return Stream.of(Arguments.of(java.sql.Date.valueOf("2023-03-15"), LocalDate.of(2023, 3, 15)));
//     }

//     static Stream<Arguments> provideUtilDateUtc() {
//         Instant instant = Instant.parse("2023-03-15T10:30:00Z");
//         // java.util.Date
//         Date date = Date.from(instant);
//         LocalDate expected = instant.atZone(ZoneId.systemDefault()).toLocalDate();
//         return Stream.of(Arguments.of(date, expected));
//     }

//     static Stream<Arguments> provideLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 23, 0);
//         return Stream.of(Arguments.of(ldt, ldt.toLocalDate()));
//     }

//     static Stream<Arguments> provideZonedDateTimeCrossMidnight() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 15, 23, 30, 0, 0, ZoneId.of("America/New_York"));
//         // New York is UTC‑5 (or UTC‑4 in DST). At 23:30 on 15 Mar it is already 03:30 UTC on 16 Mar.
//         LocalDate expected = LocalDate.of(2023, 3, 16);
//         return Stream.of(Arguments.of(zdt, expected));
//     }

//     static Stream<Arguments> provideOffsetDateTimeCrossYear() {
//         OffsetDateTime odt = OffsetDateTime.of(2023, 12, 31, 22, 0, 0, 0, ZoneOffset.ofHours(-2));
//         // -02:00 pushes the instant to 2024‑01‑01T00:00Z
//         LocalDate expected = LocalDate.of(2024, 1, 1);
//         return Stream.of(Arguments.of(odt, expected));
//     }

//     static Stream<Arguments> provideInstantEpochZero() {
//         Instant instant = Instant.ofEpochSecond(0);
//         LocalDate expected = instant.atZone(ZoneId.systemDefault()).toLocalDate();
//         return Stream.of(Arguments.of(instant, expected));
//     }

//     static Stream<Arguments> provideCalendar() {
//         Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
//         calendar.set(2023, Calendar.FEBRUARY, 28, 23, 59, 59);
//         calendar.set(Calendar.MILLISECOND, 0);
//         LocalDate expected = LocalDate.of(2023, 2, 28);
//         return Stream.of(Arguments.of(calendar, expected));
//     }

//     static Stream<Arguments> provideLongLeapDay() {
//         long epochMilli = LocalDate.of(2024, 2, 29).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         LocalDate expected = LocalDate.of(2024, 2, 29);
//         return Stream.of(Arguments.of(epochMilli, expected));
//     }

//     static Stream<Arguments> provideIsoString() {
//         String iso = "2025-07-04";
//         return Stream.of(Arguments.of(iso, LocalDate.of(2025, 7, 4)));
//     }

    /**
     * Convert the supplied {@code source} object to a {@link LocalDate}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance (currently unused)
     * @return the corresponding {@code LocalDate}, or {@code null} if {@code source} is {@code null}
     * @throws DateTimeParseException if a {@code String} cannot be parsed as an ISO‑8601 date
     * @throws DateTimeException      if a numeric epoch value is out of the valid range
     * @throws IllegalArgumentException for unsupported source types
     */
//     public static LocalDate toLocalDate(Object source, Converter converter) {
//         if (source == null) {
//             return null;
//         }
//         // Direct temporal types
//         if (source instanceof LocalDate ld)
//             return ld;
//         if (source instanceof LocalDateTime ldt)
//             return ldt.toLocalDate();
//         if (source instanceof ZonedDateTime zdt)
//             return zdt.toLocalDate();
//         if (source instanceof OffsetDateTime odt)
//             return odt.toLocalDate();
//         if (source instanceof java.sql.Date sqlDate)
//             return sqlDate.toLocalDate();
//         // java.util.Date (including java.sql.Date)
//         if (source instanceof Date date) {
//             Instant instant = date.toInstant();
//             return instant.atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // Calendar
//         if (source instanceof Calendar cal) {
//             Instant instant = cal.toInstant();
//             return instant.atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // Instant
//         if (source instanceof Instant instant) {
//             return instant.atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // Numeric epoch‑millis
//         if (source instanceof Long l) {
//             // Instant.ofEpochMilli throws DateTimeException for out‑of‑range values
//             Instant instant = Instant.ofEpochMilli(l);
//             return instant.atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         if (source instanceof BigInteger bi) {
//             try {
//                 // throws ArithmeticException if overflow
//                 long epochMilli = bi.longValueExact();
//                 Instant instant = Instant.ofEpochMilli(epochMilli);
//                 return instant.atZone(ZoneId.systemDefault()).toLocalDate();
//             } catch (ArithmeticException e) {
//                 throw new DateTimeException("BigInteger value out of range for epoch milliseconds", e);
//             }
//         }
//         // ISO‑8601 date string
//         if (source instanceof String s) {
//             // LocalDate.parse throws DateTimeParseException for malformed or invalid dates
//             return LocalDate.parse(s);
//         }
//         // Anything else is unsupported
//         throw new IllegalArgumentException("Unsupported source type for LocalDate conversion: " + source.getClass());
//     }

    /**
     * Convert the supplied {@code source} object to an {@link Instant}.
     * This method is retained for backward compatibility; it now supports the same
     * range of source types as {@link #toLocalDate(Object, Converter)}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance (currently unused)
     * @return the corresponding {@code Instant}, or {@code null} if {@code source} is {@code null}
     * @throws DateTimeParseException if a {@code String} cannot be parsed as an ISO‑8601 instant
     * @throws DateTimeException      if a numeric epoch value is out of range
     * @throws IllegalArgumentException for unsupported source types
     */
//     public static Instant toInstant(Object source, Converter converter) {
//         if (source == null) {
//             return null;
//         }
//         if (source instanceof Instant i)
//             return i;
//         if (source instanceof Date d)
//             return d.toInstant();
//         if (source instanceof Calendar c)
//             return c.toInstant();
//         if (source instanceof Long l)
//             return Instant.ofEpochMilli(l);
//         if (source instanceof BigInteger bi) {
//             try {
//                 return Instant.ofEpochMilli(bi.longValueExact());
//             } catch (ArithmeticException e) {
//                 throw new DateTimeException("BigInteger value out of range for epoch milliseconds", e);
//             }
//         }
//         if (source instanceof String s) {
//             // Let Instant.parse propagate DateTimeParseException for invalid strings
//             return Instant.parse(s);
//         }
//         if (source instanceof LocalDate ld)
//             return ld.atStartOfDay(ZoneId.systemDefault()).toInstant();
//         if (source instanceof LocalDateTime ldt)
//             return ldt.atZone(ZoneId.systemDefault()).toInstant();
//         if (source instanceof ZonedDateTime zdt)
//             return zdt.toInstant();
//         if (source instanceof OffsetDateTime odt)
//             return odt.toInstant();
//         if (source instanceof java.sql.Date sqlDate)
//             return sqlDate.toInstant();
//         throw new IllegalArgumentException("Unsupported source type for Instant conversion: " + source.getClass());
//     }

    /**
     * Convert the supplied {@code source} object to a {@link ZonedDateTime}.
     * This method is also retained for compatibility and now handles the same
     * set of source types as the other conversion helpers.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance (currently unused)
     * @return the corresponding {@code ZonedDateTime}, or {@code null} if {@code source} is {@code null}
     * @throws DateTimeParseException if a {@code String} cannot be parsed as an ISO‑8601 date‑time
     * @throws IllegalArgumentException for unsupported source types
     */
//     public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
//         if (source == null) {
//             return null;
//         }
//         if (source instanceof ZonedDateTime zdt)
//             return zdt;
//         if (source instanceof OffsetDateTime odt)
//             return odt.toZonedDateTime();
//         if (source instanceof LocalDateTime ldt)
//             return ldt.atZone(ZoneId.systemDefault());
//         if (source instanceof LocalDate ld)
//             return ld.atStartOfDay(ZoneId.systemDefault());
//         if (source instanceof Instant instant)
//             return instant.atZone(ZoneId.systemDefault());
//         if (source instanceof Date date)
//             return date.toInstant().atZone(ZoneId.systemDefault());
//         if (source instanceof Calendar cal)
//             return cal.toInstant().atZone(ZoneId.systemDefault());
//         if (source instanceof Long l)
//             return Instant.ofEpochMilli(l).atZone(ZoneId.systemDefault());
//         if (source instanceof BigInteger bi) {
//             try {
//                 return Instant.ofEpochMilli(bi.longValueExact()).atZone(ZoneId.systemDefault());
//             } catch (ArithmeticException e) {
//                 throw new DateTimeException("BigInteger value out of range for epoch milliseconds", e);
//             }
//         }
//         if (source instanceof String s) {
//             // Let ZonedDateTime.parse propagate DateTimeParseException for invalid strings
//             return ZonedDateTime.parse(s);
//         }
//         if (source instanceof java.sql.Date sqlDate)
//             return sqlDate.toInstant().atZone(ZoneId.systemDefault());
//         throw new IllegalArgumentException("Unsupported source type for ZonedDateTime conversion: " + source.getClass());
//     }

//     @Test
//     void toLocalDate_givenLocalDate_returnsSameDate() {
//         LocalDate expected = LocalDate.of(2023, Month.MARCH, 15);
//         LocalDate actual = BigIntegerConversions.toLocalDate(expected, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_givenLocalDateTime_returnsDatePart() {
//         LocalDateTime ldt = LocalDateTime.of(2022, Month.DECEMBER, 5, 14, 30, 45);
//         LocalDate expected = ldt.toLocalDate();
//         LocalDate actual = BigIntegerConversions.toLocalDate(ldt, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_givenZonedDateTime_returnsDatePart() {
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 7, 20, 9, 15, 0, 0, ZoneId.of("America/New_York"));
//         LocalDate expected = zdt.toLocalDate();
//         LocalDate actual = BigIntegerConversions.toLocalDate(zdt, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_givenDate_returnsDateInSystemDefaultZone() {
//         // Create a java.util.Date representing 2020‑01‑10 12:34:56 UTC
//         Instant instant = Instant.parse("2020-01-10T12:34:56Z");
//         // java.util.Date
//         Date date = Date.from(instant);
//         LocalDate expected = instant.atZone(ZoneId.systemDefault()).toLocalDate();
//         LocalDate actual = BigIntegerConversions.toLocalDate(date, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_givenStringIsoDate_returnsParsedDate() {
//         String isoDate = "2019-08-23";
//         LocalDate expected = LocalDate.parse(isoDate);
//         LocalDate actual = BigIntegerConversions.toLocalDate(isoDate, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_givenBigIntegerEpochMilli_returnsDate() {
//         // corresponds to 2020‑09‑13T12:26:40Z
//         long epochMilli = 1_600_000_000_000L;
//         BigInteger bigInt = BigInteger.valueOf(epochMilli);
//         Instant instant = Instant.ofEpochMilli(epochMilli);
//         LocalDate expected = instant.atZone(ZoneId.systemDefault()).toLocalDate();
//         LocalDate actual = BigIntegerConversions.toLocalDate(bigInt, converter);
//         assertEquals(expected, actual);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] LocalDate -> {1}")
//     @MethodSource("provideLocalDate")
//     void testToLocalDateFromLocalDate(Object from, LocalDate expected) {
//         LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
//         assertEquals(expected, actual);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] java.sql.Date -> {1}")
//     @MethodSource("provideSqlDate")
//     void testToLocalDateFromSqlDate(Object from, LocalDate expected) {
//         LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
//         assertEquals(expected, actual);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] java.util.Date (UTC) -> {1}")
//     @MethodSource("provideUtilDateUtc")
//     void testToLocalDateFromUtilDateUtc(Object from, LocalDate expected) {
//         LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
//         assertEquals(expected, actual);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] LocalDateTime -> {1}")
//     @MethodSource("provideLocalDateTime")
//     void testToLocalDateFromLocalDateTime(Object from, LocalDate expected) {
//         LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
//         assertEquals(expected, actual);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] ZonedDateTime (cross‑midnight) -> {1}")
//     @MethodSource("provideZonedDateTimeCrossMidnight")
//     void testToLocalDateFromZonedDateTimeCrossMidnight(Object from, LocalDate expected) {
//         LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
//         assertEquals(expected, actual);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] OffsetDateTime (cross‑year) -> {1}")
//     @MethodSource("provideOffsetDateTimeCrossYear")
//     void testToLocalDateFromOffsetDateTimeCrossYear(Object from, LocalDate expected) {
//         LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
//         assertEquals(expected, actual);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] Instant epoch‑zero -> {1}")
//     @MethodSource("provideInstantEpochZero")
//     void testToLocalDateFromInstantEpochZero(Object from, LocalDate expected) {
//         LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
//         assertEquals(expected, actual);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] Calendar (GMT) -> {1}")
//     @MethodSource("provideCalendar")
//     void testToLocalDateFromCalendar(Object from, LocalDate expected) {
//         LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
//         assertEquals(expected, actual);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] Long epoch‑millis (leap day) -> {1}")
//     @MethodSource("provideLongLeapDay")
//     void testToLocalDateFromLongLeapDay(Object from, LocalDate expected) {
//         LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
//         assertEquals(expected, actual);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] ISO‑8601 string -> {1}")
//     @MethodSource("provideIsoString")
//     void testToLocalDateFromIsoString(Object from, LocalDate expected) {
//         LocalDate actual = BigIntegerConversions.toLocalDate(from, converter);
//         assertEquals(expected, actual);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testToLocalDateFromNull() {
//         assertNull(BigIntegerConversions.toLocalDate(null, converter), "Converting a null source should return null");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testToLocalDateFromInvalidIsoString() {
//         String invalid = "2025-02-30";
//         assertThrows(DateTimeParseException.class, () -> BigIntegerConversions.toLocalDate(invalid, converter), "Invalid ISO‑8601 date should raise DateTimeParseException");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testToLocalDateFromMalformedString() {
//         String malformed = "not-a-date";
//         assertThrows(DateTimeParseException.class, () -> BigIntegerConversions.toLocalDate(malformed, converter), "Non‑date string must raise DateTimeParseException");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testToLocalDateFromOutOfRangeLong() {
//         Long outOfRange = Long.MAX_VALUE;
//         assertThrows(DateTimeException.class, () -> BigIntegerConversions.toLocalDate(outOfRange, converter), "Out‑of‑range epoch‑millis should raise DateTimeException");
//     }
}