package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.Instant;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toDouble_Test {

    /**
     * Shared Converter instance used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter does not participate in the toDouble implementation,
        // but a non‑null instance is required by the method signature.
        // We can safely use a Mockito mock because the method never calls it.
        converter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release resources if any (none for this test suite).
        converter = null;
    }

    private static Stream<Arguments> normalConversionProvider() {
        // Epoch (0 ms)
        Calendar epochCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        epochCal.setTimeInMillis(0L);
        // 2023‑01‑01T12:34:56Z (no milliseconds)
        Calendar c2023 = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        c2023.setTimeInMillis(Instant.parse("2023-01-01T12:34:56Z").toEpochMilli());
        return Stream.of(Arguments.of("Unix epoch should become 0.0 seconds", epochCal, 0.0), Arguments.of("2023‑01‑01T12:34:56Z should become 1672576496.0 seconds", c2023, 1672576496.0));
    }

    private static Stream<Arguments> timezoneIndependenceProvider() {
        // UTC calendar: 2023‑03‑15T12:00:00Z
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(Instant.parse("2023-03-15T12:00:00Z").toEpochMilli());
        // New York calendar (UTC‑04:00) representing the same instant
        Calendar nyCal = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        nyCal.setTimeInMillis(Instant.parse("2023-03-15T12:00:00Z").toEpochMilli());
        double expected = 1678881600.0;
        return Stream.of(Arguments.of("UTC calendar should yield 1678881600.0 seconds", utcCal, expected), Arguments.of("America/New_York calendar representing same instant should yield identical seconds", nyCal, expected));
    }

    @Test
    void toDouble_returnsSecondsSinceEpoch() {
        // GIVEN: a Calendar set to a known UTC instant
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.set(2023, Calendar.JANUARY, 1, 12, 34, 56);
        calendar.set(Calendar.MILLISECOND, 789);
        long epochMillis = calendar.getTimeInMillis();
        // WHEN: converting the Calendar to a double
        double result = CalendarConversions.toDouble(calendar, converter);
        // THEN: the result equals epoch milliseconds divided by 1000.0
        double expected = epochMillis / 1000.0;
        assertEquals(expected, result, 1e-9, "toDouble should return epoch seconds as a double");
    }

    @Test
    void toDouble_invalidSource_throwsClassCastException() {
        // GIVEN: an object that is not a Calendar
        Object notACalendar = "I am not a calendar";
        // WHEN/THEN: a ClassCastException is thrown
        assertThrows(ClassCastException.class, () -> CalendarConversions.toDouble(notACalendar, converter));
    }

    @Test
    void toDouble_nullSource_throwsNullPointerException() {
        // GIVEN: a null source
        // WHEN/THEN: a NullPointerException is thrown because the method dereferences the cast value
        assertThrows(NullPointerException.class, () -> CalendarConversions.toDouble(null, converter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalConversionProvider")
    void toDouble_normalConversion(String description, Calendar calendar, double expected) {
        double result = CalendarConversions.toDouble(calendar, null);
        assertEquals(expected, result, 1e-9, description);
    }

    @Test
    void toDouble_negativeEpoch_halfSecond() {
        // Calendar set to 1969‑12‑31T23:59:59.500Z
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(Instant.parse("1969-12-31T23:59:59.500Z").toEpochMilli());
        double result = CalendarConversions.toDouble(cal, null);
        assertEquals(-0.5, result, 1e-9, "Half‑second before epoch should yield -0.5");
    }

    @Test
    void toDouble_fractionalSeconds_oneAndQuarter() {
        // Calendar set to 1970‑01‑01T00:00:01.250Z
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(Instant.parse("1970-01-01T00:00:01.250Z").toEpochMilli());
        double result = CalendarConversions.toDouble(cal, null);
        assertEquals(1.25, result, 1e-9, "1250 ms after epoch should become 1.25 seconds");
    }

    @Test
    void toDouble_largeEpoch_year3000() {
        // 3000‑01‑01T00:00:00Z
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(Instant.parse("3000-01-01T00:00:00Z").toEpochMilli());
        double result = CalendarConversions.toDouble(cal, null);
        assertEquals(32503680000.0, result, 1e-6, "Year 3000 epoch seconds should match expected value");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("timezoneIndependenceProvider")
    void toDouble_timezoneIndependence(String description, Calendar calendar, double expected) {
        double result = CalendarConversions.toDouble(calendar, null);
        assertEquals(expected, result, 1e-9, description);
    }

    @Test
    void toDouble_maxLongEpoch() {
        // Calendar holding Long.MAX_VALUE milliseconds since epoch
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(Long.MAX_VALUE);
        double result = CalendarConversions.toDouble(cal, null);
        double expected = Long.MAX_VALUE / 1000.0;
        assertEquals(expected, result, 1e-6, "Long.MAX_VALUE epoch should be converted to Long.MAX_VALUE/1000.0");
    }

    @Test
    void toDouble_converterIgnored_mockedConverter() {
        // Calendar for 2022‑12‑31T23:59:59Z
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(Instant.parse("2022-12-31T23:59:59Z").toEpochMilli());
        // Mock Converter – its behaviour is irrelevant
        Converter mockConverter = mock(Converter.class);
        double result = CalendarConversions.toDouble(cal, mockConverter);
        assertEquals(1672531199.0, result, 1e-9, "Result should be independent of the Converter instance");
        // Verify that the mock was never interacted with (optional sanity check)
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toDouble_calendarGetTimeReturnsNull_throwsNPE() {
        Calendar mockCal = mock(Calendar.class);
        when(mockCal.getTime()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CalendarConversions.toDouble(mockCal, null), "When getTime() returns null a NullPointerException should be propagated");
    }

    @Test
    void toDouble_calendarGetTimeThrowsRuntimeException_propagates() {
        Calendar mockCal = mock(Calendar.class);
        when(mockCal.getTime()).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CalendarConversions.toDouble(mockCal, null));
        assertEquals("boom", ex.getMessage(), "The original RuntimeException should be propagated unchanged");
    }
}
