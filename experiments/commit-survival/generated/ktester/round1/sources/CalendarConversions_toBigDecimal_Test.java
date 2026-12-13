package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.stubbing.Answer;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toBigDecimal_Test {

    /**
     * Calendar instance used as the source for conversion
     */
    private Calendar calendar;

    /**
     * Mocked Converter – the implementation of CalendarConversions.toBigDecimal does not use it
     */
    @Mock
    private Converter converter;

    /**
     * Expected result calculated with the same formula the production code uses
     */
    private BigDecimal expected;

    /**
     * Calendar whose {@code getTime()} method deliberately throws an
     * {@link IllegalStateException}. Used to verify exception propagation.
     */
    private static class CalendarThrowingGetTime extends GregorianCalendar {

        CalendarThrowingGetTime() {
            super(TimeZone.getTimeZone("UTC"));
        }

//         @Override
//         public java.util.Date getTime() {
//             throw new IllegalStateException("forced");
//         }
    }

    /**
     * Calendar whose {@code getTime()} method returns {@code null}.
     * This triggers a {@link NullPointerException} when the production code
     * attempts to call {@code .getTime()} on the returned {@code Date}.
     */
    private static class CalendarGetTimeReturnsNull extends GregorianCalendar {

        CalendarGetTimeReturnsNull() {
            super(TimeZone.getTimeZone("UTC"));
        }

//         @Override
//         public java.util.Date getTime() {
//             return null;
//         }
    }

    /**
     * Subclass that overrides {@code getTimeInMillis()} to return a fixed value.
     * {@code Calendar#getTime()} internally uses {@code getTimeInMillis()}, so
     * this subclass allows us to control the epoch millis without mutating the
     * calendar's fields.
     */
    private static class CalendarSubclass extends GregorianCalendar {

        private final long forcedMillis;

        CalendarSubclass(long forcedMillis) {
            super(TimeZone.getTimeZone("UTC"));
            this.forcedMillis = forcedMillis;
        }

        @Override
        public long getTimeInMillis() {
            return forcedMillis;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a deterministic time zone (UTC) to avoid locale‑dependent differences
        calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // Choose a fixed instant – e.g. 2023‑01‑01T12:34:56.789Z
        calendar.setTimeInMillis(1672578896789L);
        // Compute the expected BigDecimal using the same logic as CalendarConversions.toBigDecimal
        long epochMillis = calendar.getTime().getTime();
        expected = new BigDecimal(epochMillis).divide(BigDecimalConversions.GRAND);
    }

    private static Stream<Arguments> provideValidCalendars() {
        // Normal conversion – 2023‑01‑01T00:00:00Z
        Calendar normal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        normal.setTimeInMillis(1672531200000L);
        BigDecimal normalExp = new BigDecimal(1672531200000L).divide(BigDecimalConversions.GRAND);
        // Zero epoch
        Calendar zero = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        zero.setTimeInMillis(0L);
        BigDecimal zeroExp = new BigDecimal(0L).divide(BigDecimalConversions.GRAND);
        // Negative epoch – 1960‑01‑01T00:00:00Z
        Calendar negative = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        negative.setTimeInMillis(-315619200000L);
        BigDecimal negativeExp = new BigDecimal(-315619200000L).divide(BigDecimalConversions.GRAND);
        // Millisecond‑precision test – 2023‑03‑15T12:34:56.789Z
        Calendar milli = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        milli.setTimeInMillis(1678889696789L);
        BigDecimal milliExp = new BigDecimal(1678889696789L).divide(BigDecimalConversions.GRAND);
        // Time‑zone handling – UTC calendar
        Calendar utcTz = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcTz.setTimeInMillis(1654041600000L);
        BigDecimal utcTzExp = new BigDecimal(1654041600000L).divide(BigDecimalConversions.GRAND);
        // Time‑zone handling – America/New_York calendar but same instant
        Calendar nyTz = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        nyTz.setTimeInMillis(1654041600000L);
        BigDecimal nyTzExp = new BigDecimal(1654041600000L).divide(BigDecimalConversions.GRAND);
        // Extreme positive epoch – Long.MAX_VALUE
        Calendar max = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        max.setTimeInMillis(Long.MAX_VALUE);
        BigDecimal maxExp = new BigDecimal(Long.MAX_VALUE).divide(BigDecimalConversions.GRAND);
        // Extreme negative epoch – Long.MIN_VALUE
        Calendar min = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        min.setTimeInMillis(Long.MIN_VALUE);
        BigDecimal minExp = new BigDecimal(Long.MIN_VALUE).divide(BigDecimalConversions.GRAND);
        // Subclass overriding getTimeInMillis()
        Calendar subclass = new CalendarSubclass(1234567890123L);
        BigDecimal subclassExp = new BigDecimal(1234567890123L).divide(BigDecimalConversions.GRAND);
        return Stream.of(Arguments.of(normal, normalExp, "Normal conversion – typical positive epoch millis"), Arguments.of(zero, zeroExp, "Zero epoch – should yield BigDecimal.ZERO after division"), Arguments.of(negative, negativeExp, "Negative epoch – dates before 1970"), Arguments.of(milli, milliExp, "Millisecond precision – ensure millisecond component is kept"), Arguments.of(utcTz, utcTzExp, "Timezone handling – UTC calendar"), Arguments.of(nyTz, nyTzExp, "Timezone handling – non‑UTC calendar with same epoch millis"), Arguments.of(max, maxExp, "Extreme epoch – Long.MAX_VALUE"), Arguments.of(min, minExp, "Extreme epoch – Long.MIN_VALUE"), Arguments.of(subclass, subclassExp, "Subclass Calendar overriding getTimeInMillis()"));
    }

    @Test
    void toBigDecimal_convertsCalendarToBigDecimalCorrectly() {
        // Act
        BigDecimal actual = CalendarConversions.toBigDecimal(calendar, converter);
        // Assert
        assertEquals(expected, actual, "The BigDecimal value returned by CalendarConversions.toBigDecimal should match the expected calculation.");
    }

    @Test
    void toBigDecimal_handlesZeroEpoch() {
        // Arrange – epoch 0 (1970‑01‑01T00:00:00Z)
        calendar.setTimeInMillis(0L);
        long epochMillis = calendar.getTime().getTime();
        BigDecimal expectedZero = new BigDecimal(epochMillis).divide(BigDecimalConversions.GRAND);
        // Act
        BigDecimal actual = CalendarConversions.toBigDecimal(calendar, converter);
        // Assert
        assertEquals(expectedZero, actual, "Conversion of the epoch‑millis zero should produce the correct BigDecimal result.");
    }

    @Test
    void toBigDecimal_negativeEpochMillis() {
        // Arrange – a date before 1970 (e.g., 1965‑05‑15)
        calendar.setTimeInMillis(-152064000000L);
        long epochMillis = calendar.getTime().getTime();
        BigDecimal expectedNegative = new BigDecimal(epochMillis).divide(BigDecimalConversions.GRAND);
        // Act
        BigDecimal actual = CalendarConversions.toBigDecimal(calendar, converter);
        // Assert
        assertEquals(expectedNegative, actual, "Conversion of a negative epoch‑millis value should be handled correctly.");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideValidCalendars")
    void toBigDecimal_validScenarios(Calendar cal, BigDecimal expectedResult, String description) {
        // Act
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, converter);
        // Assert
        assertEquals(expectedResult, actual, description);
    }

    @Test
    void toBigDecimal_nullFrom_throwsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> CalendarConversions.toBigDecimal(null, converter), "Casting null to Calendar should result in a NullPointerException when getTime() is invoked.");
    }

    @Test
    void toBigDecimal_nonCalendarFrom_throwsClassCastException() {
        // Arrange – a plain Date object (not a Calendar)
        Object notCalendar = new java.util.Date();
        // Act & Assert
        assertThrows(ClassCastException.class, () -> CalendarConversions.toBigDecimal(notCalendar, converter), "Passing an object that is not a Calendar should cause a ClassCastException.");
    }

    @Test
    void toBigDecimal_converterArgumentIgnored() {
        // Arrange – a Calendar with a known instant
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1672531199000L);
        BigDecimal expectedResult = new BigDecimal(1672531199000L).divide(BigDecimalConversions.GRAND);
        // Mock a Converter that throws on any method call
        Converter hostileConverter = mock(Converter.class, (Answer<Object>) invocation -> {
            throw new RuntimeException("Converter should not be used");
        });
        // Act & Assert – no exception should be thrown and the result must be correct
        assertDoesNotThrow(() -> {
            BigDecimal actual = CalendarConversions.toBigDecimal(cal, hostileConverter);
            assertEquals(expectedResult, actual, "Even with a hostile Converter, the conversion must succeed unchanged.");
        });
    }

    @Test
    void toBigDecimal_calendarGetTimeThrows_propagatesException() {
        // Mock a Calendar whose getTime() throws
        Calendar throwingCal = mock(Calendar.class);
        when(throwingCal.getTime()).thenThrow(new IllegalStateException("forced"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CalendarConversions.toBigDecimal(throwingCal, converter), "If Calendar#getTime() throws, the exception must propagate unchanged.");
        assertEquals("forced", ex.getMessage());
    }

    @Test
    void toBigDecimal_calendarGetTimeReturnsNull_throwsNullPointerException() {
        // Mock a Calendar whose getTime() returns null
        Calendar nullReturningCal = mock(Calendar.class);
        when(nullReturningCal.getTime()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CalendarConversions.toBigDecimal(nullReturningCal, converter), "When Calendar#getTime() returns null, a NullPointerException should be thrown.");
    }
}