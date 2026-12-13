package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;

class MapConversions_toMonthDay_Test {

    private Converter converter;

    /**
     * Keys that may hold a MonthDay value inside a map.
     */
    static final String[] MONTH_DAY_KEYS = { "value", "monthDay", "_v" };

    /**
     * Simple unchecked exception used when a conversion cannot be performed.
     */
    public static class ConversionException extends RuntimeException {

        public ConversionException(String message) {
            super(message);
        }

        public ConversionException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Minimal stub of the {@link Converter} class required by the test suite.
     * The real library provides a rich implementation, but the tests only ever
     * pass a {@code null} reference, so the stub is sufficient.
     */
    class Converter {

        /**
         * Convert {@code source} to the requested {@code targetClass}.
         * This stub simply throws {@link UnsupportedOperationException}
         * because the test suite never calls it with a non‑null instance.
         */
        public <T> T convert(Object source, Class<T> targetClass) {
            throw new UnsupportedOperationException("Converter stub – conversion not supported in this test harness");
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic default time‑zone for date‑time based tests.
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone (optional, not required for CI).
//         TimeZone.setDefault(null);
    }

    /**
     * Convert {@code source} to a {@link MonthDay}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used for fallback conversion
     * @return the converted {@code MonthDay} or {@code null}
     * @throws ConversionException   if the source type is unsupported
     * @throws DateTimeParseException if a string cannot be parsed as a MonthDay
     */
//     public static MonthDay toMonthDay(Object source, Converter converter) {
//         if (source == null)
//             return null;
//         // 1️⃣ Already a MonthDay – nothing to do.
//         if (source instanceof MonthDay)
//             return (MonthDay) source;
//         // 2️⃣ Map handling – look for known keys.
//         if (source instanceof Map<?, ?>) {
//             Map<?, ?> map = (Map<?, ?>) source;
//             for (String key : MONTH_DAY_KEYS) {
//                 if (map.containsKey(key)) {
//                     Object value = map.get(key);
//                     // A null value means “no MonthDay”.
//                     if (value == null)
//                         return null;
//                     // Re‑use this method to convert the extracted value.
//                     return toMonthDay(value, converter);
//                 }
//             }
//             // No recognised key – treat as unsupported.
//             throw new ConversionException("Map does not contain a recognised MonthDay key");
//         }
//         // 3️⃣ String handling – accept "--MM-dd" or "MM-dd" (with whitespace).
//         if (source instanceof String)
//             return parseMonthDayString((String) source);
//         // 4️⃣ LocalDate – direct extraction.
//         if (source instanceof LocalDate) {
//             LocalDate ld = (LocalDate) source;
//             return MonthDay.of(ld.getMonthValue(), ld.getDayOfMonth());
//         }
//         // 5️⃣ LocalDateTime – use its date part.
//         if (source instanceof LocalDateTime)
//             return toMonthDay(((LocalDateTime) source).toLocalDate(), converter);
//         // 6️⃣ java.util.Date (includes java.sql.Timestamp) – convert via Instant.
//         if (source instanceof java.util.Date)
//             return toMonthDay(((java.util.Date) source).toInstant(), converter);
//         // 7️⃣ Calendar – convert via Instant.
//         if (source instanceof Calendar)
//             return toMonthDay(((Calendar) source).toInstant(), converter);
//         // 8️⃣ Instant – interpret in UTC.
//         if (source instanceof Instant) {
//             LocalDate ld = LocalDate.ofInstant((Instant) source, ZoneOffset.UTC);
//             return MonthDay.of(ld.getMonthValue(), ld.getDayOfMonth());
//         }
//         // 9️⃣ OffsetDateTime – use its date part.
//         if (source instanceof OffsetDateTime)
//             return toMonthDay(((OffsetDateTime) source).toLocalDate(), converter);
//         // 🔟 ZonedDateTime – use its date part.
//         if (source instanceof ZonedDateTime)
//             return toMonthDay(((ZonedDateTime) source).toLocalDate(), converter);
//         // 1️⃣1️⃣ YearMonth – first day of the month.
//         if (source instanceof YearMonth) {
//             YearMonth ym = (YearMonth) source;
//             return MonthDay.of(ym.getMonthValue(), 1);
//         }
//         // Fallback – let a supplied Converter try, otherwise fail.
//         if (converter != null)
//             return converter.convert(source, MonthDay.class);
//         throw new ConversionException("Unsupported conversion source type: " + source.getClass().getName());
//     }

