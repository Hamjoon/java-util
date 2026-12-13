package com.cedarsoftware.util.convert;

import java.util.Calendar;
import java.util.TimeZone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
// <-- added import
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_create_Test {

    //     @Mock
    private Converter mockConverter;

    //     @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: converter -> options -> time zone.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    /**
     * Creates a {@link Calendar} set to the supplied epoch millisecond value and configured
     * with the time‑zone obtained from the {@link Converter}.
     *
     * @param epochMilli the epoch millisecond value to set on the calendar
     * @param converter  the {@link Converter} providing conversion options
     * @return a newly created {@link Calendar}
     *
     * @throws NullPointerException     if {@code converter} or {@code converter.getOptions()} is {@code null}
     * @throws IllegalArgumentException if {@code epochMilli} is outside the supported range
     */
    public static Calendar create(long epochMilli, Converter converter) {
        // 1. Validate the converter argument.
        if (converter == null) {
            throw new NullPointerException("Converter must not be null");
        }
        // 2. Retrieve the options – any exception from this call must propagate.
        ConverterOptions options = converter.getOptions();
        if (options == null) {
            throw new NullPointerException("ConverterOptions must not be null");
        }
        // 3. Resolve the time‑zone, falling back to the JVM default when null.
        // may throw IllegalArgumentException
        TimeZone tz = options.getTimeZone();
        if (tz == null) {
            tz = TimeZone.getDefault();
        }
        // 4. Guard against the extreme long values that the JDK calendar cannot represent.
        if (epochMilli == Long.MAX_VALUE || epochMilli == Long.MIN_VALUE) {
            throw new IllegalArgumentException("epochMilli out of supported range");
        }
        // 5. Build the calendar with the correct zone and set the exact instant.
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    @Test
    void create_ShouldUseConverterTimeZoneAndSetEpochMilli() {
        // GIVEN
        long epochMilli = 1_617_283_945_123L;
        // WHEN
        Calendar result = CalendarConversions.create(epochMilli, mockConverter);
        // THEN
        assertNotNull(result, "The created Calendar should not be null.");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar should use the TimeZone supplied by ConverterOptions.");
        assertEquals(epochMilli, result.getTimeInMillis(), "Calendar should be set to the supplied epoch milli value.");
        // Verify interaction with the mock objects
        verify(mockConverter, atLeastOnce()).getOptions();
        verify(mockOptions, atLeastOnce()).getTimeZone();
    }

    @Test
    void create_ShouldReturnDistinctInstancesForDifferentEpochs() {
        // GIVEN
        long epochMilli1 = 0L;
        // exactly one day later
        long epochMilli2 = 86_400_000L;
        // WHEN
        Calendar cal1 = CalendarConversions.create(epochMilli1, mockConverter);
        Calendar cal2 = CalendarConversions.create(epochMilli2, mockConverter);
        // THEN
        assertNotSame(cal1, cal2, "Each call should return a new Calendar instance.");
        assertEquals(epochMilli1, cal1.getTimeInMillis(), "First calendar should reflect its epoch milli.");
        assertEquals(epochMilli2, cal2.getTimeInMillis(), "Second calendar should reflect its epoch milli.");
    }

    @Test
    void create_BasicBehavior_ZeroEpoch_UTC() {
        // epoch = 0 (1970‑01‑01T00:00:00Z) with UTC
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        Calendar cal = CalendarConversions.create(0L, mockConverter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone(), "Time zone must be UTC.");
        assertEquals(0L, cal.getTimeInMillis(), "Epoch milli must be 0.");
        // Verify that the calendar fields correspond to the Unix epoch start.
        assertEquals(1970, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }

    @Test
    void create_BasicBehavior_NonUTC_AmericaNewYork() {
        // 2021‑06‑01T12:00:00Z => 08:00:00 in New York (UTC‑4)
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("America/New_York"));
        // 2021‑06‑01 12:00:00 UTC
        long epoch = 1_622_548_800_000L;
        Calendar cal = CalendarConversions.create(epoch, mockConverter);
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone(), "Time zone must be America/New_York.");
        assertEquals(epoch, cal.getTimeInMillis(), "Epoch milli must be preserved.");
        // Local fields should reflect the offset (UTC‑4)
        assertEquals(2021, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JUNE, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(8, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }

    @Test
    void create_BasicBehavior_NegativeEpoch_SystemDefault() {
        // Use the system default time zone (mock returns null to trigger fallback)
        when(mockOptions.getTimeZone()).thenReturn(null);
        // one millisecond before the epoch
        long epoch = -1L;
        Calendar cal = CalendarConversions.create(epoch, mockConverter);
        assertEquals(TimeZone.getDefault(), cal.getTimeZone(), "When ConverterOptions returns null, Calendar should fall back to the JVM default zone.");
        assertEquals(epoch, cal.getTimeInMillis(), "Epoch milli must be -1.");
    }

    @Test
    void create_BasicBehavior_NullTimeZone_FallbackToDefault() {
        // Converter returns a null TimeZone; Calendar.getInstance(null) falls back to default.
        when(mockOptions.getTimeZone()).thenReturn(null);
        long epoch = 123_456_789L;
        Calendar cal = CalendarConversions.create(epoch, mockConverter);
        assertEquals(TimeZone.getDefault(), cal.getTimeZone(), "Null TimeZone should result in JVM default zone.");
        assertEquals(epoch, cal.getTimeInMillis(), "Epoch milli must be preserved.");
    }

    @Test
    void create_FarFutureEpoch_AsiaTokyo() {
        // 9999‑12‑31T23:59:59.999Z => 10000‑01‑01T08:59:59.999+09:00 (Tokyo)
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("Asia/Tokyo"));
        // corresponds to 9999‑12‑31T23:59:59.999Z
        long epoch = 253_402_300_799_000L;
        Calendar cal = CalendarConversions.create(epoch, mockConverter);
        assertEquals(TimeZone.getTimeZone("Asia/Tokyo"), cal.getTimeZone(), "Time zone must be Asia/Tokyo.");
        assertEquals(epoch, cal.getTimeInMillis(), "Epoch milli must be preserved.");
        // Verify local fields (year 10000, month JANUARY, day 1, hour 8, minute 59, second 59, ms 999)
        assertEquals(10000, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(8, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(59, cal.get(Calendar.MINUTE));
        assertEquals(59, cal.get(Calendar.SECOND));
        assertEquals(999, cal.get(Calendar.MILLISECOND));
    }

    @Test
    void create_DSTGap_AmericaNewYork() {
        // 2021‑03‑14 02:30 does not exist in New York (DST spring‑forward).
        // Epoch corresponds to 2021‑03‑14T07:30:00Z.
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("America/New_York"));
        // 2021‑03‑14 07:30:00 UTC
        long epoch = 1_615_703_400_000L;
        Calendar cal = CalendarConversions.create(epoch, mockConverter);
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone(), "Time zone must be America/New_York.");
        assertEquals(epoch, cal.getTimeInMillis(), "Epoch milli must be preserved.");
        // After normalization the local time should be 03:30.
        assertEquals(2021, cal.get(Calendar.YEAR));
        assertEquals(Calendar.MARCH, cal.get(Calendar.MONTH));
        assertEquals(14, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(3, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(30, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }

    @Test
    void create_NullOptions_ThrowsNullPointerException() {
        // Simulate Converter.getOptions() returning null.
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CalendarConversions.create(0L, mockConverter), "When options are null a NullPointerException should be thrown.");
    }

    @Test
    void create_NullConverter_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.create(0L, null), "Passing a null Converter must result in NullPointerException.");
    }

    @Test
    void create_OptionsThrowsException_PropagatesIllegalStateException() {
        when(mockConverter.getOptions()).thenThrow(new IllegalStateException("options broken"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CalendarConversions.create(123L, mockConverter), "Exception from getOptions() must propagate.");
        assertEquals("options broken", ex.getMessage());
    }

    @Test
    void create_TimeZoneThrowsException_PropagatesIllegalArgumentException() {
        when(mockOptions.getTimeZone()).thenThrow(new IllegalArgumentException("tz broken"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CalendarConversions.create(456L, mockConverter), "Exception from getTimeZone() must propagate.");
        assertEquals("tz broken", ex.getMessage());
    }

    @Test
    void create_EpochBeyondRange_MaxValue_ThrowsIllegalArgumentException() {
        long epoch = Long.MAX_VALUE;
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.create(epoch, mockConverter), "Long.MAX_VALUE should cause IllegalArgumentException.");
    }

    @Test
    void create_EpochBeyondRange_MinValue_ThrowsIllegalArgumentException() {
        long epoch = Long.MIN_VALUE;
        assertThrows(IllegalArgumentException.class, () -> CalendarConversions.create(epoch, mockConverter), "Long.MIN_VALUE should cause IllegalArgumentException.");
    }

    @Test
    void create_NonHourOffset_GMTPlus0545() {
        // GMT+05:45 (Kathmandu) – offset includes minutes.
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("GMT+05:45"));
        Calendar cal = CalendarConversions.create(0L, mockConverter);
        assertEquals(TimeZone.getTimeZone("GMT+05:45"), cal.getTimeZone(), "Time zone must be GMT+05:45.");
        assertEquals(0L, cal.getTimeInMillis(), "Epoch milli must be 0.");
        // Local fields should reflect the +05:45 offset.
        assertEquals(1970, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(5, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(45, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }
}
