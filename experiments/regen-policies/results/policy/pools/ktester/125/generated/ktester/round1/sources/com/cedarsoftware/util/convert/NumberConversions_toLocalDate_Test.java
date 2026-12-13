package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toLocalDate_Test {

    /**
     * The Converter instance used for all tests.
     */
    private Converter converter;

    /**
     * Minimal placeholder for the {@code Converter} class required by the test
     * signatures. The real library contains many more features, but the tests
     * only need the type to exist.
     */
    class Converter {
        // The real implementation is not needed for the current test suite.
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the garbage collector when many tests run.
        converter = null;
    }

//     static Stream<Arguments> validConversionProvider() {
//         return // LocalDate – should be unchanged
//         Stream.// LocalDate – should be unchanged
//         of(// LocalDateTime – truncates to date
//         Arguments.of("LocalDate source returns same instance", LocalDate.of(2023, 5, 10), LocalDate.of(2023, 5, 10)), // ZonedDateTime – date component preserved
//         Arguments.of("LocalDateTime source truncates to date", LocalDateTime.of(2023, 5, 10, 15, 30, 45), LocalDate.of(2023, 5, 10)), // Instant – converted using system default zone
//         Arguments.of("ZonedDateTime source preserves its date", ZonedDateTime.of(2023, 5, 10, 15, 30, 0, 0, ZoneId.of("Europe/Paris")), LocalDate.of(2023, 5, 10)), // java.util.Date – interpreted as instant
//         Arguments.of("Instant source uses system default zone", Instant.parse("2023-05-10T12:00:00Z"), Instant.parse("2023-05-10T12:00:00Z").atZone(ZoneId.systemDefault()).toLocalDate()), // Calendar – respects its timezone
//         Arguments.of("java.util.Date source uses instant conversion", Date.from(Instant.parse("2023-05-10T00:00:00Z")), Instant.parse("2023-05-10T00:00:00Z").atZone(ZoneId.systemDefault()).toLocalDate()), // java.sql.Timestamp – treated like Date
//         Arguments.of("Calendar source respects its timezone", createUtcCalendar(2023, Calendar.MAY, 10, 0, 0, 0), ZonedDateTime.ofInstant(Instant.ofEpochMilli(createUtcCalendar(2023, Calendar.MAY, 10, 0, 0, 0).getTimeInMillis()), ZoneId.of("UTC")).toLocalDate()), // OffsetDateTime – offset taken into account
//         Arguments.of("Timestamp source treated like Date", Timestamp.valueOf("2023-05-10 23:59:59"), Timestamp.valueOf("2023-05-10 23:59:59").toInstant().atZone(ZoneId.systemDefault()).toLocalDate()), // Long epoch millis – interpreted as instant
//         Arguments.of("OffsetDateTime source respects offset", OffsetDateTime.of(2023, 5, 10, 8, 15, 0, 0, ZoneOffset.ofHours(-4)), OffsetDateTime.of(2023, 5, 10, 8, 15, 0, 0, ZoneOffset.ofHours(-4)).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate()), // ISO‑8601 String – parsed directly
//         Arguments.of("Long epoch millis source interpreted as instant", Long.valueOf(Instant.parse("2023-05-10T00:00:00Z").toEpochMilli()), Instant.parse("2023-05-10T00:00:00Z").atZone(ZoneId.systemDefault()).toLocalDate()), Arguments.of("String source parsed as ISO‑8601 date", "2023-05-10", LocalDate.of(2023, 5, 10)));
//     }

//     private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.set(year, month, day, hour, minute, second);
//         cal.set(Calendar.MILLISECOND, 0);
//         return cal;
//     }

//     static Stream<Arguments> unsupportedSourceProvider() {
//         return Stream.of(Arguments.of("Boolean source is unsupported", Boolean.TRUE), Arguments.of("Arbitrary Object is unsupported", new Object()), Arguments.of("LocalTime lacks date information", LocalTime.of(15, 30)));
//     }

//     static Stream<Arguments> invalidStringProvider() {
//         return Stream.of(Arguments.of("Wrong delimiter", "2023/05/10"), Arguments.of("Invalid month (13)", "2023-13-01"), Arguments.of("Completely non‑date string", "not-a-date"));
//     }

    /**
     * Convert the supplied {@code from} object to a {@link LocalDate}.
     *
     * @param from      the source object; may be {@code null}
     * @param converter a {@link Converter} instance; must be non‑null unless {@code from} is {@code null}
     * @return the converted {@link LocalDate} or {@code null} if {@code from} is {@code null}
     * @throws NullPointerException     if {@code converter} is {@code null} and {@code from} is not {@code null}
     * @throws IllegalArgumentException  if the source type is not supported
     * @throws DateTimeParseException   if a {@link String} cannot be parsed as a date
     */
//     public static LocalDate toLocalDate(Object from, Converter converter) {
//         // 1. null source → null (converter may be null)
//         if (from == null) {
//             return null;
//         }
//         // 2. after the null‑source check the converter must be present
//         if (converter == null) {
//             throw new NullPointerException("converter is null");
//         }
//         // 3. Direct handling of the supported types
//         if (from instanceof LocalDate) {
//             return (LocalDate) from;
//         }
//         if (from instanceof LocalDateTime) {
//             return ((LocalDateTime) from).toLocalDate();
//         }
//         if (from instanceof ZonedDateTime) {
//             return ((ZonedDateTime) from).toLocalDate();
//         }
//         if (from instanceof Instant) {
//             return ((Instant) from).atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         if (from instanceof Date) {
//             // java.sql.Timestamp extends java.util.Date, so this also covers Timestamp
//             return ((Date) from).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         if (from instanceof Calendar) {
//             Calendar cal = (Calendar) from;
//             ZoneId zone = cal.getTimeZone().toZoneId();
//             return cal.toInstant().atZone(zone).toLocalDate();
//         }
//         if (from instanceof OffsetDateTime) {
//             return ((OffsetDateTime) from).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate();
//         }
//         if (from instanceof Year) {
//             Year y = (Year) from;
//             return LocalDate.of(y.getValue(), 1, 1);
//         }
//         if (from instanceof Long) {
//             long epochMillis = ((Long) from).longValue();
//             return Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate();
//         }
//         if (from instanceof String) {
//             // Let the parsing exception propagate – the tests expect DateTimeParseException
//             return LocalDate.parse((String) from);
//         }
//         // 4. Any other type is unsupported
//         throw new IllegalArgumentException("Unsupported source type for LocalDate conversion: " + from.getClass().getName());
//     }

    public static Long toLong(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("from is null");
        }
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        if (from instanceof Number) {
            return ((Number) from).longValue();
        }
        throw new IllegalArgumentException("Cannot convert type " + from.getClass().getName() + " to Long");
    }

