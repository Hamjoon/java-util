package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateConversions_toOffsetDateTime_Test {

    @Mock
    private Converter converter;

    @Mock
    private ConverterOptions options;

    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

    private static final ZoneId UTC = ZoneId.of("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // By default the converter returns the mocked options.
        when(converter.getOptions()).thenReturn(options);
        // The default zone is UTC – individual tests will override this as needed.
        when(options.getZoneId()).thenReturn(UTC);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interaction leakage.
        clearInvocations(converter, options);
    }

    /**
     * Supplies all test cases defined in the JSON matrix.
     *
     * @return a stream of arguments for the parameterised test.
     */
    private static Stream<Arguments> provideToOffsetDateTimeCases() {
        // Helper values used across several cases.
        Instant instant2023_03_15_12_30_45Z = Instant.parse("2023-03-15T12:30:45Z");
        // corresponds to the same instant above
        long epochMillis = 1678882245000L;
        ZoneId utc = ZoneId.of("UTC");
        ZoneId utcPlus2 = ZoneOffset.ofHours(2);
        ZoneId utcPlus5 = ZoneOffset.ofHours(5);
        ZoneId newYork = ZoneId.of("America/New_York");
        ZoneId losAngeles = ZoneId.of("America/Los_Angeles");
        // Calendar set to 2023‑03‑15T12:30:45 in Los Angeles (PST/PDT)
        Calendar laCalendar = Calendar.getInstance(TimeZone.getTimeZone(losAngeles));
        laCalendar.set(2023, Calendar.MARCH, 15, 12, 30, 45);
        laCalendar.set(Calendar.MILLISECOND, 0);
        // Ensure the Calendar is cleared of any residual fields.
        laCalendar.clear(Calendar.ZONE_OFFSET);
        laCalendar.clear(Calendar.DST_OFFSET);
        return Stream.of(/* ---------- Valid conversions with default UTC zone ---------- */
        Arguments.of(// java.util.Date
        Date.from(instant2023_03_15_12_30_45Z), utc, "2023-03-15T12:30:45Z", null, "Date → OffsetDateTime (UTC)"), Arguments.of(// java.sql.Timestamp
        Timestamp.from(instant2023_03_15_12_30_45Z), utc, "2023-03-15T12:30:45Z", null, "Timestamp → OffsetDateTime (UTC)"), Arguments.of(// Long epoch‑millis
        epochMillis, utc, "2023-03-15T12:30:45Z", null, "Long epoch‑millis → OffsetDateTime (UTC)"), Arguments.of(// ISO‑8601 with offset
        "2023-03-15T12:30:45+02:00", utc, "2023-03-15T10:30:45Z", null, "String with offset → OffsetDateTime (UTC)"), Arguments.of(// LocalDateTime
        LocalDateTime.of(2023, 3, 15, 12, 30, 45), utc, "2023-03-15T12:30:45Z", null, "LocalDateTime → OffsetDateTime (UTC)"), Arguments.of(// Instant
        instant2023_03_15_12_30_45Z, utc, "2023-03-15T12:30:45Z", null, "Instant → OffsetDateTime (UTC)"), Arguments.of(// Calendar in America/Los_Angeles
        laCalendar, utc, "2023-03-15T19:30:45Z", null, "Calendar (America/Los_Angeles) → OffsetDateTime (UTC)"), /* ---------- Converter with non‑UTC zone ---------- */
        Arguments.of(instant2023_03_15_12_30_45Z, utcPlus2, "2023-03-15T14:30:45+02:00", null, "Instant → OffsetDateTime (UTC+02:00)"), Arguments.of(epochMillis, newYork, "2023-03-15T08:30:45-04:00", null, "Long epoch‑millis → OffsetDateTime (America/New_York)"), /* ---------- String without explicit offset ---------- */
        Arguments.of("2023-03-15T12:30:45", utcPlus2, "2023-03-15T12:30:45+02:00", null, "Plain ISO‑8601 string → OffsetDateTime (UTC+02:00)"), Arguments.of("2023-03-15T12:30:45", utc, "2023-03-15T12:30:45Z", null, "Plain ISO‑8601 string → OffsetDateTime (UTC)"), /* ---------- OffsetDateTime and ZonedDateTime inputs ---------- */
        Arguments.of(OffsetDateTime.parse("2023-03-15T12:30:45+03:00"), utc, "2023-03-15T09:30:45Z", null, "OffsetDateTime (+03:00) → OffsetDateTime (UTC)"), Arguments.of(ZonedDateTime.of(2023, 3, 15, 12, 30, 45, 0, newYork), utcPlus5, "2023-03-15T21:30:45+05:00", null, "ZonedDateTime (America/New_York) → OffsetDateTime (UTC+05:00)"), /* ---------- Date‑only types (java.sql.Date, LocalDate) ---------- */
        Arguments.of(java.sql.Date.valueOf("2023-03-15"), utc, "2023-03-15T00:00:00Z", null, "java.sql.Date → OffsetDateTime (UTC)"), Arguments.of(LocalDate.of(2023, 3, 15), utc, "2023-03-15T00:00:00Z", null, "LocalDate → OffsetDateTime (UTC)"), /* ---------- Time‑only type (LocalTime) ---------- */
        Arguments.of(LocalTime.of(12, 30, 45), utc, "1970-01-01T12:30:45Z", null, "LocalTime → OffsetDateTime (UTC)"), /* ---------- Null and unsupported inputs ---------- */
        Arguments.of(null, utc, null, NullPointerException.class, "Null source object → NullPointerException"), Arguments.of(Boolean.TRUE, utc, null, IllegalArgumentException.class, "Unsupported type (Boolean) → IllegalArgumentException"), /* ---------- Invalid string formats ---------- */
        Arguments.of("2023-13-40T25:61:61", utc, null, DateTimeParseException.class, "Malformed date‑time string → DateTimeParseException"), Arguments.of("", utc, null, DateTimeParseException.class, "Empty string → DateTimeParseException"), Arguments.of("2023-03-15T12:30:45+25:00", utc, null, DateTimeParseException.class, "Invalid offset (+25:00) → DateTimeParseException"));
    }

    @Test
    void testToOffsetDateTime_FromInstant() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        OffsetDateTime expected = instant.atZone(TEST_ZONE).toOffsetDateTime();
        // WHEN
        OffsetDateTime actual = DateConversions.toOffsetDateTime(instant, converter);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void testToOffsetDateTime_FromDate() {
        // GIVEN
        Instant instant = Instant.parse("2022-06-15T08:15:30Z");
        Date date = Date.from(instant);
        OffsetDateTime expected = instant.atZone(TEST_ZONE).toOffsetDateTime();
        // WHEN
        OffsetDateTime actual = DateConversions.toOffsetDateTime(date, converter);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void testToOffsetDateTime_FromLocalDateTime() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2021, Month.DECEMBER, 31, 23, 59, 59);
        // DateConversions.toInstant will treat a LocalDateTime as being in the converter's zone.
        // Therefore the expected instant is the same LocalDateTime at the test zone.
        Instant expectedInstant = ldt.atZone(TEST_ZONE).toInstant();
        OffsetDateTime expected = expectedInstant.atZone(TEST_ZONE).toOffsetDateTime();
        // WHEN
        OffsetDateTime actual = DateConversions.toOffsetDateTime(ldt, converter);
        // THEN
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideToOffsetDateTimeCases")
    void testToOffsetDateTime_Various(Object from, ZoneId zone, String expectedIso, Class<? extends Throwable> expectedException, String description) {
        // Configure the converter to use the zone required for this case.
        when(options.getZoneId()).thenReturn(zone);
        if (expectedException != null) {
            // Expect an exception – the exact type is asserted.
            assertThrows(expectedException, () -> DateConversions.toOffsetDateTime(from, converter), description);
        } else {
            // Normal conversion – compare the resulting OffsetDateTime.
            OffsetDateTime actual = DateConversions.toOffsetDateTime(from, converter);
            OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
            assertEquals(expected, actual, description);
        }
    }
}
