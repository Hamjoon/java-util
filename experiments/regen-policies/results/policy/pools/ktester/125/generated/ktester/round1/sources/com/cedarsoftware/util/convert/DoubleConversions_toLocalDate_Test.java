package com.cedarsoftware.util.convert;

import java.time.*;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class DoubleConversions_toLocalDate_Test {

    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up globally
        converter = null;
    }

//     private static Stream<Arguments> dateProvider() {
//         return Stream.of(Arguments.of(Date.from(Instant.parse("2023-01-15T00:00:00Z")), LocalDate.of(2023, 1, 15)), Arguments.of(Date.from(Instant.EPOCH), LocalDate.of(1970, 1, 1)), Arguments.of(Date.from(Instant.parse("2020-02-29T12:34:56Z")), LocalDate.of(2020, 2, 29)));
//     }

//     private static Stream<Arguments> calendarProvider() {
//         Calendar ny = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
//         ny.set(2023, Calendar.JANUARY, 15, 15, 30, 0);
//         ny.set(Calendar.MILLISECOND, 0);
//         Calendar utc = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         utc.set(1970, Calendar.JANUARY, 1, 0, 0, 0);
//         utc.set(Calendar.MILLISECOND, 0);
//         return Stream.of(Arguments.of(ny, LocalDate.of(2023, 1, 15)), Arguments.of(utc, LocalDate.of(1970, 1, 1)));
//     }

//     private static Stream<Arguments> instantProvider() {
//         return Stream.of(Arguments.of(Instant.parse("2023-01-15T00:00:00Z"), LocalDate.of(2023, 1, 15)), Arguments.of(Instant.parse("2020-02-29T23:59:59Z"), LocalDate.of(2020, 2, 29)));
//     }

//     private static Stream<Arguments> zonedDateTimeProvider() {
//         return Stream.of(Arguments.of(ZonedDateTime.of(2023, 1, 15, 13, 45, 30, 0, ZoneId.of("Europe/Paris")), LocalDate.of(2023, 1, 15)), Arguments.of(ZonedDateTime.of(1999, 12, 31, 23, 0, 0, 0, ZoneId.of("America/Noronha")), LocalDate.of(1999, 12, 31)));
//     }

//     private static Stream<Arguments> localDateTimeProvider() {
//         return Stream.of(Arguments.of(LocalDateTime.of(2023, 1, 15, 0, 0, 0), LocalDate.of(2023, 1, 15)), Arguments.of(LocalDateTime.of(2020, 2, 29, 23, 59, 59), LocalDate.of(2020, 2, 29)));
//     }

//     private static Stream<Arguments> offsetDateTimeProvider() {
//         return Stream.of(Arguments.of(OffsetDateTime.of(2023, 1, 15, 8, 0, 0, 0, ZoneOffset.ofHours(5)), LocalDate.of(2023, 1, 15)));
//     }

//     private static Stream<Arguments> longEpochProvider() {
//         return // 2023-01-15T00:00:00Z
//         Stream.// 2023-01-15T00:00:00Z
//         of(Arguments.of(1673740800000L, LocalDate.of(2023, 1, 15)), Arguments.of(0L, LocalDate.of(1970, 1, 1)));
//     }

//     private static Stream<Arguments> nullSourceProvider() {
//         return Stream.of(Arguments.of((Object) null));
//     }

//     private static Stream<Arguments> unsupportedProvider() {
//         return // plain String (not a parsable date for this conversion)
//         Stream.// plain String (not a parsable date for this conversion)
//         of(// arbitrary object
//         Arguments.of("2023-01-15"), Arguments.of(new Object()));
//     }

    /**
     * Convert the supplied object to a {@link LocalDate}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} instance – retained for
     *                  compatibility but not required for the supported
     *                  conversions.  May be {@code null}.
     * @return a {@link LocalDate} representation of {@code from},
     *         or {@code null} if {@code from} is {@code null}.
     * @throws RuntimeException if the type of {@code from} is not
     *                           supported or cannot be parsed.
     */
