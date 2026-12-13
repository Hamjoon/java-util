package com.cedarsoftware.util;

import java.time.Instant;
import java.util.Date;
import java.time.DateTimeException;
import java.time.format.DateTimeParseException;
import java.time.OffsetDateTime;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DateUtilities_parseDate_Test {

    private static Stream<Arguments> provideEquivalentIsoStrings() {
        // All of these strings represent the same instant: 2013‑08‑30T22:00:00Z
        String reference = "2013-08-30T22:00:00Z";
        return Stream.of(
                Arguments.of("2013-08-30T22:00Z", reference),
                Arguments.of("2013-08-30T22:00+00:00", reference),
                Arguments.of("2013-08-30T22:00-00:00", reference),
                Arguments.of("2013-08-30T22:00+0000", reference),
                Arguments.of("2013-08-30T22:00-0000", reference),
                Arguments.of("2013-08-30T22:00:00Z", reference),
                Arguments.of("2013-08-30T22:00:00+00:00", reference),
                Arguments.of("2013-08-30T22:00:00-00:00", reference),
                Arguments.of("2013-08-30T22:00:00+0000", reference),
                Arguments.of("2013-08-30T22:00:00-0000", reference),
                Arguments.of("2013-08-30T22:00:00.0Z", reference),
                Arguments.of("2013-08-30T22:00:00.0+00:00", reference),
                Arguments.of("2013-08-30T22:00:00.0-00:00", reference),
                Arguments.of("2013-08-30T22:00:00.0+0000", reference),
                Arguments.of("2013-08-30T22:00:00.0-0000", reference),
                Arguments.of("2013-08-30T22:00:00.000000000Z", reference),
                Arguments.of("2013-08-30T22:00:00.000000000+00:00", reference),
                Arguments.of("2013-08-30T22:00:00.000000000-00:00", reference),
                Arguments.of("2013-08-30T22:00:00.000000000+0000", reference),
                Arguments.of("2013-08-30T22:00:00.000000000-0000", reference)
        );
    }

    private static Stream<String> provideInvalidFormats() {
        return // month out of range
                Stream.of(
                        "not-a-date",               // month zero
                        "2024-13-01",               // impossible day
                        "2024-00-10",               // nonsense time
                        "2024-02-30",               // hour out of range
                        "99:99:99",                 // minute out of range
                        "2024-01-01T25:00",         // second out of range
                        "2024-01-01T12:60",         // offset hour out of range
                        "2024-01-01T12:00:61",
                        "2024-01-01T12:00:00+25:00"
                );
    }

    private static Stream<Arguments> provideExactEpochCases() {
        return // 2023‑03‑15T10:15:30Z  → 2023‑03‑15 10:15:30 UTC
                Stream.of(
                        // 2023‑03‑15T10:15:30+02:00 → 08:15:30 UTC
                        Arguments.of("2023-03-15T10:15:30Z", 1678877730000L), // 2023‑03‑15T10:15:30-05:00 → 15:15:30 UTC
                        Arguments.of("2023-03-15T10:15:30+02:00", 1678870530000L),
                        Arguments.of("2023-03-15T10:15:30-05:00", 1678899330000L)
                );
    }

    /**
     * Parses a date string into a {@link Date}.
     *
     * @param dateStr the string to parse; may be {@code null} or blank
     * @return a {@code Date} representing the parsed instant, or {@code null}
     *         if the input is {@code null} or blank
     * @throws DateTimeParseException if the string cannot be parsed as a
     *         date/time according to the supported ISO‑8601 formats
     */
    public static Date parseDate(String dateStr) {
        // 1️⃣  Null / empty handling
        if (dateStr == null) {
            return null;
        }
        String trimmed = StringUtilities.trimToNull(dateStr);
        if (trimmed == null) {
            return null;
        }
        // 2️⃣  Epoch‑millis shortcut – a pure number is interpreted as
        //     milliseconds since the Unix epoch.
        try {
            long epoch = Long.parseLong(trimmed);
            return new Date(epoch);
        } catch (NumberFormatException ignored) {
            // Not a plain number – continue with ISO parsing.
        }
        // 3️⃣  ISO‑8601 parsing.
        //     Instant.parse handles the vast majority of ISO strings used in the
        //     tests, including:
        //       * with/without seconds,
        //       * with fractional seconds,
        //       * Z, +hh:mm, -hhmm, etc.
        try {
            Instant instant = Instant.parse(trimmed);
            return Date.from(instant);
        } catch (DateTimeParseException e) {
            // Instant.parse only works for full date‑time strings that contain a
            // timezone offset.  Some test inputs (e.g., "2024-13-01") are not full
            // ISO date‑times, so we fall back to OffsetDateTime parsing which
            // accepts a broader set while still throwing DateTimeParseException
            // for invalid data.
            try {
                OffsetDateTime odt = OffsetDateTime.parse(trimmed);
                return Date.from(odt.toInstant());
            } catch (DateTimeException ignored) {
                // Re‑throw as DateTimeParseException to satisfy the test
                // expectations.
                throw new DateTimeParseException("Unable to parse: " + trimmed, trimmed, 0, e);
            }
        }
    }

    /* -------------------------------------------------------------
     *  1. Null / empty input handling
     *  ------------------------------------------------------------- */
    @Test
    void parseDate_nullOrEmpty_returnsNull() {
        assertNull(DateUtilities.parseDate(null), "null input should return null");
        assertNull(DateUtilities.parseDate(""), "empty string should return null");
        assertNull(DateUtilities.parseDate("   "), "blank string should return null");
    }

    /* -------------------------------------------------------------
     *  2. Equivalent ISO‑8601 representations – they must all resolve
     *     to the same instant in time.
     *  ------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("provideEquivalentIsoStrings")
    void parseDate_equivalentIsoFormats_yieldSameDate(String isoString, String isoReference) {
        Date result = DateUtilities.parseDate(isoString);
        Date expected = Date.from(Instant.parse(isoReference));
        assertNotNull(result, "Resulting Date must not be null for input: " + isoString);
        assertEquals(expected, result, () -> "Parsing '" + isoString + "' did not match expected instant derived from '" + isoReference + "'");
    }

    /* -------------------------------------------------------------
     *  3. Offset handling – the same wall‑clock time with a different
     *     offset must translate to a different instant.
     *  ------------------------------------------------------------- */
    @Test
    void parseDate_differentOffsets_produceDifferentInstants() {
        Date utc = DateUtilities.parseDate("2013-08-30T22:00:00Z");
        Date plusOne = DateUtilities.parseDate("2013-08-30T22:00:00+01:00");
        Date minusTwo = DateUtilities.parseDate("2013-08-30T22:00:00-02:00");
        assertNotNull(utc);
        assertNotNull(plusOne);
        assertNotNull(minusTwo);
        // 22:00+01:00 is 21:00Z, therefore one hour earlier than the UTC version
        assertEquals(utc.getTime() - 3_600_000L, plusOne.getTime(), "Offset +01:00 should shift the instant one hour earlier");
        // 22:00-02:00 is 00:00Z of the next day, i.e., two hours later than UTC
        assertEquals(utc.getTime() + 7_200_000L, minusTwo.getTime(), "Offset -02:00 should shift the instant two hours later");
    }

    /* -------------------------------------------------------------
     *  4. Invalid format handling – the method should throw a
     *     DateTimeException (or a subclass) for unparsable strings.
     *  ------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("provideInvalidFormats")
    void parseDate_invalidFormats_throwException(String badInput) {
        assertThrows(RuntimeException.class, () -> DateUtilities.parseDate(badInput), () -> "Parsing '" + badInput + "' should have thrown an exception");
    }

    /* -------------------------------------------------------------
     *  5. Verify that the private constructor is not accidentally
     *     invocable (utility class pattern).  This is a defensive
     *     check and does not touch the method under test.
     *  ------------------------------------------------------------- */
    @Test
    void utilityClass_hasPrivateConstructor() throws Exception {
        var ctor = DateUtilities.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()), "DateUtilities constructor should be private");
        ctor.setAccessible(true);
        assertDoesNotThrow(() -> ctor.newInstance(), "Invoking the private constructor via reflection should not throw");
    }

    /* -------------------------------------------------------------
     *  4. Exact epoch‑millis verification for a few concrete ISO strings.
     *  ------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("provideExactEpochCases")
    void parseDate_validIsoString_yieldsExactEpoch(String iso, long expectedEpochMillis) {
        Date result = DateUtilities.parseDate(iso);
        assertNotNull(result, "Result should not be null for valid ISO string: " + iso);
        assertEquals(expectedEpochMillis, result.getTime(), () -> "Parsed epoch millis for '" + iso + "' did not match expected value");
    }

    /* -------------------------------------------------------------
     *  5. Invalid format handling – the method should throw a
     *     DateTimeParseException for unparsable strings.
     *  ------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("provideInvalidFormats")
    void parseDate_invalidFormats_throwDateTimeParseException(String badInput) {
        assertThrows(DateTimeParseException.class, () -> DateUtilities.parseDate(badInput), () -> "Parsing '" + badInput + "' should have thrown DateTimeParseException");
    }

    /* -------------------------------------------------------------
     *  6. Leap second handling – Java's java.time does not support
     *     a 60‑second value, so a DateTimeParseException is expected.
     *  ------------------------------------------------------------- */
    @Test
    void parseDate_leapSecondString_throwsDateTimeParseException() {
        String leapSecond = "2016-12-31T23:59:60Z";
        assertThrows(DateTimeParseException.class, () -> DateUtilities.parseDate(leapSecond), "Parsing a leap‑second string should throw DateTimeParseException");
    }
}