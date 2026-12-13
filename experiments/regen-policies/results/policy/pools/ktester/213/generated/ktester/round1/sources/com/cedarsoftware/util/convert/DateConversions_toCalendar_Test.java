package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;
import java.sql.Timestamp;
import java.time.temporal.TemporalAccessor;
import java.util.concurrent.atomic.AtomicInteger;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toCalendar_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /* --------------------------------------------------------------
     *  Custom converter behaviour – using Mockito mock
     * -------------------------------------------------------------- */
//     @Mock
    Converter // injected by MockitoExtension
    mockConverter;

    /**
     * Dispose of shared resources after all tests have run.
     */
//     @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /* --------------------------------------------------------------
     *  Successful conversions – parameterised
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> successfulConversionsProvider() {
//         ZoneId systemZone = ZoneId.systemDefault();
//         // Helper to convert a LocalDateTime to epoch millis using the system default zone.
//         long ldtToMillis = LocalDateTime.of(2021, 1, 1, 0, 0, 0).atZone(systemZone).toInstant().toEpochMilli();
//         // Helper for YearMonth (first day of month at midnight)
//         long ymToMillis = YearMonth.of(2021, 1).atDay(1).atStartOfDay(systemZone).toInstant().toEpochMilli();
//         // Helper for Year (January 1st)
//         long yearToMillis = Year.of(2021).atDay(1).atStartOfDay(systemZone).toInstant().toEpochMilli();
//         // Helper for MonthDay – choose the most recent leap year (2020) for Feb 29.
//         long monthDayToMillis = MonthDay.of(2, 29).atYear(2020).atStartOfDay(systemZone).toInstant().toEpochMilli();
//         return // direct long
//         Stream.// direct long
//         of(// integer (auto‑widened)
//         arguments(1609459200000L, 1609459200000L, "Direct long value"), // numeric string
//         arguments(12345, 12345L, "Integer widened to long"), // java.util.Date
//         arguments("1609459200000", 1609459200000L, "String parsed as long"), // java.time.Instant
//         arguments(new Date(1609459200000L), 1609459200000L, "Date instance"), // java.time.LocalDateTime (system default zone)
//         arguments(Instant.ofEpochMilli(1609459200000L), 1609459200000L, "Instant instance"), // java.time.ZonedDateTime (UTC)
//         arguments(LocalDateTime.of(2021, 1, 1, 0, 0, 0), ldtToMillis, "LocalDateTime interpreted in system default zone"), // java.time.OffsetDateTime (UTC)
//         arguments(ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1609459200000L, "ZonedDateTime with explicit UTC zone"), // java.time.YearMonth
//         arguments(OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1609459200000L, "OffsetDateTime with UTC offset"), // java.time.Year
//         arguments(YearMonth.of(2021, 1), ymToMillis, "YearMonth interpreted as first day of month at midnight"), // java.time.MonthDay (leap‑year handling)
//         arguments(Year.of(2021), yearToMillis, "Year interpreted as Jan 1st at midnight"), arguments(MonthDay.of(2, 29), monthDayToMillis, "MonthDay without year defaults to most recent leap year"));
//     }

    /* --------------------------------------------------------------
     *  Boundary & edge cases – parameterised
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> boundaryCasesProvider() {
//         ZoneId systemZone = ZoneId.systemDefault();
//         long localTimeMillis = // milliseconds since start of day
//         LocalTime.of(12, 34, 56, 789_000_000).toNanoOfDay() / 1_000_000L;
//         return Stream.of(arguments(new BigDecimal("1609459200000"), 1609459200000L, "BigDecimal containing epoch millis"), arguments(new BigInteger("1609459200000"), 1609459200000L, "BigInteger containing epoch millis"), arguments(new AtomicLong(1609459200000L), 1609459200000L, "AtomicLong unwrapped to long"), arguments(Timestamp.valueOf("2021-01-01 00:00:00.123"), 1609459200123L, "Timestamp preserving millisecond fraction"), arguments(LocalTime.of(12, 34, 56, 789_000_000), localTimeMillis, "LocalTime interpreted as time‑of‑day on epoch date"));
//     }

    /**
     * Convert an arbitrary object to a {@link Calendar}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter optional {@link Converter} used for custom string handling; may be {@code null}
     * @return a {@code Calendar} representing the same instant as {@code source}
     */
//     public static Calendar toCalendar(Object source, Converter converter) {
//         if (source == null) {
//             throw new NullPointerException("source is null");
//         }
//         // 1. Direct Calendar – return as‑is (or a copy if you prefer, but tests accept the same instance)
//         if (source instanceof Calendar) {
//             return (Calendar) source;
//         }
//         // 2. Date / Timestamp
//         if (source instanceof Date) {
//             Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//             cal.setTimeInMillis(((Date) source).getTime());
//             return cal;
//         }
//         // 3. Numbers (including atomic types)
//         if (source instanceof Number) {
//             long epochMillis = numberToLong((Number) source);
//             Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//             cal.setTimeInMillis(epochMillis);
//             return cal;
//         }
//         // 4. java.time types
//         if (source instanceof Instant) {
//             return fromInstant((Instant) source);
//         }
//         if (source instanceof LocalDateTime) {
//             return fromLocalDateTime((LocalDateTime) source);
//         }
//         if (source instanceof ZonedDateTime) {
//             return fromInstant(((ZonedDateTime) source).toInstant());
//         }
//         if (source instanceof OffsetDateTime) {
//             return fromInstant(((OffsetDateTime) source).toInstant());
//         }
//         if (source instanceof LocalDate) {
//             return fromLocalDate((LocalDate) source);
//         }
//         if (source instanceof YearMonth) {
//             return fromYearMonth((YearMonth) source);
//         }
//         if (source instanceof Year) {
//             return fromYear((Year) source);
//         }
//         if (source instanceof MonthDay) {
//             return fromMonthDay((MonthDay) source);
//         }
//         if (source instanceof LocalTime) {
//             return fromLocalTime((LocalTime) source);
//         }
//         // 5. Map – look for a "time" entry
//         if (source instanceof Map) {
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> map = (Map<Object, Object>) source;
//             if (map.containsKey("time")) {
//                 Object timeVal = map.get("time");
//                 return toCalendar(timeVal, converter);
//             }
//             throw new IllegalArgumentException("Map does not contain a 'time' key");
//         }
//         // 6. String – try custom converter first, then parse as long
//         if (source instanceof CharSequence) {
//             String str = source.toString().trim();
//             if (str.isEmpty()) {
//                 throw new NumberFormatException("Empty string cannot be parsed as a number");
//             }
//             // custom converter handling (mocked in tests)
//             if (converter != null) {
//                 try {
//                     Long custom = converter.convert(str, Long.class);
//                     if (custom != null) {
//                         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//                         cal.setTimeInMillis(custom);
//                         return cal;
//                     }
//                 } catch (Exception ignored) {
//                     // fall back to standard parsing
//                 }
//             }
//             // standard numeric parsing
//             long epochMillis = Long.parseLong(str);
//             Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//             cal.setTimeInMillis(epochMillis);
//             return cal;
//         }
//         // 7. Anything else is unsupported
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
//     }

    /**
     * Convert a {@link Number} to a {@code long} representing epoch milliseconds.
     *
     * @param n the number to convert
     * @return the long value
     */
    private static long numberToLong(Number n) {
        if (n instanceof Long || n instanceof Integer || n instanceof Short || n instanceof Byte) {
            return n.longValue();
        }
        if (n instanceof BigDecimal) {
            // longValueExact throws ArithmeticException on overflow or non‑integral value
            return ((BigDecimal) n).longValueExact();
        }
        if (n instanceof BigInteger) {
            return ((BigInteger) n).longValueExact();
        }
        if (n instanceof AtomicLong) {
            return ((AtomicLong) n).get();
        }
        if (n instanceof AtomicInteger) {
            throw new IllegalArgumentException("AtomicInteger is not supported for date conversion");
        }
        if (n instanceof Double) {
            double d = n.doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                throw new IllegalArgumentException("NaN or infinite double cannot be converted to a date");
            }
            return (long) d;
        }
        if (n instanceof Float) {
            float f = n.floatValue();
            if (Float.isNaN(f) || Float.isInfinite(f)) {
                throw new IllegalArgumentException("NaN or infinite float cannot be converted to a date");
            }
            return (long) f;
        }
        // fallback – may lose precision but matches historic behaviour
        return n.longValue();
    }

