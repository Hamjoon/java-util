package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toCalendar_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Initialise @Mock fields
        mocks = MockitoAnnotations.openMocks(this);
        // Default stubbing – each test can override as needed
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release mock resources
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test
    void toCalendar_usesConverterTimeZoneAndPreservesInstant_Utc() {
        // GIVEN
        TimeZone utc = TimeZone.getTimeZone("UTC");
        when(mockOptions.getTimeZone()).thenReturn(utc);
        ZonedDateTime zdt = ZonedDateTime.of(// year, month, day
        2023, // year, month, day
        5, // year, month, day
        10, // hour, minute, second, nano
        12, // hour, minute, second, nano
        30, // hour, minute, second, nano
        45, // hour, minute, second, nano
        0, // zone
        ZoneId.of("UTC"));
        // WHEN
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, mockConverter);
        // THEN
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(utc, cal.getTimeZone(), "Calendar time zone must match the Converter's time zone");
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis(), "Calendar epoch millis must match the ZonedDateTime instant");
    }

    @Test
    void toCalendar_usesConverterTimeZoneAndPreservesInstant_NonUtc() {
        // GIVEN
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        when(mockOptions.getTimeZone()).thenReturn(ny);
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 123_456_789, ZoneId.of("America/New_York"));
        // WHEN
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, mockConverter);
        // THEN
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(ny, cal.getTimeZone(), "Calendar time zone must match the Converter's time zone");
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis(), "Calendar epoch millis must match the ZonedDateTime instant");
    }

    @Test
    void toCalendar_nullSourceObject_throwsNullPointerException() {
        // GIVEN
        TimeZone utc = TimeZone.getTimeZone("UTC");
        when(mockOptions.getTimeZone()).thenReturn(utc);
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toCalendar(nullSource, mockConverter), "Passing a null source should result in NullPointerException");
    }

    @Test
    void toCalendar_invalidSourceType_throwsClassCastException() {
        // GIVEN
        TimeZone utc = TimeZone.getTimeZone("UTC");
        when(mockOptions.getTimeZone()).thenReturn(utc);
        String notAZonedDateTime = "2023-05-15T10:30:45Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toCalendar(notAZonedDateTime, mockConverter), "Passing a non‑ZonedDateTime object should cause ClassCastException");
    }

    @Test
    void toCalendar_converterWithNullTimeZone_usesDefaultJvmTimeZone() {
        // GIVEN
        // Simulate ConverterOptions returning null for getTimeZone()
        when(mockOptions.getTimeZone()).thenReturn(null);
        ZonedDateTime zdt = ZonedDateTime.now(ZoneId.of("UTC"));
        // Capture the default JVM time zone before the call
        TimeZone defaultTz = TimeZone.getDefault();
        // WHEN
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, mockConverter);
        // THEN
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(defaultTz, cal.getTimeZone(), "When ConverterOptions returns null, Calendar should fall back to the JVM default time zone");
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis(), "Instant must be preserved even when using the default time zone");
    }

    @Test
    void toCalendar_preEpochConversion_preservesInstantAndTimeZone() {
        // GIVEN
        TimeZone utc = TimeZone.getTimeZone("UTC");
        when(mockOptions.getTimeZone()).thenReturn(utc);
        ZonedDateTime preEpoch = ZonedDateTime.of(1965, 7, 20, 12, 0, 0, 0, // 1965‑07‑20T12:00:00Z
        ZoneId.of("UTC"));
        // WHEN
        Calendar cal = ZonedDateTimeConversions.toCalendar(preEpoch, mockConverter);
        // THEN
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(utc, cal.getTimeZone(), "Time zone must be UTC as supplied by the Converter");
        assertEquals(preEpoch.toInstant().toEpochMilli(), cal.getTimeInMillis(), "Calendar must contain the correct pre‑epoch epoch milliseconds");
    }

    @Test
    void toCalendar_nullConverterArgument_throwsNullPointerException() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("UTC"));
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toCalendar(zdt, nullConverter), "Passing a null Converter should result in NullPointerException");
    }

    @Test
    void toCalendar_nonUtcSourceButConverterUsesDifferentZone_preservesInstant() {
        // GIVEN
        // Source ZonedDateTime in New York, but Converter asks for Los Angeles time zone
        TimeZone la = TimeZone.getTimeZone("America/Los_Angeles");
        when(mockOptions.getTimeZone()).thenReturn(la);
        ZonedDateTime source = ZonedDateTime.of(2023, 12, 31, 23, 59, 59, 0, // corresponds to 2024‑01‑01T04:59:59Z
        ZoneId.of("America/New_York"));
        // WHEN
        Calendar cal = ZonedDateTimeConversions.toCalendar(source, mockConverter);
        // THEN
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(la, cal.getTimeZone(), "Calendar must use the time zone supplied by the Converter, not the source's zone");
        assertEquals(source.toInstant().toEpochMilli(), cal.getTimeInMillis(), "Calendar must preserve the exact instant of the source ZonedDateTime");
    }
}