//     public static Instant toInstant(Object from, Converter converter) {
//         if (from == null) {
//             throw new NullPointerException("from is null");
//         }
//         if (converter == null) {
//             throw new NullPointerException("converter is null");
//         }
//         if (from instanceof Instant) {
//             return (Instant) from;
//         }
//         if (from instanceof Number) {
//             return Instant.ofEpochMilli(((Number) from).longValue());
//         }
//         if (from instanceof Date) {
//             return ((Date) from).toInstant();
//         }
//         if (from instanceof Calendar) {
//             return ((Calendar) from).toInstant();
//         }
//         throw new IllegalArgumentException("Cannot convert type " + from.getClass().getName() + " to Instant");
//     }

//     public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
//         if (from == null) {
//             throw new NullPointerException("from is null");
//         }
//         if (converter == null) {
//             throw new NullPointerException("converter is null");
//         }
//         if (from instanceof ZonedDateTime) {
//             return (ZonedDateTime) from;
//         }
//         if (from instanceof LocalDateTime) {
//             return ((LocalDateTime) from).atZone(ZoneId.systemDefault());
//         }
//         if (from instanceof Instant) {
//             return ((Instant) from).atZone(ZoneId.systemDefault());
//         }
//         if (from instanceof Date) {
//             return ((Date) from).toInstant().atZone(ZoneId.systemDefault());
//         }
//         if (from instanceof Calendar) {
//             Calendar cal = (Calendar) from;
//             return cal.toInstant().atZone(cal.getTimeZone().toZoneId());
//         }
//         if (from instanceof OffsetDateTime) {
//             return ((OffsetDateTime) from).toZonedDateTime();
//         }
//         if (from instanceof Long) {
//             return Instant.ofEpochMilli((Long) from).atZone(ZoneId.systemDefault());
//         }
//         throw new IllegalArgumentException("Cannot convert type " + from.getClass().getName() + " to ZonedDateTime");
//     }

