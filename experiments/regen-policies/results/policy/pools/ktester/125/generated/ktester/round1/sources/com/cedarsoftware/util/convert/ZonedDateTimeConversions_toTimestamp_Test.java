package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
// <-- added
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toTimestamp_Test {

    // not used by the method but required by the signature
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use a Mockito mock instead of trying to instantiate an abstract ConverterOptions.
        converter = Mockito.mock(Converter.class);
    }

    private static Stream<Arguments> provideNormalConversions() {
        return Stream.of(Arguments.of("Converts a standard UTC ZonedDateTime with zero nanoseconds to the equivalent Timestamp.", ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC")), Timestamp.valueOf("2023-05-10 15:30:45.0")));
    }

    private static Stream<Arguments> provideDifferentZoneConversions() {
        return Stream.of(Arguments.of("America/New_York (UTC‑4 at the given date) should map to UTC Timestamp 2023-03-15 16:00:00.0", ZonedDateTime.of(2023, 3, 15, 12, 0, 0, 0, ZoneId.of("America/New_York")), Timestamp.valueOf("2023-03-15 16:00:00.0")), Arguments.of("Asia/Tokyo (UTC+9) should map to UTC Timestamp 2023-12-25 14:30:00.0", ZonedDateTime.of(2023, 12, 25, 23, 30, 0, 0, ZoneId.of("Asia/Tokyo")), Timestamp.valueOf("2023-12-25 14:30:00.0")));
    }

    private static Stream<Arguments> provideNanosecondPrecision() {
        return Stream.of(Arguments.of("Ensures that nanosecond part (987,654,321) is preserved in the resulting Timestamp.", ZonedDateTime.of(2022, 1, 1, 0, 0, 0, 987_654_321, ZoneId.of("UTC")), Timestamp.valueOf("2022-01-01 00:00:00.987654321")));
    }

    private static Stream<Arguments> provideBeforeEpoch() {
        return Stream.of(Arguments.of("Converts a ZonedDateTime representing a date before the Unix epoch and verifies correct handling.", ZonedDateTime.of(1960, 7, 20, 8, 30, 15, 250_000_000, ZoneId.of("UTC")), Timestamp.valueOf("1960-07-20 08:30:15.250")));
    }

    private static Stream<Arguments> provideInvalidTypes() {
        return Stream.of(Arguments.of("Passing a String instead of ZonedDateTime should cause a ClassCastException.", "2023-05-10T15:30:45Z"), Arguments.of("Passing a java.util.Date object triggers a ClassCastException because the method expects ZonedDateTime.", java.util.Date.from(java.time.Instant.now())), Arguments.of("Passing an Integer leads to a ClassCastException.", 12345));
    }

    @Test
    void toTimestamp_ValidZonedDateTime_ReturnsCorrectTimestamp() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(// year
        2023, // month
        5, // day
        10, // hour
        15, // minute
        30, // second
        45, // nanosecond
        123_000_000, ZoneId.of("UTC"));
        Timestamp expected = Timestamp.from(zdt.toInstant());
        // WHEN
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(zdt, converter);
        // THEN
        assertEquals(expected, actual, "Timestamp produced from ZonedDateTime should match expected value");
    }

    @Test
    void toTimestamp_NullInput_ThrowsNullPointerException() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toTimestamp(from, converter), "Passing null should result in NullPointerException because the method dereferences the cast value");
    }

    @Test
    void toTimestamp_WrongType_ThrowsClassCastException() {
        // GIVEN
        Object from = "not a ZonedDateTime";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toTimestamp(from, converter), "Passing an object that is not a ZonedDateTime should cause a ClassCastException");
    }

    /**
     * Normal conversion test – zero nanoseconds, UTC zone.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNormalConversions")
    void testToTimestampNormal(String description, ZonedDateTime input, Timestamp expected) {
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(input, converter);
        assertEquals(expected, actual, description);
    }

    /**
     * Conversions from different time‑zones – the resulting Timestamp must represent the same instant in UTC.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideDifferentZoneConversions")
    void testToTimestampDifferentZones(String description, ZonedDateTime input, Timestamp expected) {
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(input, converter);
        assertEquals(expected, actual, description);
    }

    /**
     * Verify that nanosecond precision is retained.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNanosecondPrecision")
    void testToTimestampNanosecondPrecision(String description, ZonedDateTime input, Timestamp expected) {
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(input, converter);
        assertEquals(expected, actual, description);
        // Additional check: the nanosecond component matches exactly
        assertEquals(expected.getNanos(), actual.getNanos(), "Nanosecond component should be preserved");
    }

    /**
     * Conversion for a date before the Unix epoch (1970‑01‑01).
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideBeforeEpoch")
    void testToTimestampBeforeEpoch(String description, ZonedDateTime input, Timestamp expected) {
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(input, converter);
        assertEquals(expected, actual, description);
    }

    /**
     * The method should ignore the supplied {@link Converter}; this test passes a custom instance.
     */
    @Test
    void testToTimestampWithCustomConverterIgnored() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2024, 2, 29, 12, 0, 0, 0, ZoneId.of("UTC"));
        Timestamp expected = Timestamp.valueOf("2024-02-29 12:00:00.0");
        // Create a dummy Converter mock – it will not be used by the target method.
        Converter customConverter = Mockito.mock(Converter.class);
        // WHEN
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(zdt, customConverter);
        // THEN
        assertEquals(expected, actual, "Method must ignore the Converter argument and produce correct Timestamp");
    }

    /**
     * Invalid input types should cause a {@link ClassCastException}.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideInvalidTypes")
    void testToTimestampInvalidType(String description, Object input) {
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toTimestamp(input, converter), description);
    }
}