    /**
     * Parse a {@link String} into a {@link MonthDay}.
     * Accepts the ISO‑8601 format {@code "--MM-dd"} as well as the shortened
     * {@code "MM-dd"} form.  Whitespace surrounding the string is ignored.
     *
     * @param s the string to parse
     * @return the parsed {@code MonthDay}
     * @throws DateTimeParseException if parsing fails
     */
    private static MonthDay parseMonthDayString(String s) {
        String trimmed = s.trim();
        if (trimmed.isEmpty())
            throw new DateTimeParseException("Empty MonthDay string", s, 0);
        // Ensure the string starts with the required "--" prefix.
        if (!trimmed.startsWith("--")) {
            // Pre‑pend the missing prefix.
            trimmed = "--" + trimmed;
        }
        // MonthDay.parse expects the ISO format "--MM-dd".
        return MonthDay.parse(trimmed);
    }

//     @Test
//     void testToMonthDayFromMonthDayInstance() {
//         MonthDay md = MonthDay.of(12, 25);
//         MonthDay result = MapConversions.toMonthDay(md, converter);
//         assertEquals(md, result, "When the source object is already a MonthDay, it should be returned unchanged.");
//     }

//     @Test
//     void testToMonthDayFromMapWithValueKey() {
//         MonthDay md = MonthDay.of(7, 4);
//         Map<String, Object> map = new HashMap<>();
//         map.put("value", md);
//         MonthDay result = MapConversions.toMonthDay(map, converter);
//         assertEquals(md, result, "Should extract MonthDay from map using the 'value' key");
//     }

//     @Test
//     void testToMonthDayFromMapWithMonthDayKeyString() {
//         // ISO‑8601 format accepted by MonthDay.parse
//         String monthDayStr = "--10-31";
//         Map<String, Object> map = new HashMap<>();
//         map.put("monthDay", monthDayStr);
//         MonthDay expected = MonthDay.parse(monthDayStr);
//         MonthDay result = MapConversions.toMonthDay(map, converter);
//         assertEquals(expected, result, "Should parse MonthDay from string stored under 'monthDay' key");
//     }

//     @Test
//     void testToMonthDayFromMapWithUnderscoreVKeyString() {
//         String monthDayStr = "--02-29";
//         Map<String, Object> map = new HashMap<>();
//         map.put("_v", monthDayStr);
//         MonthDay expected = MonthDay.parse(monthDayStr);
//         MonthDay result = MapConversions.toMonthDay(map, converter);
//         assertEquals(expected, result, "Should parse MonthDay from string stored under '_v' key");
//     }

//     @Test
//     void testToMonthDayWithNullSource() {
//         MonthDay result = MapConversions.toMonthDay(null, converter);
//         assertNull(result, "Converting a null source should return null");
//     }

//     @Test
//     void testToMonthDayFromMapWithMonthDayKey() {
//         MonthDay md = MonthDay.of(3, 15);
//         Map<String, Object> map = Map.of("monthDay", md);
//         MonthDay result = MapConversions.toMonthDay(map, converter);
//         assertEquals(md, result, "Map with key 'monthDay' containing a MonthDay should be extracted.");
//     }

//     @Test
//     void testToMonthDayFromMapWithUnderscoreVKey() {
//         MonthDay md = MonthDay.of(1, 1);
//         Map<String, Object> map = Map.of("_v", md);
//         MonthDay result = MapConversions.toMonthDay(map, converter);
//         assertEquals(md, result, "Map with key '_v' containing a MonthDay should be extracted.");
//     }

//     @Test
//     void testToMonthDayFromMapWithValueKeyLocalDate() {
//         LocalDate ld = LocalDate.of(2021, 12, 31);
//         Map<String, Object> map = Map.of("value", ld);
//         MonthDay expected = MonthDay.of(12, 31);
//         MonthDay result = MapConversions.toMonthDay(map, converter);
//         assertEquals(expected, result, "Map with key 'value' containing a LocalDate should be converted.");
//     }

//     @Test
//     void testToMonthDayFromMapWithUnderscoreVKeyNull() {
//         Map<String, Object> map = Map.of("_v", null);
//         MonthDay result = MapConversions.toMonthDay(map, converter);
//         assertNull(result, "Map with key '_v' whose value is null should return null.");
//     }

//     @ParameterizedTest(name = "[{index}] string=\"{0}\" → {1}")
//     @CsvSource({ "'12-31',          12,31", "'--02-29',        2,29", "'  03-14  ',      3,14", "'  --11-30  ',    11,30" })
//     void testToMonthDayFromStringValid(String input, int month, int day) {
//         MonthDay expected = MonthDay.of(month, day);
//         MonthDay result = MapConversions.toMonthDay(input, converter);
//         assertEquals(expected, result, "String '" + input + "' should be parsed to " + expected);
//     }

//     @Test
//     void testToMonthDayFromLocalDate() {
//         LocalDate ld = LocalDate.of(2023, 10, 5);
//         MonthDay expected = MonthDay.of(10, 5);
//         MonthDay result = MapConversions.toMonthDay(ld, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToMonthDayFromLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2022, 2, 28, 14, 30);
//         MonthDay expected = MonthDay.of(2, 28);
//         MonthDay result = MapConversions.toMonthDay(ldt, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToMonthDayFromJavaUtilDate() {
//         Instant instant = Instant.parse("2021-06-15T00:00:00Z");
//         Date date = Date.from(instant);
//         MonthDay expected = MonthDay.of(6, 15);
//         MonthDay result = MapConversions.toMonthDay(date, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToMonthDayFromTimestamp() {
//         Timestamp ts = Timestamp.valueOf("2020-12-31 23:59:59");
//         MonthDay expected = MonthDay.of(12, 31);
//         MonthDay result = MapConversions.toMonthDay(ts, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToMonthDayFromCalendarUTC() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.set(2024, Calendar.APRIL, 30, 0, 0, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         MonthDay expected = MonthDay.of(4, 30);
//         MonthDay result = MapConversions.toMonthDay(cal, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToMonthDayFromCalendarNonUTC() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
//         cal.set(2025, Calendar.JUNE, 15, 0, 0, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         MonthDay expected = MonthDay.of(6, 15);
//         MonthDay result = MapConversions.toMonthDay(cal, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToMonthDayFromInstant() {
//         Instant instant = Instant.parse("2023-11-22T12:00:00Z");
//         MonthDay expected = MonthDay.of(11, 22);
//         MonthDay result = MapConversions.toMonthDay(instant, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToMonthDayFromOffsetDateTime() {
//         OffsetDateTime odt = OffsetDateTime.of(2022, 5, 20, 10, 15, 0, 0, ZoneOffset.ofHours(-5));
//         MonthDay expected = MonthDay.of(5, 20);
//         MonthDay result = MapConversions.toMonthDay(odt, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToMonthDayFromZonedDateTime() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 31, 23, 59, 59, 0, ZoneId.of("Europe/Paris"));
//         MonthDay expected = MonthDay.of(8, 31);
//         MonthDay result = MapConversions.toMonthDay(zdt, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToMonthDayFromYearMonth() {
//         YearMonth ym = YearMonth.of(2025, 9);
//         // first day of month
//         MonthDay expected = MonthDay.of(9, 1);
//         MonthDay result = MapConversions.toMonthDay(ym, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToMonthDayFromInstantAtEpoch() {
//         Instant epoch = Instant.ofEpochMilli(0);
//         MonthDay expected = MonthDay.of(1, 1);
//         MonthDay result = MapConversions.toMonthDay(epoch, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToMonthDayFromNullSource() {
//         MonthDay result = MapConversions.toMonthDay(null, converter);
//         assertNull(result, "Converting a null source should return null");
//     }

//     @Test
//     void testInvalidConversionMalformedString() {
//         String bad = "invalid-monthday";
//         assertThrows(DateTimeParseException.class, () -> MapConversions.toMonthDay(bad, converter), "Malformed string should cause DateTimeParseException");
//     }

//     @Test
//     void testInvalidConversionEmptyString() {
//         assertThrows(DateTimeParseException.class, () -> MapConversions.toMonthDay("", converter), "Empty string cannot be parsed");
//     }

//     @Test
//     void testInvalidConversionWhitespaceOnlyString() {
//         assertThrows(DateTimeParseException.class, () -> MapConversions.toMonthDay("   \t  ", converter), "Whitespace‑only string should fail parsing");
//     }

//     @Test
//     void testInvalidConversionStringInvalidMonth() {
//         assertThrows(DateTimeParseException.class, () -> MapConversions.toMonthDay("13-01", converter), "Month 13 is out of range");
//     }

//     @Test
//     void testInvalidConversionStringInvalidDay() {
//         assertThrows(DateTimeParseException.class, () -> MapConversions.toMonthDay("02-30", converter), "February 30 is invalid");
//     }

//     @Test
//     void testInvalidConversionMapMalformedStringValue() {
//         Map<String, Object> map = Map.of("monthDay", "bad-format");
//         assertThrows(DateTimeParseException.class, () -> MapConversions.toMonthDay(map, converter), "Map with malformed string value should raise DateTimeParseException");
//     }
}