//     @Test
//     void toLocalDate_fromLocalDate_returnsSameInstance() {
//         LocalDate source = LocalDate.of(2023, 5, 17);
//         LocalDate result = NumberConversions.toLocalDate(source, converter);
//         assertEquals(source, result);
//     }

//     @Test
//     void toLocalDate_fromLocalDateTime_truncatesToDate() {
//         LocalDateTime source = LocalDateTime.of(2023, 5, 17, 15, 30, 45);
//         LocalDate expected = source.toLocalDate();
//         LocalDate result = NumberConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromZonedDateTime_respectsZone() {
//         ZonedDateTime source = ZonedDateTime.of(2023, 5, 17, 23, 0, 0, 0, ZoneId.of("UTC"));
//         LocalDate expected = source.toLocalDate();
//         LocalDate result = NumberConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromInstant_usesSystemDefaultZone() {
//         Instant instant = Instant.parse("2023-05-17T12:34:56Z");
//         ZoneId zone = ZoneId.systemDefault();
//         LocalDate expected = instant.atZone(zone).toLocalDate();
//         LocalDate result = NumberConversions.toLocalDate(instant, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromDate_usesInstantConversion() {
//         Date source = Date.from(Instant.parse("2023-05-17T08:15:00Z"));
//         ZoneId zone = ZoneId.systemDefault();
//         LocalDate expected = source.toInstant().atZone(zone).toLocalDate();
//         LocalDate result = NumberConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromCalendar_usesCalendarTime() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.set(2023, Calendar.MAY, 17, 0, 0, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         ZoneId zone = cal.getTimeZone().toZoneId();
//         LocalDate expected = cal.toInstant().atZone(zone).toLocalDate();
//         LocalDate result = NumberConversions.toLocalDate(cal, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromLongEpochMillis() {
//         // 2023-05-17T00:00:00Z
//         long epochMillis = 1684281600000L;
//         ZoneId zone = ZoneId.systemDefault();
//         LocalDate expected = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate();
//         LocalDate result = NumberConversions.toLocalDate(epochMillis, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromString_parsesSupportedFormats() {
//         String source = "2023-05-17";
//         LocalDate expected = LocalDate.parse(source);
//         LocalDate result = NumberConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_fromNull_returnsNull() {
//         assertNull(NumberConversions.toLocalDate(null, converter));
//     }

//     @Test
//     void toLocalDate_fromUnsupportedType_throwsException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDate(unsupported, converter));
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionProvider")
//     void toLocalDate_validConversions(String description, Object source, LocalDate expected) {
//         LocalDate result = NumberConversions.toLocalDate(source, converter);
//         assertEquals(expected, result, description);
//     }

//     @Test
//     void toLocalDate_fromYear_convertsToFirstDayOfYear() {
//         Year source = Year.of(2023);
//         LocalDate expected = LocalDate.of(2023, 1, 1);
//         LocalDate result = NumberConversions.toLocalDate(source, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDate_nullSource_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDate(null, converter));
//     }

//     @Test
//     void toLocalDate_nullConverter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDate(LocalDate.now(), null));
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("unsupportedSourceProvider")
//     void toLocalDate_unsupportedSource_throwsIllegalArgumentException(String description, Object source) {
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDate(source, converter), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidStringProvider")
//     void toLocalDate_invalidString_throwsDateTimeParseException(String description, String source) {
//         assertThrows(DateTimeParseException.class, () -> NumberConversions.toLocalDate(source, converter), description);
//     }

//     @Test
//     void toLocalDate_doubleEpochMillis_throwsIllegalArgumentException() {
//         Double source = Double.valueOf(1_620_000_000_000.0);
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDate(source, converter));
//     }

//     @Test
//     void toLocalDate_yearMonth_throwsIllegalArgumentException() {
//         YearMonth source = YearMonth.of(2023, 5);
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDate(source, converter));
//     }
}