package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toCalendar_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock converter to return a controllable options object
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test
        reset(mockConverter, mockOptions);
    }

    /**
     * Supplies a stream of arguments for the parameterized test above.
     */
    private static Stream<Arguments> timestampAndZoneProvider() {
        return Stream.of(arguments(0L, "UTC"), arguments(1_600_000_000_000L, "America/New_York"), arguments(-1_000L, "GMT+05:30"), // large value wrapped to a day
        arguments(9_223_372_036_854_775_807L % 86_400_000L, "Pacific/Kiritimati"));
    }

    @Test
    void toCalendar_returnsCalendarWithSameInstantAndConfiguredTimeZone() {
        // given
        // known epoch millis
        Timestamp ts = new Timestamp(123_456_789L);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        when(mockOptions.getTimeZone()).thenReturn(utc);
        // when
        Calendar cal = TimestampConversions.toCalendar(ts, mockConverter);
        // then
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(ts.getTime(), cal.getTimeInMillis(), "Calendar should represent the same instant as the Timestamp");
        assertEquals(utc, cal.getTimeZone(), "Calendar should use the TimeZone supplied by ConverterOptions");
        verify(mockConverter, times(1)).getOptions();
    }

    @Test
    void toCalendar_respectsNonDefaultTimeZone() {
        // given
        // epoch start
        Timestamp ts = new Timestamp(0L);
        TimeZone gmtPlus2 = TimeZone.getTimeZone("GMT+02:00");
        when(mockOptions.getTimeZone()).thenReturn(gmtPlus2);
        // when
        Calendar cal = TimestampConversions.toCalendar(ts, mockConverter);
        // then
        assertEquals(gmtPlus2, cal.getTimeZone(), "Calendar must use the TimeZone provided by options");
        assertEquals(ts.getTime(), cal.getTimeInMillis(), "The instant (millis) must still match the original timestamp");
        verify(mockConverter, times(1)).getOptions();
    }

    @Test
    void toCalendar_nullSource_throwsNullPointerException() {
        // given
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getDefault());
        // when / then
        assertThrows(NullPointerException.class, () -> TimestampConversions.toCalendar(null, mockConverter), "Passing a null source should result in NullPointerException");
        verify(mockConverter, times(1)).getOptions();
    }

    /**
     * If the supplied object is not a {@link Timestamp}, a {@link ClassCastException}
     * should be thrown (the method performs an unchecked cast).
     */
    @Test
    void toCalendar_invalidSourceType_throwsClassCastException() {
        // given
        // any non‑Timestamp object
        Object notATimestamp = new java.util.Date();
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        // when / then
        assertThrows(ClassCastException.class, () -> TimestampConversions.toCalendar(notATimestamp, mockConverter), "Providing a non‑Timestamp source should throw ClassCastException");
        verify(mockConverter, times(1)).getOptions();
    }

    /**
     * When the ConverterOptions returns {@code null} for the time‑zone,
     * {@link Calendar#getInstance(TimeZone)} falls back to the JVM default time‑zone.
     * This test confirms that behaviour.
     */
    @Test
    void toCalendar_nullTimeZone_usesDefaultTimeZone() {
        // given
        Timestamp ts = new Timestamp(42L);
        when(mockOptions.getTimeZone()).thenReturn(null);
        TimeZone defaultTZ = TimeZone.getDefault();
        // when
        Calendar cal = TimestampConversions.toCalendar(ts, mockConverter);
        // then
        assertEquals(defaultTZ, cal.getTimeZone(), "When options return null, Calendar should fall back to the default TimeZone");
        assertEquals(ts.getTime(), cal.getTimeInMillis(), "Instant must still match the source Timestamp");
        verify(mockConverter, times(1)).getOptions();
    }

    /**
     * Parameterized test covering a matrix of timestamps and time‑zones.
     * Ensures the method consistently copies the instant and applies the requested zone.
     */
    @ParameterizedTest(name = "[{index}] ts={0}, zone={1}")
    @MethodSource("timestampAndZoneProvider")
    void toCalendar_parameterized_millisAndZoneArePreserved(long epochMillis, String zoneId) {
        // given
        Timestamp ts = new Timestamp(epochMillis);
        TimeZone tz = TimeZone.getTimeZone(zoneId);
        when(mockOptions.getTimeZone()).thenReturn(tz);
        // when
        Calendar cal = TimestampConversions.toCalendar(ts, mockConverter);
        // then
        assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar millis must equal the source Timestamp millis");
        assertEquals(tz, cal.getTimeZone(), "Calendar must use the TimeZone supplied by options");
        verify(mockConverter, times(1)).getOptions();
    }
}
