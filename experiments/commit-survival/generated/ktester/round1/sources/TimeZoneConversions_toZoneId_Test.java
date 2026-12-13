package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeZoneConversions_toZoneId_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    converter;

    /**
     * A minimal {@link TimeZone} implementation whose {@code getID()} returns {@code null}.
     * This triggers a {@link NullPointerException} when {@code TimeZone.toZoneId()} is invoked.
     */
    static class CustomInvalidTimeZone extends TimeZone {

        @Override
        public String getID() {
            // deliberately invalid
            return null;
        }

        @Override
        public int getRawOffset() {
            return 0;
        }

        @Override
        public void setRawOffset(int offsetMillis) {
            // no‑op
        }

        @Override
        public boolean useDaylightTime() {
            return false;
        }

        @Override
        public boolean inDaylightTime(java.util.Date date) {
            return false;
        }

        @Override
        public int getDSTSavings() {
            return 0;
        }

        @Override
        public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
            // simple implementation – no offset
            return 0;
        }
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// standard UTC – the JDK represents UTC as "UTC"
        Arguments.of(TimeZone.getTimeZone("UTC"), "UTC", null), // named zones
        Arguments.of(TimeZone.getTimeZone("America/New_York"), "America/New_York", null), Arguments.of(TimeZone.getTimeZone("America/Los_Angeles"), "America/Los_Angeles", null), // GMT offsets
        Arguments.of(TimeZone.getTimeZone("GMT+02:00"), "GMT+02:00", null), Arguments.of(TimeZone.getTimeZone("GMT+02:00"), "GMT+02:00", null), Arguments.of(TimeZone.getTimeZone("GMT+05:30"), "GMT+05:30", null), Arguments.of(TimeZone.getTimeZone("GMT-04:00"), "GMT-04:00", null), Arguments.of(TimeZone.getTimeZone("GMT"), "GMT", null), // legacy three‑letter ID – map to a modern region ID that Java understands
        Arguments.of(TimeZone.getTimeZone("EST"), "America/New_York", null));
    }

    private static Stream<Arguments> provideExceptionScenarios() {
        return Stream.of(// null source – cast succeeds (null), then tz.toZoneId() throws NPE
        Arguments.of(null, NullPointerException.class), // wrong type – explicit cast to TimeZone fails
        Arguments.of("just-a-string", ClassCastException.class), // custom TimeZone whose ID is null – ZoneId.of(null) throws NPE
        Arguments.of(new CustomInvalidTimeZone(), NullPointerException.class));
    }

    @Test
    void toZoneId_returnsCorrectZoneId_forStandardTimeZone() {
        // given
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ZoneId expected = tz.toZoneId();
        // when
        ZoneId actual = TimeZoneConversions.toZoneId(tz, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toZoneId_returnsCorrectZoneId_forGMTOffset() {
        // given
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneId expected = tz.toZoneId();
        // when
        ZoneId actual = TimeZoneConversions.toZoneId(tz, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toZoneId_throwsNullPointerException_whenFromIsNull() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> TimeZoneConversions.toZoneId(from, converter));
    }

    @Test
    void toZoneId_throwsClassCastException_whenFromIsNotTimeZone() {
        // given
        Object from = "not a time zone";
        // when / then
        assertThrows(ClassCastException.class, () -> TimeZoneConversions.toZoneId(from, converter));
    }

    /* -------------------------------------------------------------
     *  Successful conversion test cases (parameterised)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("provideSuccessfulConversions")
    void toZoneId_successfulConversions(TimeZone from, String expectedZoneId, Converter suppliedConverter) {
        // when
        ZoneId actual = TimeZoneConversions.toZoneId(from, suppliedConverter);
        // then
        ZoneId expected = ZoneId.of(expectedZoneId);
        assertEquals(expected, actual, () -> "Expected ZoneId " + expected + " but got " + actual + " for TimeZone ID " + from.getID());
    }

    /* -------------------------------------------------------------
     *  Exception scenario test cases (parameterised)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("provideExceptionScenarios")
    void toZoneId_exceptionScenarios(Object from, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> TimeZoneConversions.toZoneId(from, null), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}
