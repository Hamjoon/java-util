package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.GregorianCalendar;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.TimeZone;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toBigDecimal_Test {

    /**
     * The mock Converter – the method under test does not actually use it.
     */
    @Mock
    private Converter converter;

    /**
     * A Calendar instance that will be reused for each test.
     */
    private Calendar calendar;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Calendar for every test to avoid cross‑test contamination.
        calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
    }

    /**
     * Provides a stream of arguments for {@link #toBigDecimal_convertsCalendarToBigDecimal}.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>a {@link Calendar} configured with a specific epoch‑millisecond value,</li>
     *   <li>the expected {@link BigDecimal} result (epochMillis / {@code GRAND}), and</li>
     *   <li>a human‑readable description used as the test name.</li>
     * </ul>
     */
    private static Stream<Arguments> calendarProvider() {
        return Stream.of(// Normal conversion – positive epoch millis
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(1_600_000_000_000L);
            }
        }, new BigDecimal(1_600_000_000_000L).divide(BigDecimalConversions.GRAND), "Positive epoch millis (2020‑09‑13T12:26:40Z)"), // Zero epoch millis
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(0L);
            }
        }, new BigDecimal(0L).divide(BigDecimalConversions.GRAND), "Zero epoch millis (the epoch start)"), // Negative epoch millis (one day before epoch)
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(-86_400_000L);
            }
        }, new BigDecimal(-86_400_000L).divide(BigDecimalConversions.GRAND), "Negative epoch millis (one day before epoch)"), // Boundary – Long.MAX_VALUE
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(Long.MAX_VALUE);
            }
        }, new BigDecimal(Long.MAX_VALUE).divide(BigDecimalConversions.GRAND), "Maximum long epoch millis (Long.MAX_VALUE)"), // Boundary – Long.MIN_VALUE
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(Long.MIN_VALUE);
            }
        }, new BigDecimal(Long.MIN_VALUE).divide(BigDecimalConversions.GRAND), "Minimum long epoch millis (Long.MIN_VALUE)"));
    }

    @Test
    void toBigDecimal_convertsCalendarMillisToBigDecimal() {
        // GIVEN – a Calendar set to a known epoch millisecond value
        // any deterministic value
        long epochMillis = 1_234_567_890L;
        calendar.setTimeInMillis(epochMillis);
        // AND – the expected BigDecimal (epochMillis / BigDecimalConversions.GRAND)
        BigDecimal expected = new BigDecimal(epochMillis).divide(BigDecimalConversions.GRAND);
        // WHEN – invoking the method under test
        BigDecimal actual = CalendarConversions.toBigDecimal(calendar, converter);
        // THEN – the result matches the expected value
        assertEquals(expected, actual, "The BigDecimal conversion of the Calendar epoch millis is incorrect.");
    }

    @Test
    void toBigDecimal_handlesZeroMillis() {
        // GIVEN – a Calendar with zero milliseconds (the epoch)
        calendar.setTimeInMillis(0L);
        // AND – the expected result
        BigDecimal expected = new BigDecimal(0L).divide(BigDecimalConversions.GRAND);
        // WHEN
        BigDecimal actual = CalendarConversions.toBigDecimal(calendar, converter);
        // THEN
        assertEquals(expected, actual, "Conversion of epoch zero should yield zero.");
    }

    @Test
    void toBigDecimal_handlesNegativeMillis() {
        // GIVEN – a Calendar representing a time before the epoch
        // e.g., -42 seconds
        long negativeMillis = -42_000L;
        calendar.setTimeInMillis(negativeMillis);
        // AND – the expected result
        BigDecimal expected = new BigDecimal(negativeMillis).divide(BigDecimalConversions.GRAND);
        // WHEN
        BigDecimal actual = CalendarConversions.toBigDecimal(calendar, converter);
        // THEN
        assertEquals(expected, actual, "Conversion of negative epoch millis is incorrect.");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for the normal and boundary conversion cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("calendarProvider")
    void toBigDecimal_convertsCalendarToBigDecimal(Calendar input, BigDecimal expected, String description) {
        // WHEN – invoke the method under test
        BigDecimal actual = CalendarConversions.toBigDecimal(input, converter);
        // THEN – the result matches the expected value
        assertEquals(expected, actual, description);
    }

    @Test
    void toBigDecimal_nullCalendar_throwsNullPointerException() {
        // GIVEN – a null Calendar reference
        Calendar nullCal = null;
        // WHEN / THEN – a NullPointerException is expected when the method attempts to call getTime()
        assertThrows(NullPointerException.class, () -> CalendarConversions.toBigDecimal(nullCal, converter), "Passing null as the Calendar argument should raise NullPointerException");
    }

    @Test
    void toBigDecimal_invalidType_throwsClassCastException() {
        // GIVEN – an object that is not a Calendar
        Object notACalendar = "I am not a calendar";
        // WHEN / THEN – a ClassCastException should be thrown at the cast site
        assertThrows(ClassCastException.class, () -> CalendarConversions.toBigDecimal(notACalendar, converter), "Passing a non‑Calendar object should raise ClassCastException");
    }
}
