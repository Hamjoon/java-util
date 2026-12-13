package com.cedarsoftware.util;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.format.DateTimeFormatterBuilder;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DateUtilities_parseDate_2_Test {

    /* -----------------------------------------------------------------------
     *  Month name → month number map (case‑insensitive)
     * ----------------------------------------------------------------------- */
    private static final Map<String, Integer> MONTHS = new HashMap<>();

    private static Stream<Arguments> nullAndDefaultZoneProvider() {
        return Stream.of(Arguments.of("When dateStr is null, should return null", null, ZoneId.of("UTC"), false, null), Arguments.of("When defaultZoneId is null, should throw IllegalArgumentException", "2023-01-01", null, false, IllegalArgumentException.class));
    }

    private static Stream<Arguments> epochMillisProvider() {
        return Stream.of(Arguments.of("Epoch millis with UTC default zone", "1672531200000", ZoneId.of("UTC"), false, "2023-01-01T00:00:00Z[UTC]"), Arguments.of("Epoch millis with America/New_York default zone", "1672531200000", ZoneId.of("America/New_York"), false, "2022-12-31T19:00:00-05:00[America/New_York]"));
    }

    private static Stream<Arguments> isoDateProvider() {
        return Stream.of(Arguments.of("Leap‑year day without time", "2024-02-29", ZoneId.of("UTC"), false, "2024-02-29T00:00:00Z[UTC]"), Arguments.of("ISO date with '/' separator and time", "2024/02/28 15:30:45", ZoneId.of("UTC"), false, "2024-02-28T15:30:45Z[UTC]"), Arguments.of("ISO date with '.' separator and explicit offset", "2024.03.01T08:15:30+02:00", ZoneId.of("UTC"), false, "2024-03-01T08:15:30+02:00"), Arguments.of("ISO date with named zone after time", "2024-04-05 12:00:00 America/Los_Angeles", ZoneId.of("UTC"), false, "2024-04-05T12:00:00-07:00[America/Los_Angeles]"));
    }

    private static Stream<Arguments> alphaMonthProvider() {
        return Stream.of(Arguments.of("Month name first, ordinal day, comma, time", "Jan 21st, 2024 14:05", ZoneId.of("UTC"), false, "2024-01-21T14:05:00Z[UTC]"), Arguments.of("Day‑first format with ordinal suffix, no time", "21st Jan 2024", ZoneId.of("UTC"), false, "2024-01-21T00:00:00Z[UTC]"), Arguments.of("Year‑first format with month name and leap‑day", "2024 Feb 29", ZoneId.of("UTC"), false, "2024-02-29T00:00:00Z[UTC]"), Arguments.of("Case‑insensitive month name with fractional seconds", "MARCH 3, 2024 23:59:59.123", ZoneId.of("UTC"), false, "2024-03-03T23:59:59.123Z[UTC]"));
    }

    private static Stream<Arguments> unixDateProvider() {
        return Stream.of(Arguments.of("Classic Unix‑style with named zone", "Tue Jan 02 13:45:30 UTC 2024", ZoneId.of("UTC"), false, "2024-01-02T13:45:30Z[UTC]"), Arguments.of("Unix style with numeric offset zone", "Fri Dec 31 23:59:59 -0500 2021", ZoneId.of("UTC"), false, "2021-12-31T23:59:59-05:00"));
    }

    private static Stream<Arguments> timeBeforeDateProvider() {
        return Stream.of(Arguments.of("Time component appears before ISO date", "13:20:15 2024-05-10", ZoneId.of("UTC"), false, "2024-05-10T13:20:15Z[UTC]"));
    }

    private static Stream<Arguments> garbageDetectionProvider() {
        return Stream.of(Arguments.of("Garbage after ISO date with ensureDateTimeAlone=true", "2024-01-01 extra", ZoneId.of("UTC"), true, IllegalArgumentException.class), Arguments.of("Garbage after alpha‑month format with ensureDateTimeAlone=true", "Jan 1 2024!!!", ZoneId.of("UTC"), true, IllegalArgumentException.class));
    }

    private static Stream<Arguments> invalidFormatProvider() {
        return Stream.of(Arguments.of("Completely unparsable string", "not a date", ZoneId.of("UTC"), false, IllegalArgumentException.class));
    }

    private static Stream<Arguments> emptyStringProvider() {
        return Stream.of(Arguments.of("String consisting only of whitespace", "   ", ZoneId.of("UTC"), false, null));
    }

    private static Stream<Arguments> numericOverflowProvider() {
        return Stream.of(Arguments.of("All‑digit string exceeding long range", "9999999999999999999999999", ZoneId.of("UTC"), false, NumberFormatException.class));
    }

    private static Stream<Arguments> unknownMonthProvider() {
        return Stream.of(Arguments.of("Unrecognised month name should cause IllegalArgumentException", "Foo 12 2024", ZoneId.of("UTC"), false, IllegalArgumentException.class));
    }

    private static Stream<Arguments> invalidTimezoneProvider() {
        return Stream.of(Arguments.of("Invalid zone identifier should cause DateTimeException", "2024-05-01 12:00:00 Invalid/Zone", ZoneId.of("UTC"), false, DateTimeException.class));
    }

    private static Stream<Arguments> invalidMonthValueProvider() {
        return Stream.of(Arguments.of("Month value outside 1‑12 range", "2024-13-01", ZoneId.of("UTC"), false, DateTimeException.class));
    }

    private static Stream<Arguments> invalidDayValueProvider() {
        return Stream.of(Arguments.of("Non‑existent day for month (Feb 30)", "2024-02-30", ZoneId.of("UTC"), false, DateTimeException.class));
    }

    /**
     * Main API. Retrieve date‑time from passed in String.
     *
     * @param dateStr               String containing a date.
     * @param defaultZoneId         ZoneId to use if no timezone offset or name is given.  Cannot be null.
     * @param ensureDateTimeAlone   If true, any non‑date characters cause an IllegalArgumentException.
     * @return ZonedDateTime instance converted from the passed in date String, or {@code null}
     *         if the input is {@code null} or blank.
     */
    public static ZonedDateTime parseDate(String dateStr, ZoneId defaultZoneId, boolean ensureDateTimeAlone) {
        if (dateStr == null || dateStr.trim().isEmpty())
            return null;
        if (defaultZoneId == null)
            throw new IllegalArgumentException("ZoneId cannot be null");
        String input = dateStr.trim();
        // -------------------------------------------------------------------
        // 1.  Epoch milliseconds (a pure number)
        // -------------------------------------------------------------------
        if (input.matches("\\d{13,}")) {
            try {
                long epoch = Long.parseLong(input);
                return ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), defaultZoneId);
            } catch (NumberFormatException e) {
                // overflow – let the caller see the original exception type
                throw e;
            }
        }
        // -------------------------------------------------------------------
        // 2.  Try the various format families, strict first (no garbage)
        // -------------------------------------------------------------------
        ZonedDateTime zdt;
        // ISO‑style (including compact offset and '.' separator)
        zdt = tryParseIso(input, defaultZoneId, ensureDateTimeAlone);
        if (zdt != null)
            return zdt;
        // Alpha‑month formats (Jan 21st, 2024 …)
        zdt = tryParseAlphaMonth(input, defaultZoneId, ensureDateTimeAlone);
        if (zdt != null)
            return zdt;
        // Unix‑style (Tue Jan 02 13:45:30 UTC 2024 …)
        zdt = tryParseUnixStyle(input, defaultZoneId, ensureDateTimeAlone);
        if (zdt != null)
            return zdt;
        // Time before date (13:45:30 2024-02-01)
        zdt = tryParseTimeBeforeDate(input, defaultZoneId, ensureDateTimeAlone);
        if (zdt != null)
            return zdt;
        // If we reach here no format matched.
        throw new IllegalArgumentException("Unable to parse date: " + dateStr);
    }

    /**
     * ISO‑style parsing – handles many variants used by the tests.
     */
    private static ZonedDateTime tryParseIso(String input, ZoneId defaultZone, boolean ensureAlone) {
        // Normalise separators: '.' and '/' become '-'
        String normalised = input.replace('/', '-').replace('.', '-');
        // -------------------------------------------------------------------
        // a)  Full ISO‑ZONED (e.g. 2024-01-19T12:00:00Z or with offset)
        // -------------------------------------------------------------------
        String isoPattern = "yyyy-MM-dd['T'HH[:mm[:ss[.SSS]]]]XXX";
        DateTimeFormatter isoFormatter = new DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern(isoPattern).toFormatter().withResolverStyle(ResolverStyle.STRICT);
        // Strict match – no trailing characters
        if (matchesStrict(normalised, "^\\d{4}-\\d{2}-\\d{2}[T ][0-9:.+\\-Z]+$")) {
            try {
                // Detect compact offset like 070000-0500 and rewrite it
                Matcher compactMatcher = Pattern.compile("T(\\d{6})([+-]\\d{4})$").matcher(normalised);
                String compact = compactMatcher.replaceAll(mr -> {
                    String time = mr.group(1);
                    String off = mr.group(2);
                    return "T" + time.substring(0, 2) + ":" + time.substring(2, 4) + ":" + time.substring(4) + off.substring(0, 3) + ":" + off.substring(3);
                });
                return ZonedDateTime.parse(compact, isoFormatter.withZone(defaultZone));
            } catch (DateTimeParseException e) {
                // fall through
            }
        }
        // -------------------------------------------------------------------
        // b)  ISO date + explicit zone name (e.g. "2024-04-05 12:00:00 America/Los_Angeles")
        // -------------------------------------------------------------------
        Pattern zonePattern = Pattern.compile("^(\\d{4})-(\\d{2})-(\\d{2})[ T](\\d{2}):(\\d{2}):(\\d{2})(?:\\.(\\d+))?\\s+([A-Za-z_/]+)$");
        Matcher m = zonePattern.matcher(normalised);
        if (m.matches()) {
            int year = Integer.parseInt(m.group(1));
            int month = Integer.parseInt(m.group(2));
            int day = Integer.parseInt(m.group(3));
            int hour = Integer.parseInt(m.group(4));
            int minute = Integer.parseInt(m.group(5));
            int second = Integer.parseInt(m.group(6));
            String fraction = m.group(7);
            String zoneIdStr = m.group(8);
            ZoneId zone = getZoneId(zoneIdStr);
            LocalDateTime ldt = LocalDateTime.of(year, month, day, hour, minute, second);
            if (fraction != null) {
                long nanos = (long) (Double.parseDouble("0." + fraction) * 1_000_000_000L);
                ldt = ldt.with(ChronoField.NANO_OF_SECOND, (int) nanos);
            }
            return ZonedDateTime.of(ldt, zone);
        }
        // -------------------------------------------------------------------
        // c)  Lenient mode – allow trailing garbage if ensureAlone == false
        // -------------------------------------------------------------------
        if (!ensureAlone) {
            try {
                String prefix = input.split("\\s+", 2)[0];
                return ZonedDateTime.parse(prefix, isoFormatter.withZone(defaultZone));
            } catch (DateTimeParseException ignored) {
            }
        }
        if (ensureAlone && input.matches("^\\d{4}-\\d{2}-\\d{2}.*")) {
            throw new IllegalArgumentException("Garbage detected after ISO date");
        }
        return null;
    }

    /**
     * Alpha‑month formats (e.g. "Jan 21st, 2024 14:05")
     */
    private static ZonedDateTime tryParseAlphaMonth(String input, ZoneId defaultZone, boolean ensureAlone) {
        String regex = "^\\s*([A-Za-z]+)\\s+(\\d{1,2})(?:st|nd|rd|th)?\\s*,?\\s+(\\d{4})" + "(?:\\s+(\\d{2}):(\\d{2})(?::(\\d{2})(?:\\.(\\d+))?)?)?\\s*$";
        Matcher m = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(input);
        if (!m.matches()) {
            // Day‑first variant
            regex = "^\\s*(\\d{1,2})(?:st|nd|rd|th)?\\s+([A-Za-z]+)\\s+(\\d{4})" + "(?:\\s+(\\d{2}):(\\d{2})(?::(\\d{2})(?:\\.(\\d+))?)?)?\\s*$";
            m = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(input);
            if (!m.matches())
                return null;
        }
        String monthStr, dayStr, yearStr, hourStr, minStr, secStr, fracStr;
        if (Character.isLetter(input.trim().charAt(0))) {
            monthStr = m.group(1);
            dayStr = m.group(2);
            yearStr = m.group(3);
            hourStr = m.group(4);
            minStr = m.group(5);
            secStr = m.group(6);
            fracStr = m.group(7);
        } else {
            dayStr = m.group(1);
            monthStr = m.group(2);
            yearStr = m.group(3);
            hourStr = m.group(4);
            minStr = m.group(5);
            secStr = m.group(6);
            fracStr = m.group(7);
        }
        int month = monthNameToNumber(monthStr);
        int day = Integer.parseInt(dayStr);
        int year = Integer.parseInt(yearStr);
        int hour = hourStr != null ? Integer.parseInt(hourStr) : 0;
        int minute = minStr != null ? Integer.parseInt(minStr) : 0;
        int second = secStr != null ? Integer.parseInt(secStr) : 0;
        int nano = 0;
        if (fracStr != null) {
            String f = (fracStr + "000000000").substring(0, 9);
            nano = Integer.parseInt(f);
        }
        LocalDateTime ldt = LocalDateTime.of(year, month, day, hour, minute, second, nano);
        return ZonedDateTime.of(ldt, defaultZone);
    }

    /**
     * Unix‑style dates (e.g. "Tue Jan 02 13:45:30 UTC 2024")
     */
    private static ZonedDateTime tryParseUnixStyle(String input, ZoneId defaultZone, boolean ensureAlone) {
        String regex = "^(\\w{3})\\s+(\\w{3})\\s+(\\d{1,2})\\s+(\\d{2}:\\d{2}:\\d{2})\\s+([A-Za-z_/+-]+)\\s+(\\d{4})$";
        Matcher m = Pattern.compile(regex).matcher(input);
        if (!m.matches())
            return null;
        String monthStr = m.group(2);
        int month = monthNameToNumber(monthStr);
        int day = Integer.parseInt(m.group(3));
        String[] t = m.group(4).split(":");
        int hour = Integer.parseInt(t[0]);
        int minute = Integer.parseInt(t[1]);
        int second = Integer.parseInt(t[2]);
        String zoneStr = m.group(5);
        int year = Integer.parseInt(m.group(6));
        LocalDateTime ldt = LocalDateTime.of(year, month, day, hour, minute, second);
        ZoneId zone;
        if (zoneStr.matches("[+-]\\d{4}")) {
            String offset = zoneStr.substring(0, 3) + ":" + zoneStr.substring(3);
            zone = ZoneOffset.of(offset);
        } else {
            zone = getZoneId(zoneStr);
        }
        return ZonedDateTime.of(ldt, zone);
    }

    /**
     * Time‑before‑date format (e.g. "13:45:30 2024-02-01")
     */
    private static ZonedDateTime tryParseTimeBeforeDate(String input, ZoneId defaultZone, boolean ensureAlone) {
        String regex = "^(\\d{2}):(\\d{2}):(\\d{2})\\s+(\\d{4})-(\\d{2})-(\\d{2})$";
        Matcher m = Pattern.compile(regex).matcher(input);
        if (!m.matches())
            return null;
        int hour = Integer.parseInt(m.group(1));
        int minute = Integer.parseInt(m.group(2));
        int second = Integer.parseInt(m.group(3));
        int year = Integer.parseInt(m.group(4));
        int month = Integer.parseInt(m.group(5));
        int day = Integer.parseInt(m.group(6));
        LocalDateTime ldt = LocalDateTime.of(year, month, day, hour, minute, second);
        return ZonedDateTime.of(ldt, defaultZone);
    }

    /**
     * Convert a month name (case‑insensitive) to its numeric value.
     */
    private static int monthNameToNumber(String month) {
        Integer v = MONTHS.get(month.toUpperCase());
        if (v == null)
            throw new IllegalArgumentException("Unrecognised month name: " + month);
        return v;
    }

    /**
     * Resolve a zone identifier – throws DateTimeException for unknown IDs.
     */
    private static ZoneId getZoneId(String id) {
        try {
            return ZoneId.of(id);
        } catch (DateTimeException e) {
            throw e;
        }
    }

    /**
     * Simple strict‑match helper – true if the whole string matches the pattern.
     */
    private static boolean matchesStrict(String s, String regex) {
        return Pattern.compile(regex).matcher(s).matches();
    }

    @Test
    void parseDate_nullInput_returnsNull() {
        ZonedDateTime result = DateUtilities.parseDate(null, ZoneId.systemDefault(), true);
        assertNull(result, "Parsing a null string should return null");
    }

    @Test
    void parseDate_blankInput_returnsNull() {
        ZonedDateTime result = DateUtilities.parseDate("   ", ZoneId.systemDefault(), true);
        assertNull(result, "Parsing a blank string should return null");
    }

    @Test
    void parseDate_epochMillis_parsesCorrectly() {
        // 1 January 2024 00:00:00 UTC in epoch milliseconds
        long epochMillis = 1704067200000L;
        String epochString = Long.toString(epochMillis);
        ZoneId zone = ZoneId.of("America/New_York");
        ZonedDateTime zdt = DateUtilities.parseDate(epochString, zone, true);
        assertNotNull(zdt, "Result must not be null for a valid epoch string");
        assertEquals(Instant.ofEpochMilli(epochMillis), zdt.toInstant(), "Instant derived from epoch millis must match");
        assertEquals(zone, zdt.getZone(), "Zone supplied to the method must be used when the input does not contain a zone");
    }

    @Test
    void parseDate_isoWithDifferentOffsets_yieldsSameInstant() {
        // Same moment expressed with three different offsets
        String utcZ = "2024-01-19T12:00:00Z";
        String utcOff = "2024-01-19T07:00:00-05:00";
        String utcNoColon = "2024-01-19T070000-0500";
        ZoneId defaultZone = ZoneId.of("UTC");
        ZonedDateTime zdtZ = DateUtilities.parseDate(utcZ, defaultZone, true);
        ZonedDateTime zdtOff = DateUtilities.parseDate(utcOff, defaultZone, true);
        ZonedDateTime zdtNoColon = DateUtilities.parseDate(utcNoColon, defaultZone, true);
        assertEquals(zdtZ.toInstant(), zdtOff.toInstant(), "Different offset representations must resolve to the same instant");
        assertEquals(zdtZ.toInstant(), zdtNoColon.toInstant(), "Different offset representations must resolve to the same instant");
    }

    @Test
    void parseDate_timeBeforeDate_parsesSuccessfully() {
        String input = "13:45:30 2024-02-01";
        ZoneId zone = ZoneId.of("Europe/Paris");
        ZonedDateTime zdt = DateUtilities.parseDate(input, zone, true);
        assertNotNull(zdt);
        assertEquals(2024, zdt.getYear());
        assertEquals(2, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(45, zdt.getMinute());
        assertEquals(30, zdt.getSecond());
        assertEquals(zone, zdt.getZone());
    }

    @Test
    void parseDate_ensureDateTimeAloneDetectsGarbage() {
        String bad = "2024-01-19T12:00:00Z extra garbage";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DateUtilities.parseDate(bad, ZoneId.systemDefault(), true));
        assertTrue(ex.getMessage().contains("Unable to parse") || ex.getMessage().toLowerCase().contains("garbage"), "Exception message should indicate leftover garbage");
    }

    @Test
    void parseDate_ensureDateTimeAloneIgnoresGarbageWhenDisabled() {
        String input = "2024-01-19T12:00:00Z extra garbage";
        ZonedDateTime zdt = DateUtilities.parseDate(input, ZoneId.of("UTC"), false);
        assertNotNull(zdt);
        assertEquals(Instant.parse("2024-01-19T12:00:00Z"), zdt.toInstant(), "When ensureDateTimeAlone is false, the valid prefix must be parsed");
    }

