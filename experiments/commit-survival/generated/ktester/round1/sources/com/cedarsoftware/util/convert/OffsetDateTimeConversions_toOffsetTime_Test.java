package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toOffsetTime_Test {

    @Mock
    private Converter // Converter is not used by the method but must be supplied
    mockConverter;

    // It simply extends the concrete Converter class.
//     private static class DummyConverter extends Converter {
        // No behaviour required for these tests.
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Positive hour offset
        Arguments.of(OffsetDateTime.of(2023, 5, 17, 10, 15, 30, 0, ZoneOffset.ofHours(2)), OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(2)), "Converts a normal OffsetDateTime with positive hour offset to the corresponding OffsetTime."), // Maximum nanosecond value with negative hour‑minute offset
        Arguments.of(OffsetDateTime.of(2023, 12, 31, 23, 59, 59, 999_999_999, ZoneOffset.ofHoursMinutes(-5, -30)), OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.ofHoursMinutes(-5, -30)), "Handles maximum nanosecond value and a negative hour‑minute offset."), // Epoch instant (UTC)
        Arguments.of(OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), "Converts the epoch Instant (00:00 UTC) to OffsetTime."), // Zero offset (UTC)
        Arguments.of(OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), "Conversion of an OffsetDateTime that uses the UTC offset should yield an OffsetTime with the same time fields and UTC offset."), // Maximum positive offset (+18:00)
        Arguments.of(OffsetDateTime.of(2022, 6, 30, 12, 30, 45, 123_456_789, ZoneOffset.ofHoursMinutes(18, 0)), OffsetTime.of(12, 30, 45, 123_456_789, ZoneOffset.ofHoursMinutes(18, 0)), "Ensures that the conversion works with the highest positive ZoneOffset allowed by Java (+18:00)."), // Maximum negative offset (-18:00)
        Arguments.of(OffsetDateTime.of(2022, 6, 30, 12, 30, 45, 123_456_789, ZoneOffset.ofHoursMinutes(-18, 0)), OffsetTime.of(12, 30, 45, 123_456_789, ZoneOffset.ofHoursMinutes(-18, 0)), "Ensures that the conversion works with the most negative ZoneOffset allowed by Java (-18:00)."), // Offset with seconds component
        Arguments.of(OffsetDateTime.of(2023, 3, 15, 8, 45, 12, 0, ZoneOffset.ofHoursMinutesSeconds(5, 30, 15)), OffsetTime.of(8, 45, 12, 0, ZoneOffset.ofHoursMinutesSeconds(5, 30, 15)), "Verifies that offsets containing a seconds component are preserved during conversion."), // Null converter argument – method should ignore it
        Arguments.of(OffsetDateTime.of(2024, 2, 29, 14, 0, 0, 0, ZoneOffset.ofHours(3)), OffsetTime.of(14, 0, 0, 0, ZoneOffset.ofHours(3)), "The converter parameter is not used; passing null should not affect the conversion result."));
    }

    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(Arguments.of("2023-05-17T10:15:30+02:00", "Providing a non‑OffsetDateTime (String) should result in ClassCastException."));
    }

    @Test
    void toOffsetTime_returnsCorrectOffsetTime() {
        // given
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));
        OffsetTime expected = offsetDateTime.toOffsetTime();
        // when
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(offsetDateTime, mockConverter);
        // then
        assertEquals(expected, actual, "The returned OffsetTime should match the one derived from the source OffsetDateTime");
    }

    @Test
    void toOffsetTime_nullInput_throwsNullPointerException() {
        // given
        Object nullInput = null;
        // when / then
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toOffsetTime(nullInput, mockConverter), "Calling toOffsetTime with a null source should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toOffsetTime_validConversions(OffsetDateTime from, OffsetTime expected, String description) {
        // Act
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(from, mockConverter);
        // Assert
        assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toOffsetTime_nullConverter_isIgnored() {
        OffsetDateTime source = OffsetDateTime.of(2024, 2, 29, 14, 0, 0, 0, ZoneOffset.ofHours(3));
        OffsetTime expected = OffsetTime.of(14, 0, 0, 0, ZoneOffset.ofHours(3));
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(source, null);
        assertEquals(expected, actual, "Null converter argument must not affect conversion");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidSourceProvider")
    void toOffsetTime_invalidSource_throwsClassCastException(Object invalidSource, String description) {
        // Act & Assert
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toOffsetTime(invalidSource, mockConverter), description);
    }
}