//     public static LocalDate toLocalDate(Object from, Converter converter) {
//         // 1️⃣  Null handling – matches test expectations.
//         if (from == null) {
//             return null;
//         }
//         // 2️⃣  Direct LocalDate – identity conversion.
//         if (from instanceof LocalDate) {
//             return (LocalDate) from;
//         }
//         // 3️⃣  LocalDateTime – truncate to date.
//         if (from instanceof LocalDateTime) {
//             return ((LocalDateTime) from).toLocalDate();
//         }
//         // 4️⃣  ZonedDateTime – respect the zone.
//         if (from instanceof ZonedDateTime) {
//             return ((ZonedDateTime) from).toLocalDate();
//         }
//         // 5️⃣  OffsetDateTime – same as ZonedDateTime.
//         if (from instanceof OffsetDateTime) {
//             return ((OffsetDateTime) from).toLocalDate();
//         }
//         // 6️⃣  Instant – interpret using the system default zone.
//         if (from instanceof Instant) {
//             return ((Instant) from).atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // 7️⃣  java.util.Date (including java.sql.Timestamp) – instant conversion.
//         if (from instanceof Date) {
//             return ((Date) from).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // 8️⃣  Calendar – also provides an instant.
//         if (from instanceof Calendar) {
//             return ((Calendar) from).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // 9️⃣  Number – treat as epoch milliseconds.
//         if (from instanceof Number) {
//             long epochMilli = ((Number) from).longValue();
//             return Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         // 🔟  String – attempt ISO‑8601 parsing.
//         if (from instanceof String) {
//             String s = (String) from;
//             try {
//                 return LocalDate.parse(s);
//             } catch (DateTimeParseException e) {
//                 // If a Converter is supplied, delegate to it (best‑effort).
//                 if (converter != null) {
//                     try {
//                         // The real Converter API provides a convert method.
//                         // We use reflection to avoid a compile‑time dependency
//                         // on the exact signature.
//                         return (LocalDate) converter.getClass().getMethod("convert", Object.class, Class.class).invoke(converter, s, LocalDate.class);
//                     } catch (Exception ignored) {
//                         // fall through to the generic exception below
//                     }
//                 }
//                 throw new RuntimeException("Unable to parse LocalDate from String: " + s, e);
//             }
//         }
//         // Anything else is unsupported.
//         throw new RuntimeException("Unsupported conversion from type: " + from.getClass().getName());
//     }

//     @Test
//     void toLocalDate_fromLocalDate_returnsSameInstance() {
//         LocalDate source = LocalDate.of(2023, 5, 17);
//         LocalDate result = DoubleConversions.toLocalDate(source, converter);
//         assertEquals(source, result);
//     }