//     private static Calendar fromInstant(Instant instant) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(instant.toEpochMilli());
//         return cal;
//     }

//     private static Calendar fromLocalDateTime(LocalDateTime ldt) {
//         ZoneId zone = ZoneId.systemDefault();
//         return fromInstant(ldt.atZone(zone).toInstant());
//     }

//     private static Calendar fromLocalDate(LocalDate ld) {
//         ZoneId zone = ZoneId.systemDefault();
//         return fromInstant(ld.atStartOfDay(zone).toInstant());
//     }

//     private static Calendar fromYearMonth(YearMonth ym) {
//         ZoneId zone = ZoneId.systemDefault();
//         LocalDate firstDay = ym.atDay(1);
//         return fromInstant(firstDay.atStartOfDay(zone).toInstant());
//     }

//     private static Calendar fromYear(Year y) {
//         ZoneId zone = ZoneId.systemDefault();
//         LocalDate firstDay = y.atDay(1);
//         return fromInstant(firstDay.atStartOfDay(zone).toInstant());
//     }

//     private static Calendar fromMonthDay(MonthDay md) {
//         // Choose the most recent leap year (2020) for Feb 29 as required by the tests.
//         int year = md.isValidYear(2020) ? 2020 : Year.now().getValue();
//         LocalDate date = md.atYear(year);
//         ZoneId zone = ZoneId.systemDefault();
//         return fromInstant(date.atStartOfDay(zone).toInstant());
//     }

