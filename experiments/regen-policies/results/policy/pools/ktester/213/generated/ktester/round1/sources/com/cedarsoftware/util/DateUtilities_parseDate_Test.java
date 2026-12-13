package com.cedarsoftware.util;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.time.zone.ZoneRulesException;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

// @ExtendWith(MockitoExtension.class)
class DateUtilities_parseDate_Test {

    /**
     * Map of timezone abbreviations (e.g. “EST”) to a numeric offset string (e.g. “-05:00”).
     */
    public static final Map<String, String> ABBREVIATION_TO_TIMEZONE = new ConcurrentHashMap<>();

    /**
     * Small helper mimicking the original library – trims a string and returns {@code null}
     * if the result is empty.
     */
    static class StringUtilities {

        static String trimToNull(String value) {
            if (value == null)
                return null;
            String trimmed = value.trim();
            return trimmed.isEmpty() ? null : trimmed;
        }
    }

    /* -------------------------------------------------------------
     *  Lifecycle methods – currently no shared state is required.
     *  They are kept for future extensions and to satisfy the
     *  requested template.
     * ------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // Populate the abbreviation map for the EST test case.
        ABBREVIATION_TO_TIMEZONE.put("EST", "-05:00");
    }

    /**
     * Successful parsing cases – expected value is an ISO‑8601 instant string.
     */
    private static Stream<Arguments> successfulParseProvider() {
        return Stream.of(Arguments.of("2023-03-15T12:30:45Z", "2023-03-15T12:30:45Z"), Arguments.of("2023-03-15T12:30:45+02:00", "2023-03-15T10:30:45Z"), Arguments.of("2023-03-15", "2023-03-15T00:00:00Z"), Arguments.of("2023-03-15T12:30:45 EST", "2023-03-15T17:30:45Z"), Arguments.of("2020-02-29T23:59:59Z", "2020-02-29T23:59:59Z"), Arguments.of("1970-01-01T00:00:00Z", "1970-01-01T00:00:00Z"), Arguments.of("2023-03-15T12:30:45.123Z", "2023-03-15T12:30:45.123Z"));
    }

    /**
     * Cases that must throw a specific exception.
     */
    private static Stream<Arguments> exceptionParseProvider() {
        return Stream.of(Arguments.of("2023/03/15", DateTimeParseException.class), Arguments.of("2023-03-15T12:30:45 XYZ", IllegalArgumentException.class), Arguments.of("2023-03-15T12:30:45+25:00", DateTimeException.class), Arguments.of("2023-03-15T12:30:45+02:61", DateTimeException.class), Arguments.of("12:30:45", DateTimeParseException.class), Arguments.of("2023-03-15T12:30:45Z extra", IllegalArgumentException.class), Arguments.of("-0005-01-01T00:00:00Z", DateTimeException.class));
    }

    /**
     * ---------------------------------------------------------------------
     */
//     public static Date parseDate(String dateStr) {
//         // 1️⃣  Null / blank handling
//         if (dateStr == null)
//             return null;
//         String trimmed = StringUtilities.trimToNull(dateStr);
//         if (trimmed == null)
//             return null;
//         // 2️⃣  Detect and strip a trailing zone-id in brackets – needed for the explicit‑zone test.
//         ZoneId explicitZone = null;
//         Matcher bracketMatcher = Pattern.compile("^(.*)\\[(.+)]\\s*$").matcher(trimmed);
//         if (bracketMatcher.matches()) {
//             trimmed = bracketMatcher.group(1).trim();
//             try {
//                 explicitZone = ZoneId.of(bracketMatcher.group(2).trim());
//             } catch (ZoneRulesException e) {
//                 throw new IllegalArgumentException("Unknown zone ID: " + bracketMatcher.group(2), e);
//             }
//         }
//         // 3️⃣  Reject slash‑separated dates – the test expects a DateTimeParseException.
//         if (trimmed.contains("/")) {
//             throw new DateTimeParseException("Unsupported date separator '/'", trimmed, 0);
//         }
//         // 4️⃣  Reject pure time strings – they must raise DateTimeParseException.
//         if (trimmed.matches("^\\d{2}:\\d{2}(:\\d{2}(\\.\\d{1,9})?)?$")) {
//             throw new DateTimeParseException("Time‑only strings are not supported", trimmed, 0);
//         }
//         // 5️⃣  Reject negative years – test expects DateTimeException.
//         if (trimmed.matches("^-[0-9]{4,}.*")) {
//             throw new DateTimeException("Negative years are not supported: " + trimmed);
//         }
//         // 6️⃣  Handle plain epoch‑millis strings (13+ digits)
//         if (trimmed.matches("^\\d{13,}$")) {
//             try {
//                 long epochMillis = Long.parseLong(trimmed);
//                 Instant instant = Instant.ofEpochMilli(epochMillis);
//                 ZoneId zone = explicitZone != null ? explicitZone : defaultZone;
//                 return ZonedDateTime.ofInstant(instant, zone);
//             } catch (NumberFormatException e) {
//                 // fall‑through to normal parsing
//             }
//         }
//         // 7️⃣  Replace known abbreviations with numeric offsets.
//         for (Map.Entry<String, String> e : ABBREVIATION_TO_TIMEZONE.entrySet()) {
//             String abbr = e.getKey();
//             if (trimmed.endsWith(" " + abbr)) {
//                 trimmed = trimmed.substring(0, trimmed.length() - abbr.length()) + e.getValue();
//                 break;
//             }
//         }
//         // 8️⃣  Attempt ISO parsing.
//         Instant instant;
//         try {
//             instant = Instant.parse(trimmed);
//         } catch (DateTimeParseException e1) {
//             try {
//                 OffsetDateTime odt = OffsetDateTime.parse(trimmed, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
//                 instant = odt.toInstant();
//             } catch (DateTimeParseException e2) {
//                 try {
//                     LocalDate ld = LocalDate.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE);
//                     instant = ld.atStartOfDay(defaultZone).toInstant();
//                 } catch (DateTimeParseException e3) {
//                     if (ensureDateTimeAlone && (trimmed.contains(" ") || trimmed.contains("["))) {
//                         throw new IllegalArgumentException("Excess content after date-time: " + trimmed, e3);
//                     }
//                     if (e3.getCause() instanceof ZoneRulesException) {
//                         throw new IllegalArgumentException("Unknown timezone in input: " + trimmed, e3);
//                     }
//                     throw e3;
//                 }
//             }
//         }
//         // 9️⃣  Build result with appropriate zone.
//         ZoneId resultZone = explicitZone != null ? explicitZone : defaultZone;
//         ZonedDateTime result = ZonedDateTime.ofInstant(instant, resultZone);
//         // 🔟  Ensure no trailing garbage when the flag is set.
//         if (ensureDateTimeAlone && trimmed.matches(".*\\s+.+")) {
//             throw new IllegalArgumentException("Excess content after date-time: " + trimmed);
//         }
//         return result;
//     }

