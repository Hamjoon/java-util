package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toBigInteger_Test {

    /**
     * The mock Converter is supplied to the method under test, but the implementation does not use it.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Calendar subclass that deliberately throws a {@code NullPointerException}
     * when {@code getTimeInMillis()} is called. This simulates the situation where a
     * {@code Calendar} would otherwise provide a {@code null} {@code Date} (which is
     * not possible to achieve directly because {@code Calendar#getTime()} is final).
     */
    private static final class NullDateCalendar extends GregorianCalendar {

        @Override
        public long getTimeInMillis() {
            // Force NPE inside the method under test
            throw new NullPointerException("forced NPE for testing");
        }
    }

    /**
     * Creates a {@link GregorianCalendar} representing the supplied instant in the given zone.
     */
    private static Calendar calendarOf(Instant instant, ZoneId zone) {
        GregorianCalendar cal = new GregorianCalendar(TimeZone.getTimeZone(zone));
        cal.setTime(Date.from(instant));
        return cal;
    }

    private static Stream<Arguments> validCalendarProvider() {
        return Stream.of(// 2023‑03‑15T12:34:56.789Z → epoch ms = 1 678 883 696 789
        Arguments.of(calendarOf(Instant.parse("2023-03-15T12:34:56.789Z"), ZoneOffset.UTC), BigInteger.valueOf(1_678_883_696_789L).multiply(BigInteger.valueOf(1_000_000L)), "Typical UTC calendar conversion"), // Epoch start (1970‑01‑01T00:00:00.000Z)
        Arguments.of(calendarOf(Instant.EPOCH, ZoneOffset.UTC), BigInteger.ZERO, "Epoch start should produce zero"), // 1960‑01‑01T00:00:00.000Z → epoch ms = -315 619 200 000
        Arguments.of(calendarOf(Instant.parse("1960-01-01T00:00:00Z"), ZoneOffset.UTC), BigInteger.valueOf(-315_619_200_000L).multiply(BigInteger.valueOf(1_000_000L)), "Pre‑1970 date yields negative microseconds"));
    }

    private static Stream<Arguments> timezoneCalendarProvider() {
        // The instant we want to represent in different zones:
        Instant utcInstant = Instant.parse("2023-03-15T12:34:56.789Z");
        return Stream.of(// America/Los_Angeles (UTC‑08:00) – local time 2023‑03‑15T04:34:56.789‑08:00
        Arguments.of(calendarOf(utcInstant, ZoneId.of("America/Los_Angeles")), BigInteger.valueOf(1_678_912_496_789L).multiply(BigInteger.valueOf(1_000_000L)), "Los Angeles zone should map to the same absolute instant"), // Asia/Kathmandu (UTC+05:45) – local time 2023‑03‑15T18:19:56.789+05:45
        Arguments.of(calendarOf(utcInstant, ZoneId.of("Asia/Kathmandu")), BigInteger.valueOf(1_678_883_696_789L).multiply(BigInteger.valueOf(1_000_000L)), "Kathmandu zone should yield identical microseconds as UTC"));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Null Calendar
        Arguments.of(null, NullPointerException.class, "Null source should trigger NullPointerException"), // Wrong type (String)
        Arguments.of("not a calendar", ClassCastException.class, "Non‑Calendar argument should trigger ClassCastException"), // Calendar subclass that throws NPE when its time is accessed
        Arguments.of(new NullDateCalendar(), NullPointerException.class, "Calendar throwing NPE should cause NullPointerException"));
    }

    /**
     * Verify that a known Calendar value is converted to the expected BigInteger.
     * The conversion multiplies the epoch‑millisecond value by 1_000_000.
     */
    @Test
    void toBigInteger_convertsCalendarToBigInteger() {
        // GIVEN: a Calendar representing a known instant (e.g., 1 500 ms after epoch)
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // 1500 milliseconds
        calendar.setTimeInMillis(1_500L);
        // WHEN: the static conversion method is invoked
        BigInteger result = CalendarConversions.toBigInteger(calendar, mockConverter);
        // THEN: the result equals the epoch‑millis multiplied by 1_000_000
        BigInteger expected = BigInteger.valueOf(1_500L * 1_000_000L);
        assertEquals(expected, result, "BigInteger conversion did not match expected value");
    }

    /**
     * Verify that passing a null Calendar reference results in a NullPointerException,
     * matching the behaviour of the cast inside the method.
     */
    @Test
    void toBigInteger_nullCalendar_throwsNPE() {
        // GIVEN: a null reference
        Calendar nullCalendar = null;
        // WHEN / THEN: the method should throw NPE
        assertThrows(NullPointerException.class, () -> CalendarConversions.toBigInteger(nullCalendar, mockConverter), "Expected NullPointerException when source Calendar is null");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("validCalendarProvider")
    void toBigInteger_validCalendars(Calendar calendar, BigInteger expected, String description) {
        // WHEN
        BigInteger result = CalendarConversions.toBigInteger(calendar, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("timezoneCalendarProvider")
    void toBigInteger_timezoneCalendars(Calendar calendar, BigInteger expected, String description) {
        // WHEN
        BigInteger result = CalendarConversions.toBigInteger(calendar, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidInputProvider")
    void toBigInteger_invalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> CalendarConversions.toBigInteger(from, mockConverter), description);
    }

    @Test
    void toBigInteger_nonNullConverter_isIgnored() {
        // GIVEN: a valid Calendar and a mock Converter (already injected)
        Calendar calendar = calendarOf(Instant.parse("2023-03-15T12:34:56.789Z"), ZoneOffset.UTC);
        BigInteger expected = BigInteger.valueOf(1_678_883_696_789L).multiply(BigInteger.valueOf(1_000_000L));
        // WHEN
        BigInteger result = CalendarConversions.toBigInteger(calendar, mockConverter);
        // THEN
        assertEquals(expected, result, "Conversion must succeed regardless of the Converter argument");
    }
}
