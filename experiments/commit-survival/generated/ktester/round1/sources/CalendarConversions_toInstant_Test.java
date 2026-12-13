package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toInstant_Test {

    /**
     * The Converter is a dependency of the static method, but the implementation does not use it.
     *  We therefore provide a mock instance – it satisfies the signature without pulling in any
     *  heavy construction logic.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> provideValidConversionCases() {
        // 1. Epoch 0 in UTC
        GregorianCalendar utcEpoch = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcEpoch.setTimeInMillis(0L);
        // 2. Non‑UTC zone, large epoch milli
        GregorianCalendar ny = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        ny.setTimeInMillis(1_600_000_000_000L);
        // 3. Arbitrary instant
        GregorianCalendar arbitrary = new GregorianCalendar();
        arbitrary.setTimeInMillis(Instant.parse("2023-03-15T12:34:56Z").toEpochMilli());
        return Stream.of(Arguments.of(utcEpoch, Instant.EPOCH), Arguments.of(ny, Instant.ofEpochMilli(1_600_000_000_000L)), Arguments.of(arbitrary, Instant.parse("2023-03-15T12:34:56Z")));
    }

    private static Stream<Arguments> provideExceptionCases() {
        // 1. Null input -> NullPointerException (cast fails)
        Object nullObj = null;
        // 2. Non‑Calendar object -> ClassCastException
        Date notCalendar = new Date();
        // 3. Long.MAX_VALUE epoch milli -> DateTimeException (out of Instant range)
        GregorianCalendar max = new GregorianCalendar();
        max.setTimeInMillis(Long.MAX_VALUE);
        // 4. Long.MIN_VALUE epoch milli -> DateTimeException (out of Instant range)
        GregorianCalendar min = new GregorianCalendar();
        min.setTimeInMillis(Long.MIN_VALUE);
        return Stream.of(Arguments.of(nullObj, NullPointerException.class), Arguments.of(notCalendar, ClassCastException.class), Arguments.of(max, DateTimeException.class), Arguments.of(min, DateTimeException.class));
    }

    @Test
    void toInstant_givenGregorianCalendar_returnsMatchingInstant() {
        // GIVEN a GregorianCalendar fixed at a known epoch millisecond (UTC)
        Instant expectedInstant = Instant.parse("2023-01-01T12:34:56Z");
        GregorianCalendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(expectedInstant.toEpochMilli());
        // WHEN the static conversion method is invoked
        Instant actual = CalendarConversions.toInstant(calendar, mockConverter);
        // THEN the returned Instant matches the calendar's instant
        assertEquals(expectedInstant, actual);
    }

    @Test
    void toInstant_givenNonCalendarObject_throwsClassCastException() {
        // GIVEN an object that is NOT a Calendar
        Object notACalendar = "I am not a Calendar";
        // WHEN / THEN a ClassCastException is thrown
        assertThrows(ClassCastException.class, () -> CalendarConversions.toInstant(notACalendar, mockConverter));
    }

    @Test
    void toInstant_givenNull_throwsNullPointerException() {
        // GIVEN a null reference
        Object nullObject = null;
        // WHEN / THEN a NullPointerException is thrown (the cast fails)
        assertThrows(NullPointerException.class, () -> CalendarConversions.toInstant(nullObject, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] Valid conversion: {0}")
    @MethodSource("provideValidConversionCases")
    void toInstant_validCases(Object from, Instant expected) {
        // WHEN
        // converter unused
        Instant actual = CalendarConversions.toInstant(from, null);
        // THEN
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] Exception case: {0}")
    @MethodSource("provideExceptionCases")
    void toInstant_exceptionCases(Object from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, // converter unused
        () -> CalendarConversions.toInstant(from, null));
    }
}
