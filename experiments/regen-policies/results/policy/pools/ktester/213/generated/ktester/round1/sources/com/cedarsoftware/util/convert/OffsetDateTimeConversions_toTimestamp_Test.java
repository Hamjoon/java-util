package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toTimestamp_Test {

    @Mock
    private Converter // Converter is not used by the method but required for the signature
    mockConverter;

    /**
     * Successful conversion data (grouped under various JSON groups).
     */
    private static Stream<Arguments> successfulConversionProvider() {
        // Helper converters
        Converter nullConverter = null;
        Converter mockConv = Mockito.mock(Converter.class);
        return Stream.of(// Valid conversion – UTC
        Arguments.of("Valid conversion – UTC", OffsetDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneOffset.UTC), nullConverter, Timestamp.valueOf("2023-05-15 10:30:45.123")), // Valid conversion – negative offset, non‑null converter
        Arguments.of("Valid conversion – negative offset with non‑null converter", OffsetDateTime.of(1999, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHoursMinutes(-5, -30)), mockConv, Timestamp.from(OffsetDateTime.of(1999, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHoursMinutes(-5, -30)).toInstant())), // Positive offset conversion – whole hour
        Arguments.of("Positive offset conversion (+05:00)", OffsetDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(5)), nullConverter, Timestamp.from(OffsetDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(5)).toInstant())), // Positive offset conversion – hour and minute, non‑null converter
        Arguments.of("Positive offset conversion (+05:30) with non‑null converter", OffsetDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)), mockConv, Timestamp.from(OffsetDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)).toInstant())), // Zero nanoseconds
        Arguments.of("Zero nanoseconds", OffsetDateTime.of(2021, 1, 1, 12, 0, 0, 0, ZoneOffset.UTC), nullConverter, Timestamp.valueOf("2021-01-01 12:00:00.0")), // Maximum nanoseconds
        Arguments.of("Maximum nanoseconds", OffsetDateTime.of(2021, 1, 1, 12, 0, 0, 999_999_999, ZoneOffset.UTC), nullConverter, Timestamp.from(OffsetDateTime.of(2021, 1, 1, 12, 0, 0, 999_999_999, ZoneOffset.UTC).toInstant())), // Epoch start conversion
        Arguments.of("Epoch start conversion", OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC), nullConverter, Timestamp.from(Instant.EPOCH)), // Leap year date conversion
        Arguments.of("Leap year date conversion", OffsetDateTime.of(2020, 2, 29, 15, 45, 30, 500_000_000, ZoneOffset.UTC), nullConverter, Timestamp.from(OffsetDateTime.of(2020, 2, 29, 15, 45, 30, 500_000_000, ZoneOffset.UTC).toInstant())), // Far future date conversion
        Arguments.of("Far future date conversion (year 3000)", OffsetDateTime.of(3000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), nullConverter, Timestamp.from(OffsetDateTime.of(3000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant())), // Negative epoch (pre‑1970) conversion
        Arguments.of("Negative epoch conversion (1960‑07‑04)", OffsetDateTime.of(1960, 7, 4, 12, 0, 0, 0, ZoneOffset.UTC), nullConverter, Timestamp.from(OffsetDateTime.of(1960, 7, 4, 12, 0, 0, 0, ZoneOffset.UTC).toInstant())));
    }

    /**
     * Null‑input cases – expecting {@link NullPointerException}.
     */
    private static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of("Null 'from' argument with null converter", null, null), Arguments.of("Null 'from' argument with non‑null converter", null, Mockito.mock(Converter.class)));
    }

    /**
     * Invalid type cases – expecting {@link ClassCastException}.
     */
    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of("String instead of OffsetDateTime", "2023-05-15T10:30:45Z", null), Arguments.of("java.util.Date instance", new java.util.Date(), null));
    }

    /**
     * Out‑of‑range cases – expecting {@link IllegalArgumentException} from Timestamp.from.
     */
    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(Arguments.of("Instant.MAX via OffsetDateTime", OffsetDateTime.ofInstant(Instant.MAX, ZoneOffset.UTC), null), Arguments.of("Year beyond java.util.Date limit (292278995‑01‑01)", OffsetDateTime.of(292278995, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null));
    }

    @Test
    void toTimestamp_convertsOffsetDateTimeCorrectly() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000, ZoneOffset.ofHoursMinutes(2, 30));
        Timestamp expected = Timestamp.from(odt.toInstant());
        // WHEN
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, mockConverter);
        // THEN
        assertEquals(expected, actual, "Timestamp should match the instant of the supplied OffsetDateTime");
    }

    @Test
    void toTimestamp_nullInput_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toTimestamp(nullObj, mockConverter), "Calling toTimestamp with null should throw NullPointerException");
    }

    @Test
    void toTimestamp_wrongType_throwsClassCastException() {
        // GIVEN
        Object notAnOffsetDateTime = "2023-05-17T12:34:56+02:30";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toTimestamp(notAnOffsetDateTime, mockConverter), "Calling toTimestamp with a non‑OffsetDateTime should throw ClassCastException");
    }

    /**
     * Successful conversion cases – the method should return a {@link Timestamp}
     * equal to the one produced by {@code Timestamp.from(odt.toInstant())}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionProvider")
    void toTimestamp_successfulConversions(String description, OffsetDateTime from, Converter converter, Timestamp expected) {
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(from, converter);
        assertEquals(expected, actual, () -> "Failed conversion: " + description);
    }

    /**
     * Cases where the {@code from} argument is {@code null} – a
     * {@link NullPointerException} is expected.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullInputProvider")
    void toTimestamp_nullInput(String description, Object from, Converter converter) {
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toTimestamp(from, converter), () -> "Expected NullPointerException for: " + description);
    }

    /**
     * Cases where the supplied object is not an {@link OffsetDateTime} – a
     * {@link ClassCastException} is expected.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidTypeProvider")
    void toTimestamp_invalidType(String description, Object from, Converter converter) {
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toTimestamp(from, converter), () -> "Expected ClassCastException for: " + description);
    }

    /**
     * Cases that exceed the range supported by {@link Timestamp} – an
     * {@link IllegalArgumentException} is expected.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("outOfRangeProvider")
    void toTimestamp_outOfRange(String description, OffsetDateTime from, Converter converter) {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toTimestamp(from, converter), () -> "Expected IllegalArgumentException for: " + description);
    }
}
