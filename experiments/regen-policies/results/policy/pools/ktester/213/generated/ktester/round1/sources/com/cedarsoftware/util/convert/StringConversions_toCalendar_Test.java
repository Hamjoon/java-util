package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCalendar_Test {

    /**
     * The mock Converter is not used directly by the current tests, but it satisfies the
     *  method signature and allows future extensions without pulling in the real
     *  Converter implementation.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Minimal stub implementation of {@link Converter} used only for the
     *  “null source with non‑null converter” scenario.
     */
//     private static class MockConverter extends Converter {
        // No additional behavior required for the current test suite.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a deterministic default time‑zone for tests that rely on it.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the default time‑zone to avoid side‑effects on other tests.
        TimeZone.setDefault(null);
    }

    private static Stream<Arguments> nullSourceProvider() {
        Converter dummyConverter = Mockito.mock(Converter.class);
        return Stream.of(Arguments.of(null, null), Arguments.of(null, dummyConverter));
    }

    @Test
    void toCalendar_convertsValidZonedDateTime() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 123_000_000, ZoneOffset.UTC);
        // WHEN
        Calendar calendar = StringConversions.toCalendar(zdt, mockConverter);
        // THEN
        assertNotNull(calendar, "Calendar should not be null for a valid ZonedDateTime");
        assertEquals(zdt.toInstant().toEpochMilli(), calendar.getTimeInMillis(), "Calendar epoch milli should match the ZonedDateTime instant");
        assertEquals(TimeZone.getTimeZone(zdt.getZone()), calendar.getTimeZone(), "Calendar time‑zone should match the ZonedDateTime zone");
    }

    @Test
    void toCalendar_returnsNullWhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Calendar result = StringConversions.toCalendar(source, mockConverter);
        // THEN
        assertNull(result, "Result should be null when the source object is null");
    }

    @Test
    void toCalendar_throwsWhenYearIsLessThanTwo() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(1, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toCalendar(zdt, mockConverter), "Conversion should fail for years less than 2");
        assertTrue(ex.getMessage().contains("year less than 2"), "Exception message should mention the year limitation");
    }

    /**
     * Null source handling – both with a null converter and with a mock converter.
     */
    @ParameterizedTest(name = "{index}: from={0}, converter={1}")
    @MethodSource("nullSourceProvider")
    void toCalendar_nullSource_returnsNull(Object from, Converter converter) {
        Calendar result = StringConversions.toCalendar(from, converter);
        assertNull(result, "Expected null Calendar when source is null");
    }

    /**
     * Conversion from java.util.Date.
     */
    @Test
    void toCalendar_dateInput_convertsCorrectly() {
        // 2021‑06‑01T12:00:00Z  → epoch millis = 1622548800000
        Date date = new Date(1622548800000L);
        Calendar cal = StringConversions.toCalendar(date, mockConverter);
        assertNotNull(cal);
        assertEquals(1622548800000L, cal.getTimeInMillis(), "Calendar should contain the same epoch millis as the Date");
        // Date does not carry a zone; toCalendar should use the system default (UTC in this test)
        assertEquals(TimeZone.getDefault(), cal.getTimeZone(), "Calendar time‑zone should be the system default");
    }

    /**
     * Conversion from java.time.Instant.
     */
    @Test
    void toCalendar_instantInput_convertsCorrectly() {
        // epoch 1640995200000
        Instant instant = Instant.parse("2022-01-01T00:00:00Z");
        Calendar cal = StringConversions.toCalendar(instant, mockConverter);
        assertNotNull(cal);
        assertEquals(1640995200000L, cal.getTimeInMillis(), "Calendar epoch millis should match the Instant");
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone(), "Calendar time‑zone should be UTC for an Instant");
    }

    /**
     * Conversion from a ZonedDateTime with a specific zone.
     */
    @Test
    void toCalendar_zonedDateTimeInput_preservesZone() {
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 15, 10, 30, 0, 0, ZoneId.of("America/New_York"));
        Calendar cal = StringConversions.toCalendar(zdt, mockConverter);
        assertNotNull(cal);
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis(), "Epoch millis must match the source ZonedDateTime");
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone(), "Calendar must retain the original zone");
    }

    /**
     * Conversion from an ISO‑8601 string with a +02:00 offset.
     */
    @Test
    void toCalendar_isoStringInput_parsesAndPreservesOffset() {
        String iso = "2023-03-10T15:45:30+02:00";
        // Expected epoch: 2023‑03‑10T13:45:30Z = 1678463130000 ms
        long expectedEpoch = 1678463130000L;
        Calendar cal = StringConversions.toCalendar(iso, mockConverter);
        assertNotNull(cal);
        assertEquals(expectedEpoch, cal.getTimeInMillis(), "Calendar epoch millis should correspond to the parsed ISO string");
        // The zone should be the offset zone, which Java represents as "GMT+02:00"
        assertEquals(TimeZone.getTimeZone("GMT+02:00"), cal.getTimeZone(), "Calendar time‑zone should reflect the +02:00 offset");
    }

    /**
     * Conversion from a LocalDateTime (no explicit zone) – should use system default zone.
     */
    @Test
    void toCalendar_localDateTimeInput_usesSystemDefaultZone() {
        LocalDateTime ldt = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        // System default zone is UTC (set in @BeforeEach)
        ZoneId defaultZone = ZoneId.systemDefault();
        ZonedDateTime expectedZdt = ldt.atZone(defaultZone);
        Calendar cal = StringConversions.toCalendar(ldt, mockConverter);
        assertNotNull(cal);
        assertEquals(expectedZdt.toInstant().toEpochMilli(), cal.getTimeInMillis(), "Calendar epoch millis must match LocalDateTime interpreted in the default zone");
        assertEquals(TimeZone.getDefault(), cal.getTimeZone(), "Calendar time‑zone should be the system default");
    }

    /**
     * Malformed ISO‑8601 string should propagate DateTimeParseException.
     */
    @Test
    void toCalendar_malformedIsoString_throwsDateTimeParseException() {
        // February 30 does not exist
        String badIso = "2023-02-30T10:00:00Z";
        assertThrows(DateTimeParseException.class, () -> StringConversions.toCalendar(badIso, mockConverter), "Parsing an impossible date must throw DateTimeParseException");
    }

    /**
     * Unsupported source type should result in IllegalArgumentException.
     */
    @Test
    void toCalendar_unsupportedSource_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toCalendar(unsupported, mockConverter), "Unsupported source types must cause IllegalArgumentException");
    }

    /**
     * Year 0 should trigger IllegalArgumentException.
     */
    @Test
    void toCalendar_yearZero_throwsIllegalArgumentException() {
        ZonedDateTime zdt = ZonedDateTime.of(0, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toCalendar(zdt, mockConverter), "Year 0 is not representable by java.util.Calendar");
    }

    /**
     * Negative year should trigger IllegalArgumentException.
     */
    @Test
    void toCalendar_negativeYear_throwsIllegalArgumentException() {
        ZonedDateTime zdt = ZonedDateTime.of(-5, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toCalendar(zdt, mockConverter), "Negative years are invalid for java.util.Calendar");
    }
}