package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toYear_Test {

    private Converter converter;

    /* -------------------------------------------------------------
     *  Group: Integer parsing from string
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> integerParsingProvider() {
//         return Stream.of(Arguments.of("2022", Year.of(2022), "plain 4‑digit year"), Arguments.of("  2022  ", Year.of(2022), "year with surrounding whitespace"));
//     }

    /* -------------------------------------------------------------
     *  Group: Fallback parsing from ISO date string
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> fallbackIsoProvider() {
//         return Stream.of(Arguments.of("2022-03-15T10:15:30Z", Year.of(2022), "ISO‑8601 instant"), Arguments.of("03/15/2022 10:15:30", Year.of(2022), "locale‑specific date‑time"));
//     }

    /* -------------------------------------------------------------
     *  Group: Parsing from java.util.Date
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> dateParsingProvider() {
//         return Stream.of(Arguments.of(Date.from(Instant.parse("2025-01-01T00:00:00Z")), Year.of(2025), "Date representing 2025‑01‑01"), Arguments.of(createUtcCalendar(1999, Calendar.JUNE, 30).getTime(), Year.of(1999), "Calendar‑derived Date for 1999‑06‑30"));
//     }

//     private static Calendar createUtcCalendar(int year, int month, int day) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.clear();
//         cal.set(year, month, day);
//         return cal;
//     }

    /* -------------------------------------------------------------
     *  Group: Null and empty string handling
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> nullAndEmptyProvider() {
//         return Stream.of(Arguments.of(null, null, "null input"), Arguments.of("   ", null, "string containing only whitespace"));
//     }

    /* -------------------------------------------------------------
     *  Group: Invalid non‑numeric string leading to exception
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> invalidStringProvider() {
//         return Stream.of(Arguments.of("abcd", "abcd"), Arguments.of("20-20", "20-20"));
//     }

    /**
     * Convert an arbitrary object to a {@link Year}.
     *
     * @param value     the object to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used for fallback
     *                  conversions; may be {@code null}
     * @return the converted {@link Year} or {@code null}
     * @throws IllegalArgumentException if conversion is impossible
     */
//     public static Year toYear(Object value, Converter converter) {
//         // 1️⃣  Null handling – the tests expect a null return.
//         if (value == null) {
//             return null;
//         }
//         // 2️⃣  Already a Year?
//         if (value instanceof Year) {
//             return (Year) value;
//         }
//         // 3️⃣  CharSequence (String, StringBuilder, …)
//         if (value instanceof CharSequence) {
//             String text = value.toString().trim();
//             // Empty / whitespace‑only strings map to null.
//             if (text.isEmpty()) {
//                 return null;
//             }
//             // Try a plain integer year first.
//             try {
//                 int y = Integer.parseInt(text);
//                 return Year.of(y);
//             } catch (NumberFormatException parseIntEx) {
//                 // Not a plain integer – fall back to ZonedDateTime parsing.
//                 try {
//                     ZonedDateTime zdt = toZonedDateTime(text, converter);
//                     if (zdt != null) {
//                         return Year.of(zdt.getYear());
//                     }
//                 } catch (Exception fallbackEx) {
//                     // Wrap the original parsing exception as the cause.
//                     throw new IllegalArgumentException("Unable to parse 4-digit year from '" + text + "'", fallbackEx);
//                 }
//                 // If we reach here the fallback produced null.
//                 throw new IllegalArgumentException("Unable to parse 4-digit year from '" + text + "'", parseIntEx);
//             }
//         }
//         // 4️⃣  Number – treat as epoch milliseconds.
//         if (value instanceof Number) {
//             long epochMilli = ((Number) value).longValue();
//             try {
//                 ZonedDateTime zdt = Instant.ofEpochMilli(epochMilli).atZone(ZoneOffset.UTC);
//                 return Year.of(zdt.getYear());
//             } catch (DateTimeException e) {
//                 throw new IllegalArgumentException("Unable to parse 4-digit year from '" + value + "'", e);
//             }
//         }
//         // 5️⃣  java.util.Date
//         if (value instanceof Date) {
//             Instant instant = ((Date) value).toInstant();
//             ZonedDateTime zdt = instant.atZone(ZoneOffset.UTC);
//             return Year.of(zdt.getYear());
//         }
//         // 6️⃣  java.util.Calendar
//         if (value instanceof Calendar) {
//             Instant instant = ((Calendar) value).toInstant();
//             ZonedDateTime zdt = instant.atZone(ZoneOffset.UTC);
//             return Year.of(zdt.getYear());
//         }
//         // 7️⃣  Fallback – ask the Converter (if any) to produce a ZonedDateTime.
//         try {
//             ZonedDateTime zdt = toZonedDateTime(value, converter);
//             if (zdt != null) {
//                 return Year.of(zdt.getYear());
//             }
//         } catch (Exception e) {
//             throw new IllegalArgumentException("Unable to parse 4-digit year from '" + value + "'", e);
//         }
//         // 8️⃣  Nothing worked – throw a clear exception.
//         throw new IllegalArgumentException("Unable to parse 4-digit year from '" + value + "'");
//     }

    /**
     * Convert an arbitrary object to a {@link ZonedDateTime}.
     *
     * This method is deliberately simple – it exists so that the test suite
     * can mock it (see {@code converterExceptionDuringFallbackIsWrappedInIllegalArgumentException}).
     *
     * @param value     the object to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used for conversion;
     *                  may be {@code null}
     * @return a {@link ZonedDateTime} or {@code null}
     * @throws Exception any exception that occurs during conversion
     */
//     public static ZonedDateTime toZonedDateTime(Object value, Converter converter) throws Exception {
//         if (value == null) {
//             return null;
//         }
//         // Direct handling for the most common types.
//         if (value instanceof ZonedDateTime) {
//             return (ZonedDateTime) value;
//         }
//         if (value instanceof CharSequence) {
//             String text = value.toString().trim();
//             if (text.isEmpty()) {
//                 return null;
//             }
//             // Try ISO‑8601 parsing first.
//             try {
//                 return ZonedDateTime.parse(text);
//             } catch (DateTimeParseException ignored) {
//                 // Fall back to the supplied Converter (if any).
//                 if (converter != null) {
//                     return converter.convert(value, ZonedDateTime.class);
//                 }
//                 // No converter – re‑throw a generic exception.
//                 throw new IllegalArgumentException("Unable to parse ZonedDateTime from '" + text + "'");
//             }
//         }
//         if (value instanceof Date) {
//             Instant instant = ((Date) value).toInstant();
//             return instant.atZone(ZoneOffset.UTC);
//         }
//         if (value instanceof Calendar) {
//             Instant instant = ((Calendar) value).toInstant();
//             return instant.atZone(ZoneOffset.UTC);
//         }
//         if (value instanceof Number) {
//             long epochMilli = ((Number) value).longValue();
//             return Instant.ofEpochMilli(epochMilli).atZone(ZoneOffset.UTC);
//         }
//         // Final fallback – let the Converter try.
//         if (converter != null) {
//             return converter.convert(value, ZonedDateTime.class);
//         }
//         // Nothing we can do.
//         throw new IllegalArgumentException("Unable to convert '" + value + "' to ZonedDateTime");
//     }

//     @Test
//     void parsesSimpleFourDigitYearString() {
//         Year result = StringConversions.toYear("2023", converter);
//         assertEquals(Year.of(2023), result);
//     }

//     @Test
//     void trimsAndParsesYearStringWithWhitespace() {
//         Year result = StringConversions.toYear("  1999  ", converter);
//         assertEquals(Year.of(1999), result);
//     }

//     @Test
//     void fallsBackToZonedDateTimeConversionWhenStringCannotBeParsed() {
//         // A java.util.Date can be converted by the Converter to a ZonedDateTime.
//         Date date = Date.from(Instant.parse("2015-03-25T12:34:56Z"));
//         Year result = StringConversions.toYear(date, converter);
//         assertEquals(Year.of(2015), result);
//     }

//     @Test
//     void returnsNullWhenBothParsingAndZonedDateTimeConversionYieldNull() {
//         // Passing null should result in a null return (parse fails, conversion returns null).
//         Year result = StringConversions.toYear(null, converter);
//         assertNull(result);
//     }

//     @Test
//     void throwsIllegalArgumentExceptionWhenParsingAndConversionBothFail() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear("not-a-year", converter));
//         // Verify that the message contains the original (un‑trimmed) input.
//         assertTrue(ex.getMessage().contains("Unable to parse 4-digit year from 'not-a-year'"), "Exception message should mention the original value");
//         // The cause should be the original parsing exception.
//         assertNotNull(ex.getCause());
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("integerParsingProvider")
//     void parsesIntegerString(String input, Year expected, String description) {
//         Year result = StringConversions.toYear(input, null);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("fallbackIsoProvider")
//     void fallsBackToZonedDateTimeWhenStringIsNotAnInt(String input, Year expected, String description) {
//         Year result = StringConversions.toYear(input, null);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("dateParsingProvider")
//     void parsesDateOrCalendarViaZonedDateTime(Object input, Year expected, String description) {
//         Year result = StringConversions.toYear(input, null);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("nullAndEmptyProvider")
//     void returnsNullWhenInputIsNullOrBlank(Object input, Year expected, String description) {
//         Year result = StringConversions.toYear(input, null);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] Invalid string ''{0}''")
//     @MethodSource("invalidStringProvider")
//     void throwsIllegalArgumentExceptionWhenBothParsingAndFallbackFail(String input, String original) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear(input, null));
//         assertTrue(ex.getMessage().contains("Unable to parse 4-digit year from '" + original + "'"), "Exception message must contain the original input");
//         assertNotNull(ex.getCause(), "Cause should be the original parsing exception");
//     }

    /* -------------------------------------------------------------
     *  Group: ClassCastException fallback with non‑string numeric
     * ------------------------------------------------------------- */
//     @Test
//     void integerInputFallsBackToEpochMilliseconds() {
//         // 1234 milliseconds after epoch => year 1970
//         Year result = StringConversions.toYear(1234, null);
//         assertEquals(Year.of(1970), result);
//     }

    /* -------------------------------------------------------------
     *  Group: Out‑of‑range year via fallback ZonedDateTime
     * ------------------------------------------------------------- */
//     @Test
//     void outOfRangeYearFromZonedDateTimeCausesIllegalArgumentException() {
//         String hugeYear = "1000000000-01-01T00:00:00Z";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear(hugeYear, null));
//         assertTrue(ex.getMessage().contains("Unable to parse 4-digit year from '" + hugeYear + "'"));
//     }

    /* -------------------------------------------------------------
     *  Group: ClassCastException with unsupported type
     * ------------------------------------------------------------- */
//     @Test
//     void booleanInputResultsInIllegalArgumentException() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear(true, null));
//         assertTrue(ex.getMessage().contains("Unable to parse 4-digit year from 'true'"));
//     }

    /* -------------------------------------------------------------
     *  Group: Converter exception during fallback conversion
     * ------------------------------------------------------------- */
//     @Test
//     void converterExceptionDuringFallbackIsWrappedInIllegalArgumentException() {
//         // Mock the static call to StringConversions.toZonedDateTime to throw.
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenThrow(new RuntimeException("Converter failure"));
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear("invalid-date", null));
//             assertTrue(ex.getMessage().contains("Unable to parse 4-digit year from 'invalid-date'"));
//             assertNotNull(ex.getCause(), "The cause should be the RuntimeException from the mocked static method");
//         }
//     }
}