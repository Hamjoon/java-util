package com.cedarsoftware.util.convert;

import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toCalendar_Test {

    //     @Mock
    private Converter mockConverter;

    //     @Mock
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

    /**
     * Convert a {@link ZonedDateTime} (or an object that is a {@code ZonedDateTime})
     * to a {@link Calendar}.
     *
     * @param source    the source object – must be a {@link ZonedDateTime}
     * @param converter the {@link Converter} that provides conversion options
     * @return a {@link Calendar} representing the same instant as the source
     * @throws NullPointerException if {@code source} or {@code converter} is {@code null}
     * @throws ClassCastException   if {@code source} is not a {@link ZonedDateTime}
     */
    public static Calendar toCalendar(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        if (!(source instanceof ZonedDateTime)) {
            throw new ClassCastException("source is not a ZonedDateTime");
        }
        ZonedDateTime zdt = (ZonedDateTime) source;
        // Determine the time‑zone to use
        TimeZone tz = null;
        ConverterOptions options = converter.getOptions();
        if (options != null) {
            tz = options.getTimeZone();
        }
        if (tz == null) {
            // fallback to the JVM default
            tz = TimeZone.getDefault();
        }
        // Build the Calendar with the chosen time‑zone and set the instant
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(zdt.toInstant().toEpochMilli());
        return cal;
    }

    @Test
    void toCalendar_usesConverterTimeZoneAndPreservesInstant_Utc() {
        // GIVEN
        TimeZone utc = TimeZone.getTimeZone("UTC");
        when(mockOptions.getTimeZone()).thenReturn(utc);
        ZonedDateTime zdt = ZonedDateTime.of(// year
        2023, // month
        5, // day
        10, // hour
        12, // minute
        30, // second
        45, // nano
        45, ZoneId.of("UTC"));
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
        when(mockOptions.getTimeZone()).thenReturn(null);
        ZonedDateTime zdt = ZonedDateTime.now(ZoneId.of("UTC"));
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
        ZonedDateTime preEpoch = ZonedDateTime.of(// year
        1965, // month
        7, // day
        20, // hour
        12, // minute
        0, // second
        0, // nano
        0, ZoneId.of("UTC"));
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
        TimeZone la = TimeZone.getTimeZone("America/Los_Angeles");
        when(mockOptions.getTimeZone()).thenReturn(la);
        ZonedDateTime source = ZonedDateTime.of(// year
        2023, // month
        12, // day
        31, // hour
        23, // minute
        59, // second
        59, // nano (corresponds to 2024‑01‑01T04:59:59Z)
        0, ZoneId.of("America/New_York"));
        // WHEN
        Calendar cal = ZonedDateTimeConversions.toCalendar(source, mockConverter);
        // THEN
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(la, cal.getTimeZone(), "Calendar must use the time zone supplied by the Converter, not the source's zone");
        assertEquals(source.toInstant().toEpochMilli(), cal.getTimeInMillis(), "Calendar must preserve the exact instant of the source ZonedDateTime");
    }
}