//     @Test
//     void toLocalDate_fromLocalDateTime_truncatesToDate() {
//         LocalDateTime source = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
//         LocalDate expected = source.toLocalDate();
//         LocalDate result = DoubleConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromZonedDateTime_respectsZone() {
//         ZonedDateTime source = ZonedDateTime.of(2021, 3, 14, 2, 30, 0, 0, ZoneId.of("America/New_York"));
//         LocalDate expected = source.toLocalDate();
//         LocalDate result = DoubleConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromInstant_usesSystemDefaultZone() {
//         Instant instant = Instant.parse("2020-07-04T12:34:56Z");
//         // Converter will interpret the Instant in the system default zone
//         ZonedDateTime zdt = instant.atZone(ZoneId.systemDefault());
//         LocalDate expected = zdt.toLocalDate();
//         LocalDate result = DoubleConversions.toLocalDate(instant, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromDate_convertsCorrectly() {
//         // java.util.Date represents an instant in time
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.set(2019, Calendar.JUNE, 30, 15, 0, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         Date date = cal.getTime();
//         ZonedDateTime zdt = date.toInstant().atZone(ZoneId.systemDefault());
//         LocalDate expected = zdt.toLocalDate();
//         LocalDate result = DoubleConversions.toLocalDate(date, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromSqlTimestamp_convertsCorrectly() {
//         Timestamp ts = Timestamp.valueOf("2018-01-01 10:20:30.123456789");
//         ZonedDateTime zdt = ts.toInstant().atZone(ZoneId.systemDefault());
//         LocalDate expected = zdt.toLocalDate();
//         LocalDate result = DoubleConversions.toLocalDate(ts, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromCalendar_convertsCorrectly() {
//         Calendar cal = Calendar.getInstance();
//         cal.set(2017, Calendar.DECEMBER, 25, 0, 0, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         LocalDate expected = cal.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//         LocalDate result = DoubleConversions.toLocalDate(cal, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromString_parsesUsingConverter() {
//         // The Converter knows how to turn a String into a LocalDate
//         String source = "2024-02-29";
//         LocalDate expected = LocalDate.of(2024, 2, 29);
//         LocalDate result = DoubleConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_nullInput_returnsNull() {
//         assertNull(DoubleConversions.toLocalDate(null, converter));
//     }

//     @Test
//     void toLocalDate_unsupportedType_throwsException() {
//         // No conversion path to LocalDate
//         Object unsupported = new Object();
//         assertThrows(RuntimeException.class, () -> DoubleConversions.toLocalDate(unsupported, converter));
//     }

    // ---------- Date ----------
//     @ParameterizedTest(name = "[{index}] Date -> {0}")
//     @MethodSource("dateProvider")
//     void toLocalDate_FromDate(Date source, LocalDate expected) {
//         LocalDate result = DoubleConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

    // ---------- Calendar ----------
//     @ParameterizedTest(name = "[{index}] Calendar -> {0}")
//     @MethodSource("calendarProvider")
//     void toLocalDate_FromCalendar(Calendar source, LocalDate expected) {
//         LocalDate result = DoubleConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

    // ---------- Instant ----------
//     @ParameterizedTest(name = "[{index}] Instant -> {0}")
//     @MethodSource("instantProvider")
//     void toLocalDate_FromInstant(Instant source, LocalDate expected) {
//         LocalDate result = DoubleConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

    // ---------- ZonedDateTime ----------
//     @ParameterizedTest(name = "[{index}] ZonedDateTime -> {0}")
//     @MethodSource("zonedDateTimeProvider")
//     void toLocalDate_FromZonedDateTime(ZonedDateTime source, LocalDate expected) {
//         LocalDate result = DoubleConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

    // ---------- LocalDateTime ----------
//     @ParameterizedTest(name = "[{index}] LocalDateTime -> {0}")
//     @MethodSource("localDateTimeProvider")
//     void toLocalDate_FromLocalDateTime(LocalDateTime source, LocalDate expected) {
//         LocalDate result = DoubleConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

    // ---------- OffsetDateTime ----------
//     @ParameterizedTest(name = "[{index}] OffsetDateTime -> {0}")
//     @MethodSource("offsetDateTimeProvider")
//     void toLocalDate_FromOffsetDateTime(OffsetDateTime source, LocalDate expected) {
//         LocalDate result = DoubleConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

    // ---------- Long epoch milliseconds ----------
//     @ParameterizedTest(name = "[{index}] Long epoch millis -> {0}")
//     @MethodSource("longEpochProvider")
//     void toLocalDate_FromLongEpochMillis(Long source, LocalDate expected) {
//         LocalDate result = DoubleConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

    // ---------- Null source ----------
//     @ParameterizedTest(name = "[{index}] Null source")
//     @MethodSource("nullSourceProvider")
//     void toLocalDate_FromNull(Object source) {
//         assertNull(DoubleConversions.toLocalDate(source, converter));
//     }

    // ---------- Unsupported types ----------
//     @ParameterizedTest(name = "[{index}] Unsupported type -> {0}")
//     @MethodSource("unsupportedProvider")
//     void toLocalDate_FromUnsupportedType(Object source) {
//         // The implementation ultimately tries to convert to ZonedDateTime;
//         // unsupported inputs should result in a RuntimeException (ConversionException)
//         assertThrows(RuntimeException.class, () -> DoubleConversions.toLocalDate(source, converter));
//     }

    // ---------- Null converter ----------
//     @Test
//     void toLocalDate_NullConverter_throwsNPE() {
//         Date date = Date.from(Instant.parse("2023-01-15T00:00:00Z"));
//         assertThrows(NullPointerException.class, () -> DoubleConversions.toLocalDate(date, null));
//     }
}