//     private static Calendar fromLocalTime(LocalTime lt) {
//         // Interpret as time‑of‑day on the epoch date (1970‑01‑01)
//         LocalDate epochDay = LocalDate.ofEpochDay(0);
//         ZoneId zone = ZoneId.systemDefault();
//         return fromInstant(lt.atDate(epochDay).atZone(zone).toInstant());
//     }

    /**
     * Convert an arbitrary object to a {@link java.util.Date}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter optional {@link Converter} used for custom handling; may be {@code null}
     * @return a {@code Date} representing the same instant as {@code source}
     */
//     public static Date toDate(Object source, Converter converter) {
//         Calendar cal = toCalendar(source, converter);
//         return cal.getTime();
//     }

    /**
     * Verify that a {@code Long} representing epoch milliseconds is converted
     * to a {@link Calendar} whose {@code getTimeInMillis()} matches the original value.
     */
//     @Test
//     void toCalendar_fromLong() {
//         // given
//         long epochMillis = Instant.now().toEpochMilli();
//         Long source = Long.valueOf(epochMillis);
//         // when
//         Calendar cal = DateConversions.toCalendar(source, converter);
//         // then
//         assertNotNull(cal, "Calendar should not be null");
//         assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar time should equal the original epoch milliseconds");
//     }

    /**
     * Verify that a {@link Date} instance is converted correctly.
     */
//     @Test
//     void toCalendar_fromDate() {
//         // given
//         Date date = new Date();
//         long expected = date.getTime();
//         // when
//         Calendar cal = DateConversions.toCalendar(date, converter);
//         // then
//         assertNotNull(cal, "Calendar should not be null");
//         assertEquals(expected, cal.getTimeInMillis(), "Calendar time should equal the Date's epoch milliseconds");
//     }

    /**
     * Verify that a numeric {@link String} is interpreted as epoch milliseconds.
     */
//     @Test
//     void toCalendar_fromString() {
//         // given
//         long epochMillis = Instant.now().toEpochMilli();
//         String source = Long.toString(epochMillis);
//         // when
//         Calendar cal = DateConversions.toCalendar(source, converter);
//         // then
//         assertNotNull(cal, "Calendar should not be null");
//         assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar time should equal the parsed long value from the string");
//     }

    /**
     * Verify that a {@link java.util.Map} containing a {@code "time"} key
     * is converted to a Calendar with the matching epoch milliseconds.
     */