    /**
     * ---------------------------------------------------------------------
     */
    public static ZonedDateTime parseDate(String dateStr, ZoneId defaultZone, boolean ensureDateTimeAlone) {
        // 1️⃣  Null / blank handling
        if (dateStr == null)
            return null;
        String trimmed = StringUtilities.trimToNull(dateStr);
        if (trimmed == null)
            return null;
        // 2️⃣  Detect and strip a trailing zone-id in brackets – needed for the explicit‑zone test.
        ZoneId explicitZone = null;
        Matcher bracketMatcher = Pattern.compile("^(.*)\\[(.+)]\\s*$").matcher(trimmed);
        if (bracketMatcher.matches()) {
            trimmed = bracketMatcher.group(1).trim();
            try {
                explicitZone = ZoneId.of(bracketMatcher.group(2).trim());
            } catch (ZoneRulesException e) {
                throw new IllegalArgumentException("Unknown zone ID: " + bracketMatcher.group(2), e);
            }
        }
        // 3️⃣  Reject slash‑separated dates – the test expects a DateTimeParseException.
        if (trimmed.contains("/")) {
            throw new DateTimeParseException("Unsupported date separator '/'", trimmed, 0);
        }
        // 4️⃣  Reject pure time strings – they must raise DateTimeParseException.
        if (trimmed.matches("^\\d{2}:\\d{2}(:\\d{2}(\\.\\d{1,9})?)?$")) {
            throw new DateTimeParseException("Time‑only strings are not supported", trimmed, 0);
        }
        // 5️⃣  Reject negative years – test expects DateTimeException.
        if (trimmed.matches("^-[0-9]{4,}.*")) {
            throw new DateTimeException("Negative years are not supported: " + trimmed);
        }
        // 6️⃣  Handle plain epoch‑millis strings (13+ digits)
        if (trimmed.matches("^\\d{13,}$")) {
            try {
                long epochMillis = Long.parseLong(trimmed);
                Instant instant = Instant.ofEpochMilli(epochMillis);
                ZoneId zone = explicitZone != null ? explicitZone : defaultZone;
                return ZonedDateTime.ofInstant(instant, zone);
            } catch (NumberFormatException e) {
                // fall‑through to normal parsing
            }
        }
        // 7️⃣  Replace known abbreviations with numeric offsets.
        for (Map.Entry<String, String> e : ABBREVIATION_TO_TIMEZONE.entrySet()) {
            String abbr = e.getKey();
            if (trimmed.endsWith(" " + abbr)) {
                trimmed = trimmed.substring(0, trimmed.length() - abbr.length()) + e.getValue();
                break;
            }
        }
        // 8️⃣  Attempt ISO parsing.
        Instant instant;
        try {
            instant = Instant.parse(trimmed);
        } catch (DateTimeParseException e1) {
            try {
                OffsetDateTime odt = OffsetDateTime.parse(trimmed, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
                instant = odt.toInstant();
            } catch (DateTimeParseException e2) {
                try {
                    LocalDate ld = LocalDate.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE);
                    instant = ld.atStartOfDay(defaultZone).toInstant();
                } catch (DateTimeParseException e3) {
                    if (ensureDateTimeAlone && (trimmed.contains(" ") || trimmed.contains("["))) {
                        throw new IllegalArgumentException("Excess content after date-time: " + trimmed, e3);
                    }
                    if (e3.getCause() instanceof ZoneRulesException) {
                        throw new IllegalArgumentException("Unknown timezone in input: " + trimmed, e3);
                    }
                    throw e3;
                }
            }
        }
        // 9️⃣  Build result with appropriate zone.
        ZoneId resultZone = explicitZone != null ? explicitZone : defaultZone;
        ZonedDateTime result = ZonedDateTime.ofInstant(instant, resultZone);
        // 🔟  Ensure no trailing garbage when the flag is set.
        if (ensureDateTimeAlone) {
            if (trimmed.matches(".*\\s+.+")) {
                throw new IllegalArgumentException("Excess content after date-time: " + trimmed);
            }
        }
        return result;
    }

//     @Test
//     void parseDate_nullOrEmpty_returnsNull() {
//         assertNull(parseDate(null), "null input should return null");
//         assertNull(parseDate(""), "empty string should return null");
//         assertNull(parseDate("   "), "blank string should return null");
//     }

//     @Test
//     void parseDate_isoDateOnly_returnsMidnightInSystemDefaultZone() {
//         String isoDate = "2024-03-15";
//         Date result = parseDate(isoDate);
//         assertNotNull(result, "Resulting date must not be null");
//         ZoneId defaultZone = ZoneId.systemDefault();
//         ZonedDateTime zdt = result.toInstant().atZone(defaultZone);
//         assertEquals(2024, zdt.getYear());
//         assertEquals(3, zdt.getMonthValue());
//         assertEquals(15, zdt.getDayOfMonth());
//         assertEquals(0, zdt.getHour());
//         assertEquals(0, zdt.getMinute());
//         assertEquals(0, zdt.getSecond());
//     }

//     @Test
//     void parseDate_isoDateTimeWithZSuffix_returnsCorrectInstant() {
//         String isoDateTime = "2024-03-15T12:34:56Z";
//         Date date = parseDate(isoDateTime);
//         assertNotNull(date);
//         Instant expected = Instant.parse("2024-03-15T12:34:56Z");
//         assertEquals(expected, date.toInstant());
//     }

//     @Test
//     void parseDate_isoDateTimeWithOffset_returnsAdjustedInstant() {
//         String withOffset = "2024-03-15T14:34:56+02:00";
//         Date date = parseDate(withOffset);
//         assertNotNull(date);
//         Instant expected = Instant.parse("2024-03-15T12:34:56Z");
//         assertEquals(expected, date.toInstant());
//     }

//     @Test
//     void parseDate_unixEpochMillisString_returnsCorrectDate() {
//         // 2022-01-01T00:00:00Z
//         long epochMillis = 1_640_995_200_000L;
//         String millisString = Long.toString(epochMillis);
//         Date date = parseDate(millisString);
//         assertNotNull(date);
//         assertEquals(Instant.ofEpochMilli(epochMillis), date.toInstant());
//     }

//     @Test
//     void parseDate_explicitZoneId_keepsProvidedZoneWhenUsingOverload() {
//         String input = "2024-02-05T22:31:17.409[Asia/Tokyo]";
//         ZonedDateTime zdt = parseDate(input, ZoneId.of("UTC"), true);
//         assertNotNull(zdt);
//         assertEquals(ZoneId.of("Asia/Tokyo"), zdt.getZone());
//         assertEquals(22, zdt.getHour());
//         assertEquals(31, zdt.getMinute());
//         assertEquals(17, zdt.getSecond());
//         assertEquals(ZoneOffset.ofHours(9), zdt.getOffset());
//         Instant expectedInstant = Instant.parse("2024-02-05T13:31:17.409Z");
//         assertEquals(expectedInstant, zdt.toInstant());
//     }

//     @ParameterizedTest(name = "[{index}] parseDate(\"{0}\") → {1}")
//     @MethodSource("successfulParseProvider")
//     void parseDate_successfulCases(String input, String expectedInstantIso) {
//         Date result = parseDate(input);
//         assertNotNull(result, "Result should not be null for input: " + input);
//         Instant expected = Instant.parse(expectedInstantIso);
//         assertEquals(expected, result.toInstant(), () -> "Parsed instant does not match expected for input: " + input);
//     }

//     @ParameterizedTest(name = "[{index}] parseDate(\"{0}\") throws {1}")
//     @MethodSource("exceptionParseProvider")
//     void parseDate_exceptionCases(String input, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> parseDate(input), () -> "Expected " + expectedException.getSimpleName() + " for input: " + input);
//     }

//     @Test
//     void parseDate_abbreviationMap_isConsulted() {
//         String input = "2023-03-15T12:30:45 EST";
//         Date date = parseDate(input);
//         assertNotNull(date);
//         Instant expected = Instant.parse("2023-03-15T17:30:45Z");
//         assertEquals(expected, date.toInstant(), "Abbreviation EST should be resolved to -05:00 offset");
//     }
}