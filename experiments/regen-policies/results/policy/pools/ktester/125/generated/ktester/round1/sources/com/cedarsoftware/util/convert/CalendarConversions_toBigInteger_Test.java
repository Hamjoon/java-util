package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toBigInteger_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    converter;

    /**
     * Supplies a stream of arguments that are not {@link Calendar} instances.
     */
    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(// String
        Arguments.of("2023-01-01"), // Integer
        Arguments.of(12345), // Plain Object
        Arguments.of(new Object()));
    }

    @Test
    void toBigInteger_returnsCorrectValue_forGregorianCalendar() {
        // GIVEN: a known epoch millisecond value in UTC
        long epochMilli = 1_234_567L;
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(epochMilli);
        // Expected micro‑seconds as a BigInteger
        BigInteger expected = BigInteger.valueOf(epochMilli * 1_000_000L);
        // WHEN
        BigInteger actual = CalendarConversions.toBigInteger(calendar, converter);
        // THEN
        assertEquals(expected, actual, "The BigInteger conversion should multiply millis by 1,000,000");
    }

    @Test
    void toBigInteger_throwsClassCastException_whenObjectIsNotCalendar() {
        // GIVEN
        Object notACalendar = "I am not a calendar";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CalendarConversions.toBigInteger(notACalendar, converter), "A non‑Calendar argument should result in a ClassCastException");
    }

    @Test
    void toBigInteger_throwsNullPointerException_whenFromIsNull() {
        // GIVEN
        Object nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CalendarConversions.toBigInteger(nullObject, converter), "A null source should result in a NullPointerException");
    }

    /**
     * Parameterized test for inputs that are not {@link Calendar} instances.
     * Each case should trigger a {@link ClassCastException} because the method
     * performs an unchecked cast.
     */
    @ParameterizedTest(name = "{index} => from={0}")
    @MethodSource("invalidTypeProvider")
    void toBigInteger_throwsClassCastException_forInvalidTypes(Object invalidFrom) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CalendarConversions.toBigInteger(invalidFrom, converter), "A non‑Calendar argument should result in a ClassCastException");
    }

    @Test
    void toBigInteger_throwsNullPointerException_whenCalendarReturnsNullDate() {
        // GIVEN: a mocked Calendar whose getTime() returns null
        Calendar calendarMock = mock(Calendar.class);
        when(calendarMock.getTime()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CalendarConversions.toBigInteger(calendarMock, converter), "A Calendar whose getTime() returns null should cause NullPointerException");
    }
}
