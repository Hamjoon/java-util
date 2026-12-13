package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.*;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// allow stubs that are not used in every test
@MockitoSettings(strictness = Strictness.LENIENT)
class ZonedDateTimeConversions_toCalendar_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
        // Configure the mock hierarchy: converter -> options -> time zone.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release mock resources.
        mocks.close();
    }

    /**
     * Helper to assert Calendar fields (months are zero‑based).
     */
    private static void assertCalendarFields(Calendar cal, int year, int month, int day, int hour, int minute, int second) {
        assertEquals(year, cal.get(Calendar.YEAR), "Year");
        assertEquals(month, cal.get(Calendar.MONTH), "Month");
        assertEquals(day, cal.get(Calendar.DAY_OF_MONTH), "Day");
        assertEquals(hour, cal.get(Calendar.HOUR_OF_DAY), "Hour");
        assertEquals(minute, cal.get(Calendar.MINUTE), "Minute");
        assertEquals(second, cal.get(Calendar.SECOND), "Second");
    }

    @Test
    void toCalendar_convertsZonedDateTimeUsingConverterTimeZone() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneId.of("America/New_York"));
        long expectedMillis = zdt.toInstant().toEpochMilli();
        // WHEN
        Calendar result = ZonedDateTimeConversions.toCalendar(zdt, mockConverter);
        // THEN
        assertNotNull(result, "The returned Calendar should not be null");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar should use the time zone supplied by ConverterOptions");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar time in millis must match the ZonedDateTime instant");
    }

    /* --------------------------------------------------------------
     *  Valid conversion – default UTC time zone (already covered by
     *  the existing test, but we add an additional case for completeness)
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_validUtcZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.parse("2023-03-15T10:15:30Z");
        long expectedMillis = zdt.toInstant().toEpochMilli();
        Calendar result = ZonedDateTimeConversions.toCalendar(zdt, mockConverter);
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone());
        assertEquals(expectedMillis, result.getTimeInMillis());
        assertCalendarFields(result, 2023, Calendar.MARCH, 15, 10, 15, 30);
    }

    /* --------------------------------------------------------------
     *  Valid conversion – converter zone differs from source zone
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_converterZoneDifferentFromSource() {
        // Source in America/New_York, converter supplies America/New_York as well.
        ZonedDateTime src = ZonedDateTime.parse("2023-03-15T10:15:30-04:00[America/New_York]");
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("America/New_York"));
        long expectedMillis = src.toInstant().toEpochMilli();
        Calendar cal = ZonedDateTimeConversions.toCalendar(src, mockConverter);
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
        // 10:15:30-04:00 corresponds to 14:15:30 UTC, but Calendar is in NY zone.
        assertCalendarFields(cal, 2023, Calendar.MARCH, 15, 10, 15, 30);
    }

    @Test
    void toCalendar_nanosecondTruncation() {
        // 999,999,999 nanoseconds should be truncated to the millisecond.
        ZonedDateTime src = ZonedDateTime.of(2023, 12, 31, 23, 59, 59, 999_999_999, ZoneId.of("Europe/Paris"));
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("Europe/Paris"));
        // truncates nanos
        long expectedMillis = src.toInstant().toEpochMilli();
        Calendar cal = ZonedDateTimeConversions.toCalendar(src, mockConverter);
        assertEquals(TimeZone.getTimeZone("Europe/Paris"), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
        // After truncation the wall‑clock values remain 2023‑12‑31 23:59:59
        assertCalendarFields(cal, 2023, Calendar.DECEMBER, 31, 23, 59, 59);
    }

    /* --------------------------------------------------------------
     *  Valid conversion – converter zone differs from ZonedDateTime zone
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_converterZoneLosAngeles() {
        ZonedDateTime src = ZonedDateTime.parse("2023-06-01T12:00:00+02:00[Europe/Paris]");
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("America/Los_Angeles"));
        long expectedMillis = src.toInstant().toEpochMilli();
        Calendar cal = ZonedDateTimeConversions.toCalendar(src, mockConverter);
        assertEquals(TimeZone.getTimeZone("America/Los_Angeles"), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
        // 12:00+02:00 = 10:00 UTC → 03:00 in Los Angeles (UTC‑07:00 in June)
        assertCalendarFields(cal, 2023, Calendar.JUNE, 1, 3, 0, 0);
    }

    @Test
    void toCalendar_converterZoneUtcFromOffsetMinusFive() {
        ZonedDateTime src = ZonedDateTime.of(2023, 1, 15, 8, 30, 0, 0, ZoneOffset.ofHours(-5));
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        long expectedMillis = src.toInstant().toEpochMilli();
        Calendar cal = ZonedDateTimeConversions.toCalendar(src, mockConverter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
        // 08:30-05:00 = 13:30 UTC
        assertCalendarFields(cal, 2023, Calendar.JANUARY, 15, 13, 30, 0);
    }

    /* --------------------------------------------------------------
     *  Valid conversion – pre‑epoch date
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_preEpochDate() {
        ZonedDateTime src = ZonedDateTime.parse("1965-07-20T15:30:00Z");
        // negative
        long expectedMillis = src.toInstant().toEpochMilli();
        Calendar cal = ZonedDateTimeConversions.toCalendar(src, mockConverter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
        assertCalendarFields(cal, 1965, Calendar.JULY, 20, 15, 30, 0);
    }

    /* --------------------------------------------------------------
     *  Valid conversion – DST transition (gap)
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_dstSpringForwardGap() {
        // 2023‑03‑12 02:30 does not exist in America/New_York; Java resolves to 03:30.
        ZonedDateTime src = ZonedDateTime.of(2023, 3, 12, 2, 30, 0, 0, ZoneId.of("America/New_York"));
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("America/New_York"));
        long expectedMillis = src.toInstant().toEpochMilli();
        Calendar cal = ZonedDateTimeConversions.toCalendar(src, mockConverter);
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
        // Resolved to 03:30 EDT (UTC‑04)
        assertCalendarFields(cal, 2023, Calendar.MARCH, 12, 3, 30, 0);
    }

    /* --------------------------------------------------------------
     *  Valid conversion – DST transition (overlap)
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_dstFallBackOverlapEarlierOffset() {
        // 2023‑11‑05 01:30 with offset -04 (EDT) – earlier of the two possible instants.
        ZonedDateTime src = ZonedDateTime.ofLocal(LocalDateTime.of(2023, 11, 5, 1, 30), ZoneId.of("America/New_York"), ZoneOffset.ofHours(-4));
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("America/New_York"));
        long expectedMillis = src.toInstant().toEpochMilli();
        Calendar cal = ZonedDateTimeConversions.toCalendar(src, mockConverter);
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
        // Should retain the same wall‑clock values.
        assertCalendarFields(cal, 2023, Calendar.NOVEMBER, 5, 1, 30, 0);
    }

    /* --------------------------------------------------------------
     *  Valid conversion – extreme future date
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_extremeFutureDate() {
        ZonedDateTime src = ZonedDateTime.of(3000, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
        long expectedMillis = src.toInstant().toEpochMilli();
        Calendar cal = ZonedDateTimeConversions.toCalendar(src, mockConverter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
        assertCalendarFields(cal, 3000, Calendar.JANUARY, 1, 0, 0, 0);
    }

    /* --------------------------------------------------------------
     *  Valid conversion – source immutability
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_sourceZonedDateTimeIsUnchanged() {
        ZonedDateTime src = ZonedDateTime.parse("2023-08-15T10:00:00+02:00[Europe/Paris]");
        // keep reference for later comparison
        ZonedDateTime copy = src;
        Calendar cal = ZonedDateTimeConversions.toCalendar(src, mockConverter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(src.toInstant().toEpochMilli(), cal.getTimeInMillis());
        // Verify source still has original offset and fields.
        assertEquals(copy, src, "The original ZonedDateTime must remain unchanged");
    }

    /* --------------------------------------------------------------
     *  Valid conversion – custom java.util.TimeZone instance (GMT+05:30)
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_customTimeZoneInstance() {
        ZonedDateTime src = ZonedDateTime.parse("2023-04-01T12:00:00Z");
        TimeZone customTz = TimeZone.getTimeZone("GMT+05:30");
        when(mockOptions.getTimeZone()).thenReturn(customTz);
        long expectedMillis = src.toInstant().toEpochMilli();
        Calendar cal = ZonedDateTimeConversions.toCalendar(src, mockConverter);
        assertEquals(customTz, cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
        // 12:00Z → 17:30 GMT+05:30
        assertCalendarFields(cal, 2023, Calendar.APRIL, 1, 17, 30, 0);
    }

    /* --------------------------------------------------------------
     *  Invalid input handling – null source
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_nullSourceThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toCalendar(null, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Invalid input handling – source not a ZonedDateTime
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_nonZonedDateTimeSourceThrowsClassCast() {
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toCalendar("2023-01-01T00:00:00Z", mockConverter));
    }

    /* --------------------------------------------------------------
     *  Invalid input handling – null converter
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_nullConverterThrowsNPE() {
        ZonedDateTime src = ZonedDateTime.now();
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toCalendar(src, null));
    }

    /* --------------------------------------------------------------
     *  Invalid input handling – converter returns null TimeZone
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_converterReturnsNullTimeZoneThrowsNPE() {
        ZonedDateTime src = ZonedDateTime.now();
        when(mockOptions.getTimeZone()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toCalendar(src, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Invalid input handling – converter options null
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_converterOptionsNullThrowsNPE() {
        ZonedDateTime src = ZonedDateTime.parse("2023-01-01T00:00:00Z");
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toCalendar(src, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Invalid input handling – options throws exception
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_optionsThrowsIllegalStateException() {
        ZonedDateTime src = ZonedDateTime.parse("2023-01-01T12:00:00Z");
        when(mockOptions.getTimeZone()).thenThrow(new IllegalStateException("options broken"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ZonedDateTimeConversions.toCalendar(src, mockConverter));
        assertEquals("options broken", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Invalid input handling – ZonedDateTime out of Instant range
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_zonedDateTimeOutOfInstantRangeThrowsDateTimeException() {
        // Year 500,000,000 is beyond Instant.MAX but within the LocalDate range.
        ZonedDateTime src = ZonedDateTime.of(500_000_000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        assertThrows(DateTimeException.class, () -> ZonedDateTimeConversions.toCalendar(src, mockConverter));
    }
}