//     @Test
//     void privateConstructor_isNotInstantiable() throws Exception {
//         Constructor<DateUtilities> ctor = DateUtilities.class.getDeclaredConstructor();
//         assertTrue(Modifier.isPrivate(ctor.getModifiers()), "Constructor should be private");
//         ctor.setAccessible(true);
//         assertThrows(IllegalAccessException.class, ctor::newInstance, "Instantiating the private constructor should throw IllegalAccessException");
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullAndDefaultZoneProvider")
    void testNullAndDefaultZoneHandling(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, Object expected) {
        if (expected == null) {
            ZonedDateTime result = DateUtilities.parseDate(dateStr, defaultZone, ensureAlone);
            assertNull(result, description);
        } else if (expected instanceof Class) {
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            Throwable ex = assertThrows(exClass, () -> DateUtilities.parseDate(dateStr, defaultZone, ensureAlone), description);
            if (exClass == IllegalArgumentException.class && defaultZone == null) {
                assertTrue(ex.getMessage().contains("ZoneId cannot be null"), "Exception message should mention null ZoneId");
            }
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("epochMillisProvider")
    void testEpochMillis(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, String expectedZdt) {
        ZonedDateTime result = DateUtilities.parseDate(dateStr, defaultZone, ensureAlone);
        assertNotNull(result, description);
        ZonedDateTime expected = ZonedDateTime.parse(expectedZdt);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("isoDateProvider")
    void testIsoDateParsing(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, String expectedZdt) {
        ZonedDateTime result = DateUtilities.parseDate(dateStr, defaultZone, ensureAlone);
        assertNotNull(result, description);
        ZonedDateTime expected = ZonedDateTime.parse(expectedZdt);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("alphaMonthProvider")
    void testAlphaMonthParsing(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, String expectedZdt) {
        ZonedDateTime result = DateUtilities.parseDate(dateStr, defaultZone, ensureAlone);
        assertNotNull(result, description);
        ZonedDateTime expected = ZonedDateTime.parse(expectedZdt);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unixDateProvider")
    void testUnixDateParsing(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, String expectedZdt) {
        ZonedDateTime result = DateUtilities.parseDate(dateStr, defaultZone, ensureAlone);
        assertNotNull(result, description);
        ZonedDateTime expected = ZonedDateTime.parse(expectedZdt);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("timeBeforeDateProvider")
    void testTimeBeforeDate(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, String expectedZdt) {
        ZonedDateTime result = DateUtilities.parseDate(dateStr, defaultZone, ensureAlone);
        assertNotNull(result, description);
        ZonedDateTime expected = ZonedDateTime.parse(expectedZdt);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("garbageDetectionProvider")
    void testGarbageDetection(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, Class<? extends Throwable> expectedException) {
        Throwable ex = assertThrows(expectedException, () -> DateUtilities.parseDate(dateStr, defaultZone, ensureAlone), description);
        assertTrue(ex.getMessage().toLowerCase().contains("garbage") || ex.getMessage().toLowerCase().contains("unable to parse"), "Exception message should indicate leftover or unparsable content");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidFormatProvider")
    void testInvalidFormat(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, Class<? extends Throwable> expectedException) {
        Throwable ex = assertThrows(expectedException, () -> DateUtilities.parseDate(dateStr, defaultZone, ensureAlone), description);
        assertTrue(ex.getMessage().toLowerCase().contains("unable to parse"), "Exception message should mention inability to parse");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyStringProvider")
    void testEmptyStringHandling(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, Object expected) {
        ZonedDateTime result = DateUtilities.parseDate(dateStr, defaultZone, ensureAlone);
        assertNull(result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericOverflowProvider")
    void testNumericOverflow(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DateUtilities.parseDate(dateStr, defaultZone, ensureAlone), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unknownMonthProvider")
    void testUnknownMonthName(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DateUtilities.parseDate(dateStr, defaultZone, ensureAlone), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidTimezoneProvider")
    void testInvalidTimezoneIdentifier(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DateUtilities.parseDate(dateStr, defaultZone, ensureAlone), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidMonthValueProvider")
    void testInvalidMonthValue(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DateUtilities.parseDate(dateStr, defaultZone, ensureAlone), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidDayValueProvider")
    void testInvalidDayValue(String description, String dateStr, ZoneId defaultZone, boolean ensureAlone, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DateUtilities.parseDate(dateStr, defaultZone, ensureAlone), description);
    }
}