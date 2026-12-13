package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toString_Test {

    @Mock
    private Converter // not used by the method but supplied for signature compliance
    mockConverter;

    /* --------------------------------------------------------------
     *  Valid conversion test cases
     * -------------------------------------------------------------- */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Standard OffsetTime with positive hour offset
        Arguments.of(OffsetTime.of(12, 30, 45, 0, ZoneOffset.ofHours(2)), "12:30:45+02:00", "Standard OffsetTime with positive hour offset; should be formatted using ISO_OFFSET_TIME."), // OffsetTime at UTC midnight – ISO format uses 'Z' for zero offset
        Arguments.of(OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), "00:00:00Z", "OffsetTime at UTC midnight; ISO format uses 'Z' for zero offset."), // Fractional seconds and negative offset
        Arguments.of(OffsetTime.of(23, 59, 59, 123_000_000, ZoneOffset.ofHoursMinutes(-5, -30)), "23:59:59.123-05:30", "OffsetTime with fractional seconds and negative offset; verifies fraction handling."), // Zero offset expressed as +00:00; converter argument is ignored
        Arguments.of(OffsetTime.of(15, 45, 0, 0, ZoneOffset.ofHours(0)), "15:45:00+00:00", "Converter argument is ignored; method should still return correct ISO string."));
    }

    /* --------------------------------------------------------------
     *  Exception scenario test cases
     * -------------------------------------------------------------- */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null source should trigger NullPointerException when the method tries to cast/format
        Arguments.of(null, NullPointerException.class, "Null 'from' leads to NullPointerException when calling format on a null OffsetTime."), // Wrong type (String) should trigger ClassCastException during the cast to OffsetTime
        Arguments.of("2023-01-01T12:00:00+01:00", ClassCastException.class, "Passing a String instead of OffsetTime should cause a ClassCastException during cast."));
    }

    @Test
    void toStringFormatsOffsetTimeCorrectly() {
        // GIVEN
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));
        String expected = offsetTime.format(DateTimeFormatter.ISO_OFFSET_TIME);
        // WHEN
        String actual = OffsetTimeConversions.toString(offsetTime, mockConverter);
        // THEN
        assertEquals(expected, actual, "OffsetTimeConversions.toString should format the OffsetTime using ISO_OFFSET_TIME");
    }

    @Test
    void toStringWithNullArgumentThrowsNullPointerException() {
        // GIVEN
        Object nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetTimeConversions.toString(nullObject, mockConverter), "Calling toString with a null source should throw NullPointerException");
    }

    @Test
    void toStringWithIncorrectTypeThrowsClassCastException() {
        // GIVEN
        Object notAnOffsetTime = "2023-01-01T12:00:00Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetTimeConversions.toString(notAnOffsetTime, mockConverter), "Calling toString with a non‑OffsetTime source should throw ClassCastException");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("validConversionProvider")
    void toString_ValidConversions(OffsetTime from, String expected, String description) {
        // WHEN
        String actual = OffsetTimeConversions.toString(from, mockConverter);
        // THEN
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("exceptionProvider")
    void toString_ExceptionScenarios(Object from, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> OffsetTimeConversions.toString(from, mockConverter), description);
    }
}
