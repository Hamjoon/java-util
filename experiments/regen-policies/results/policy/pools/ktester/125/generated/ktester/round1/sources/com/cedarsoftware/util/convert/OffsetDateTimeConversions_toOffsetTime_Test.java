package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toOffsetTime_Test {

    /**
     * A shared {@link Converter} instance – the method under test does not use it, but a real instance avoids
     *  any unexpected {@code NullPointerException} inside the conversion framework.
     */
    private static Converter converter;

    /**
     * Simple dummy implementation – behaves exactly like a regular {@link Converter}
     *  but makes the test data more expressive.
     */
//     private static class DummyConverter extends Converter {

        DummyConverter() {
//             super(new ConverterOptions());
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // No real Converter is needed – the conversion method does not depend on it.
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// ---- Valid conversions (two cases) ----
        Arguments.of(OffsetDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000, ZoneOffset.ofHours(2)), null, OffsetTime.of(14, 30, 45, 123_000_000, ZoneOffset.ofHours(2))), Arguments.of(OffsetDateTime.of(2020, 12, 31, 23, 59, 59, 999_999_999, ZoneOffset.ofHoursMinutes(-5, -30)), null, OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.ofHoursMinutes(-5, -30))), // ---- Extreme offsets ----
        Arguments.of(// +18:00
        OffsetDateTime.of(2024, 1, 1, 12, 0, 0, 0, ZoneOffset.ofHours(18)), null, OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(18))), Arguments.of(// -18:00
        OffsetDateTime.of(2024, 1, 1, 12, 0, 0, 0, ZoneOffset.ofHoursMinutes(-18, 0)), null, OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHoursMinutes(-18, 0))), // ---- Nanosecond boundaries ----
        Arguments.of(OffsetDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneOffset.UTC), null, OffsetTime.of(14, 30, 45, 0, ZoneOffset.UTC)), Arguments.of(OffsetDateTime.of(2023, 5, 17, 14, 30, 45, 999_999_999, ZoneOffset.UTC), null, OffsetTime.of(14, 30, 45, 999_999_999, ZoneOffset.UTC)), // ---- Zero offset (UTC) ----
        Arguments.of(OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 123_456_789, ZoneOffset.UTC), null, OffsetTime.of(23, 59, 59, 123_456_789, ZoneOffset.UTC)));
    }

    private static Stream<Arguments> provideExceptionScenarios() {
        return Stream.of(// Null source
        Arguments.of(null, null, NullPointerException.class), // Incompatible type (String)
        Arguments.of("2023-05-17T14:30:45+02:00", null, ClassCastException.class));
    }

    @Test
    void toOffsetTime_WithValidOffsetDateTime_ReturnsEquivalentOffsetTime() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(// year
        2023, // month
        5, // day
        10, // hour
        15, // minute
        30, // second
        45, 123_000_000, ZoneOffset.ofHoursMinutes(2, 30));
        OffsetTime expected = source.toOffsetTime();
        // WHEN
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(source, converter);
        // THEN
        assertEquals(expected, actual, "The returned OffsetTime should match the source OffsetDateTime's time and offset");
    }

    @Test
    void toOffsetTime_WithNullSource_ThrowsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toOffsetTime(source, converter), "Passing null should result in a NullPointerException because the method casts the argument");
    }

    @Test
    void toOffsetTime_WithInvalidType_ThrowsClassCastException() {
        // GIVEN
        String notAnOffsetDateTime = "2023-01-01T12:00:00Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toOffsetTime(notAnOffsetDateTime, converter), "Passing a non‑OffsetDateTime object should result in a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0} → {2}")
    @MethodSource("provideSuccessfulConversions")
    void toOffsetTime_SuccessfulConversion(OffsetDateTime from, Converter conv, OffsetTime expected) {
        // WHEN
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(from, conv);
        // THEN
        assertEquals(expected, actual, () -> "Expected OffsetTime " + expected + " but got " + actual);
    }

    @ParameterizedTest(name = "[{index}] from={0} expects {2}")
    @MethodSource("provideExceptionScenarios")
    void toOffsetTime_ExceptionalCases(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toOffsetTime(from, conv), () -> "Expected exception " + expectedException.getSimpleName() + " when converting " + from);
    }
}