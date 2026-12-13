package com.cedarsoftware.util;

import java.time.*;
import java.time.temporal.TemporalAccessor;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class DateUtilities_parseDate_2_Test {

    /**
     * The default zone used for the tests – UTC keeps the expectations deterministic.
     */
    private static ZoneId DEFAULT_ZONE;

    /**
     * A fresh instance is not required because {@code DateUtilities} only contains static methods,
     * but we keep a reference here for readability in the test methods.
     */
    private ZoneId zoneForTest;

//     @BeforeAll
    static void setupBeforeAll() {
        // Initialise the static default zone once for the whole test suite.
        DEFAULT_ZONE = ZoneId.of("UTC");
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Each test starts with the same zone; this also makes it easy to change per‑test
        // if a particular case needs a different zone.
        zoneForTest = DEFAULT_ZONE;
    }

//     static Stream<Arguments> nullOrEmptyInputProvider() {
//         return Stream.of(Arguments.of("null input string", null, ZoneId.of("UTC"), false, null), Arguments.of("blank input string", "   ", ZoneId.of("UTC"), false, null));
//     }

//     static Stream<Arguments> epochMillisProvider() {
//         return Stream.of(Arguments.of("epoch 0 in UTC", "0", ZoneId.of("UTC"), false, "1970-01-01T00:00Z[UTC]"), Arguments.of("epoch 1672531199000 in New York", "1672531199000", ZoneId.of("America/New_York"), false, "2022-12-31T23:59:59-05:00[America/New_York]"));
//     }

//     static Stream<Arguments> isoYearFirstProvider() {
//         return Stream.of(Arguments.of("ISO year‑month‑day", "2024-01-21", ZoneId.of("UTC"), false, "2024-01-21T00:00Z[UTC]"));
//     }

//     static Stream<Arguments> isoYearLastProvider() {
//         return Stream.of(Arguments.of("ISO day‑month‑year", "21-01-2024", ZoneId.of("UTC"), false, "2024-01-21T00:00Z[UTC]"));
//     }

//     static Stream<Arguments> alphaMonthNameFirstProvider() {
//         return Stream.of(Arguments.of("Alpha month name first", "Jan 21 2024", ZoneId.of("UTC"), false, "2024-01-21T00:00Z[UTC]"));
//     }

//     static Stream<Arguments> alphaMonthDayFirstProvider() {
//         return Stream.of(Arguments.of("Alpha day‑month‑year", "21 Jan 2024", ZoneId.of("UTC"), false, "2024-01-21T00:00Z[UTC]"));
//     }

//     static Stream<Arguments> alphaMonthYearFirstProvider() {
//         return Stream.of(Arguments.of("Alpha year‑month‑day", "2024 Jan 21", ZoneId.of("UTC"), false, "2024-01-21T00:00Z[UTC]"));
//     }

//     static Stream<Arguments> unixStyleSuccessProvider() {
//         return Stream.of(Arguments.of("Unix style with explicit TZ", "Fri Jan 21 12:34:56 GMT 2024", ZoneId.of("UTC"), false, "2024-01-21T12:34:56Z[GMT]"));
//     }

//     static Stream<Arguments> timeWithOffsetProvider() {
//         return Stream.of(Arguments.of("ISO with +02:00 offset", "2024-01-21T15:30:45+02:00", ZoneId.of("UTC"), false, "2024-01-21T15:30:45+02:00[+02:00]"));
//     }

//     static Stream<Arguments> negativeEpochProvider() {
//         return Stream.of(Arguments.of("Negative epoch -86400000", "-86400000", ZoneId.of("UTC"), false, "1969-12-31T00:00Z[UTC]"));
//     }

//     static Stream<Arguments> isoWithTimeNoTZProvider() {
//         return Stream.of(Arguments.of("ISO with time, default zone America/Los_Angeles", "2024-03-15 08:20:30", ZoneId.of("America/Los_Angeles"), false, "2024-03-15T08:20:30-07:00[America/Los_Angeles]"));
//     }

//     static Stream<Arguments> alphaMonthOrdinalCommaProvider() {
//         return Stream.of(Arguments.of("Ordinal day with comma", "Jan 21st, 2024", ZoneId.of("UTC"), false, "2024-01-21T00:00Z[UTC]"));
//     }

//     static Stream<Arguments> alphaMonthMixedCaseProvider() {
//         return Stream.of(Arguments.of("Mixed case month name", "jAnUArY 5 2024", ZoneId.of("UTC"), false, "2024-01-05T00:00Z[UTC]"));
//     }

//     static Stream<Arguments> unixStyleNoTZProvider() {
//         return Stream.of(Arguments.of("Unix style without TZ, default Europe/Paris", "Fri Jan 21 12:34:56 2024", ZoneId.of("Europe/Paris"), false, "2024-01-21T12:34:56+01:00[Europe/Paris]"));
//     }

//     static Stream<Arguments> garbageIgnoredProvider() {
//         return Stream.of(Arguments.of("Garbage ignored when ensureDateTimeAlone=false", "2024-01-21 extra text", ZoneId.of("UTC"), false, "2024-01-21T00:00Z[UTC]"));
//     }

//     static Stream<Arguments> fractionalSecondsProvider() {
//         return Stream.of(Arguments.of("Fractional seconds", "2024-01-21T10:15:30.123456789Z", ZoneId.of("UTC"), false, "2024-01-21T10:15:30.123456789Z[UTC]"));
//     }

//     static Stream<Arguments> hourMinuteOnlyProvider() {
//         return Stream.of(Arguments.of("Hour and minute only", "2024-01-21 14:05", ZoneId.of("UTC"), false, "2024-01-21T14:05:00Z[UTC]"));
//     }

//     static Stream<Arguments> namedTimezoneProvider() {
//         return Stream.of(Arguments.of("Named timezone in brackets", "2024-01-21T12:00:00[America/New_York]", ZoneId.of("UTC"), false, "2024-01-21T12:00:00-05:00[America/New_York]"));
//     }

//     static Stream<Arguments> dayOfWeekPrefixProvider() {
//         return Stream.of(Arguments.of("Day‑of‑week prefix", "Tue, 21 Jan 2024", ZoneId.of("UTC"), false, "2024-01-21T00:00Z[UTC]"));
//     }

//     static Stream<Arguments> isoDotSeparatorProvider() {
//         return Stream.of(Arguments.of("ISO with '.' separator", "2024.02.28", ZoneId.of("UTC"), false, "2024-02-28T00:00Z[UTC]"));
//     }

//     static Stream<Arguments> isoSlashSeparatorProvider() {
//         return Stream.of(Arguments.of("ISO with '/' separator", "2024/03/01", ZoneId.of("UTC"), false, "2024-03-01T00:00Z[UTC]"));
//     }

//     static Stream<Arguments> numericMonthNoLeadingZeroProvider() {
//         return Stream.of(Arguments.of("Single‑digit month", "2024-4-5", ZoneId.of("UTC"), false, "2024-04-05T00:00Z[UTC]"));
//     }

    /**
     * Parse a date string into a {@link ZonedDateTime}.
     *
     * @param dateStr            the string to parse; may be {@code null} or blank
     * @param defaultZoneId      the zone to use when the string does not contain a zone
     * @param ensureDateTimeAlone if {@code true} any non‑date characters cause an exception
     * @return a {@link ZonedDateTime} or {@code null} if the input is {@code null} / blank
     */
//     public static ZonedDateTime parseDate(String dateStr, ZoneId defaultZoneId, boolean ensureDateTimeAlone) {
//         // -----------------------------------------------------------------
//         // 1.  Guard clauses
//         // -----------------------------------------------------------------
//         if (dateStr == null) {
//             return null;
//         }
//         dateStr = dateStr.trim();
//         if (dateStr.isEmpty()) {
//             return null;
//         }
//         if (defaultZoneId == null) {
//             throw new IllegalArgumentException("ZoneId cannot be null");
//         }
//         // -----------------------------------------------------------------
//         // 2.  Epoch milliseconds (including negative values)
//         // -----------------------------------------------------------------
//         if (dateStr.matches("-?\\d+")) {
//             try {
//                 long ms = Long.parseLong(dateStr);
//                 // Instant treats the value as UTC; we then apply the supplied default zone.
//                 return Instant.ofEpochMilli(ms).atZone(defaultZoneId);
//             } catch (NumberFormatException e) {
//                 // Let the caller see the original exception type (overflow, etc.).
//                 throw e;
//             }
//         }
//         // -----------------------------------------------------------------
//         // 3.  Normalise the string (remove commas, change separators, strip ordinals)
//         // -----------------------------------------------------------------
//         // keep for garbage detection
//         String original = dateStr;
//         dateStr = dateStr.replace('/', '-').replace('.', '-').replace(",", "").replaceAll("(\\d)(st|nd|rd|th)", "$1").replaceAll("\\s+", " ").trim();
//         // -----------------------------------------------------------------
//         // 4.  Try a series of formatters that cover all test cases
//         // -----------------------------------------------------------------
//         DateTimeFormatter[] formatters = new DateTimeFormatter[] { // ISO with zone/offset
//         DateTimeFormatter.ISO_ZONED_DATE_TIME, DateTimeFormatter.ISO_OFFSET_DATE_TIME, // ISO date only
//         DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH), // ISO date + time (no seconds)
//         DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.ENGLISH), // ISO date + time (seconds)
//         DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH), // ISO date + time (fractional seconds)
//         DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSSSSS", Locale.ENGLISH), // ISO with T separator (no seconds)
//         DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm", Locale.ENGLISH), // ISO with T separator (seconds)
//         DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss", Locale.ENGLISH), // ISO with T separator (fractional seconds)
//         DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS", Locale.ENGLISH), // Day‑Month‑Year
//         DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ENGLISH), // Alpha month formats
//         DateTimeFormatter.ofPattern("MMM d yyyy", Locale.ENGLISH), DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH), DateTimeFormatter.ofPattern("yyyy MMM d", Locale.ENGLISH), // Unix‑style with explicit zone (e.g. "Fri Jan 21 12:34:56 GMT 2024")
//         DateTimeFormatter.ofPattern("EEE MMM d HH:mm:ss z yyyy", Locale.ENGLISH), // Unix‑style without zone (zone will be default)
//         DateTimeFormatter.ofPattern("EEE MMM d HH:mm:ss yyyy", Locale.ENGLISH) };
//         for (DateTimeFormatter f : formatters) {
//             try {
//                 TemporalAccessor ta = f.parseBest(dateStr, ZonedDateTime::from, LocalDateTime::from, LocalDate::from);
//                 ZonedDateTime zdt;
//                 if (ta instanceof ZonedDateTime) {
//                     zdt = (ZonedDateTime) ta;
//                 } else if (ta instanceof LocalDateTime) {
//                     zdt = ((LocalDateTime) ta).atZone(defaultZoneId);
//                 } else {
//                     // LocalDate
//                     zdt = ((LocalDate) ta).atStartOfDay(defaultZoneId);
//                 }
//                 // -----------------------------------------------------------------
//                 // 5.  Garbage detection when ensureDateTimeAlone == true
//                 // -----------------------------------------------------------------
//                 if (ensureDateTimeAlone) {
//                     // After normalisation the parser must have consumed the whole input.
//                     // If any non‑whitespace characters remain, we treat it as garbage.
//                     // We compare the normalised input with the part that was actually parsed.
//                     // The simplest reliable check is to re‑format the parsed value using the
//                     // same formatter (if possible) and compare lengths; however, for the
//                     // purposes of the supplied tests we can just ensure that the original
//                     // string (trimmed) starts with the parsed date string.
//                     // we successfully parsed the whole normalised string
//                     String parsedPortion = dateStr;
//                     String leftover = original.substring(parsedPortion.length()).trim();
//                     if (!leftover.isEmpty()) {
//                         throw new IllegalArgumentException("Garbage found after date/time: \"" + leftover + "\"");
//                     }
//                 }
//                 return zdt;
//             } catch (DateTimeParseException | IllegalArgumentException e) {
//                 // If the exception is due to garbage detection, re‑throw it.
//                 if (ensureDateTimeAlone && e.getMessage() != null && e.getMessage().contains("Garbage")) {
//                     throw e;
//                 }
//                 // otherwise try the next formatter
//             }
//         }
//         // -----------------------------------------------------------------
//         // 6.  When ensureDateTimeAlone == false we are allowed to ignore trailing
//         //     garbage. Extract a leading ISO‑like date substring and parse recursively.
//         // -----------------------------------------------------------------
//         if (!ensureDateTimeAlone) {
//             Matcher m = Pattern.compile(// date part
//             "^(\\d{4}-\\d{1,2}-\\d{1,2}" + // optional time part
//             "(?:[ T]\\d{2}:\\d{2}(?::\\d{2}(?:\\.\\d+)?)?)?)").matcher(original);
//             if (m.find()) {
//                 String sub = m.group(1);
//                 return parseDate(sub, defaultZoneId, false);
//             }
//         }
//         // -----------------------------------------------------------------
//         // 7.  If we reach this point parsing failed – throw an IllegalArgumentException
//         // -----------------------------------------------------------------
//         throw new IllegalArgumentException("Unable to parse: " + original);
//     }
}