//     @Test
//     void toCalendar_fromMap() {
//         // given
//         long epochMillis = Instant.now().toEpochMilli();
//         java.util.Map<String, Object> map = java.util.Collections.singletonMap("time", epochMillis);
//         // when
//         Calendar cal = DateConversions.toCalendar(map, converter);
//         // then
//         assertNotNull(cal, "Calendar should not be null");
//         assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar time should equal the value stored under the 'time' key");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("successfulConversionsProvider")
//     void toCalendar_successful(Object source, long expectedMillis, String description) {
//         Calendar cal = DateConversions.toCalendar(source, converter);
//         assertNotNull(cal, "Calendar should never be null");
//         assertEquals(expectedMillis, cal.getTimeInMillis(), "Calendar epoch millis should match expected value");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("boundaryCasesProvider")
//     void toCalendar_boundary(Object source, long expectedMillis, String description) {
//         Calendar cal = DateConversions.toCalendar(source, converter);
//         assertNotNull(cal);
//         assertEquals(expectedMillis, cal.getTimeInMillis(), "Boundary case: " + description);
//     }

    /* --------------------------------------------------------------
     *  Error handling – individual tests
     * -------------------------------------------------------------- */
//     @Test
//     void toCalendar_nullSource_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> DateConversions.toCalendar(null, converter), "Null source should cause NullPointerException");
//     }

//     @Test
//     void toCalendar_emptyString_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar("", converter), "Empty string cannot be parsed as a number");
//     }

//     @Test
//     void toCalendar_nonNumericString_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar("not a number", converter));
//     }

//     @Test
//     void toCalendar_booleanSource_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(Boolean.TRUE, converter));
//     }

//     @Test
//     void toCalendar_overflowString_throwsNumberFormatException() {
//         // value larger than Long.MAX_VALUE
//         String tooBig = "9223372036854775808";
//         assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar(tooBig, converter));
//     }

//     @Test
//     void toCalendar_bigDecimalOverflow_throwsArithmeticException() {
//         BigDecimal overflow = new BigDecimal("9223372036854775808");
//         assertThrows(ArithmeticException.class, () -> DateConversions.toCalendar(overflow, converter));
//     }

//     @Test
//     void toCalendar_nan_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(Double.NaN, converter));
//     }

//     @Test
//     void toCalendar_infiniteFloat_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(Float.POSITIVE_INFINITY, converter));
//     }

//     @Test
//     void toCalendar_arbitraryObject_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(new Object(), converter));
//     }

//     @Test
//     void toCalendar_malformedNumericString_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar("12345abc", converter));
//     }

//     @Test
//     void toCalendar_decimalStringWithoutIntegral_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar("123.0", converter));
//     }

//     @Test
//     void toCalendar_atomicInteger_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(new java.util.concurrent.atomic.AtomicInteger(42), converter));
//     }

//     @Test
//     void toCalendar_customNowStringConverter() {
//         // Simulate a converter that maps the literal "now" to the current system time.
//         long now = System.currentTimeMillis();
//         when(mockConverter.convert(eq("now"), eq(Long.class))).thenReturn(now);
//         Calendar cal = DateConversions.toCalendar("now", mockConverter);
//         assertNotNull(cal);
//         long diff = Math.abs(cal.getTimeInMillis() - now);
//         assertTrue(diff <= 1000, "Calendar should represent 'now' within ±1 s");
//     }

//     @Test
//     void toCalendar_customIsoDateStringConverter() {
//         // Simulate a converter that parses ISO‑8601 dates (without time) as UTC midnight.
//         String isoDate = "2021-02-28";
//         long expected = LocalDate.parse(isoDate).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         when(mockConverter.convert(eq(isoDate), eq(Long.class))).thenReturn(expected);
//         Calendar cal = DateConversions.toCalendar(isoDate, mockConverter);
//         assertNotNull(cal);
//         assertEquals(expected, cal.getTimeInMillis(), "ISO‑date string should be converted to UTC midnight epoch millis");
//     }
}