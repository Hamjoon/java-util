package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toOffsetDateTime_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// UTC – simple case
        Arguments.of("UTC zone (offset +00:00)", ZonedDateTime.of(2022, 1, 1, 12, 30, 45, 0, ZoneOffset.UTC), OffsetDateTime.of(2022, 1, 1, 12, 30, 45, 0, ZoneOffset.UTC)), // New York summer (DST) – offset -04:00
        Arguments.of("New York summer DST (offset -04:00)", ZonedDateTime.of(2022, 6, 15, 9, 15, 0, 0, ZoneId.of("America/New_York")), OffsetDateTime.of(2022, 6, 15, 9, 15, 0, 0, ZoneOffset.ofHours(-4))), // New York winter (standard) – offset -05:00
        Arguments.of("New York winter standard time (offset -05:00)", ZonedDateTime.of(2022, 12, 15, 9, 15, 0, 0, ZoneId.of("America/New_York")), OffsetDateTime.of(2022, 12, 15, 9, 15, 0, 0, ZoneOffset.ofHours(-5))), // Europe/Paris summer – offset +02:00
        Arguments.of("Paris summer DST (offset +02:00)", ZonedDateTime.of(2022, 6, 1, 12, 0, 0, 0, ZoneId.of("Europe/Paris")), OffsetDateTime.of(2022, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2))), // Asia/Kolkata – fixed offset +05:30
        Arguments.of("India Standard Time (offset +05:30)", ZonedDateTime.of(2022, 12, 1, 15, 45, 30, 0, ZoneId.of("Asia/Kolkata")), OffsetDateTime.of(2022, 12, 1, 15, 45, 30, 0, ZoneOffset.ofHoursMinutes(5, 30))), // Non‑standard half‑hour negative offset -03:30
        Arguments.of("Custom zone offset -03:30", ZonedDateTime.of(2022, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHoursMinutes(-3, -30)), OffsetDateTime.of(2022, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHoursMinutes(-3, -30))), // Nanosecond precision preservation
        Arguments.of("Nanosecond precision (123,456,789 ns)", ZonedDateTime.of(2022, 5, 10, 12, 34, 56, 123_456_789, ZoneId.of("UTC")), OffsetDateTime.of(2022, 5, 10, 12, 34, 56, 123_456_789, ZoneOffset.UTC)), // Non‑null converter should not affect result
        Arguments.of("Non‑null converter ignored", ZonedDateTime.of(2023, 3, 15, 8, 20, 0, 0, ZoneId.of("America/Los_Angeles")), OffsetDateTime.of(2023, 3, 15, 8, 20, 0, 0, ZoneOffset.ofHours(-8))));
    }

    @Test
    void toOffsetDateTime_WithZonedDateTime_ReturnsEquivalentOffsetDateTime() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_456_789, ZoneId.of("Europe/Paris"));
        // WHEN
        OffsetDateTime result = ZonedDateTimeConversions.toOffsetDateTime(zdt, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(zdt.toOffsetDateTime(), result, "The OffsetDateTime should be exactly the one derived from the original ZonedDateTime");
    }

    @Test
    void toOffsetDateTime_WithNull_ThrowsNullPointerException() {
        // GIVEN
        Object nullInput = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toOffsetDateTime(nullInput, mockConverter), "Casting a null to ZonedDateTime should result in NullPointerException");
    }

    @Test
    void toOffsetDateTime_WithNonZonedDateTime_ThrowsClassCastException() {
        // GIVEN
        Object notZdt = "I am not a ZonedDateTime";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toOffsetDateTime(notZdt, mockConverter), "Providing an object that is not a ZonedDateTime should cause ClassCastException");
    }

    /**
     * Test valid conversions for a range of zones, offsets and nanosecond values.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toOffsetDateTime_ValidConversions(String description, ZonedDateTime input, OffsetDateTime expected) {
        // The converter argument is deliberately set to null to reflect the test data.
        OffsetDateTime result = ZonedDateTimeConversions.toOffsetDateTime(input, null);
        assertEquals(expected, result, () -> "Conversion failed for case: " + description);
    }

    /**
     * Test that a {@code null} {@code from} argument triggers a {@link NullPointerException}.
     */
    @Test
    void toOffsetDateTime_NullFrom_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toOffsetDateTime(null, null), "Passing null as the source object must raise NullPointerException");
    }

    /**
     * Test that an incompatible type causes a {@link ClassCastException}.
     */
    @Test
    void toOffsetDateTime_InvalidType_ThrowsClassCastException() {
        Object notZdt = Integer.valueOf(42);
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toOffsetDateTime(notZdt, null), "Providing a non‑ZonedDateTime object must raise ClassCastException");
    }
}
