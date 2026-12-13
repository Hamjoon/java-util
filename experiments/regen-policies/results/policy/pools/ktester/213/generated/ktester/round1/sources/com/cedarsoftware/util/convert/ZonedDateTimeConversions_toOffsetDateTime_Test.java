package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toOffsetDateTime_Test {

    /**
     * Converter instance used for the tests – it is not actually used by the method
     * under test, but the signature requires it.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Supplies the data described in the JSON test‑case document.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Europe/Paris – standard time (UTC+01:00)
        Arguments.of(ZonedDateTime.of(2023, 1, 1, 10, 15, 30, 0, ZoneId.of("Europe/Paris")), OffsetDateTime.of(LocalDateTime.of(2023, 1, 1, 10, 15, 30), ZoneOffset.ofHours(1)), "Valid ZonedDateTime in Europe/Paris (UTC+01:00) should be converted to an OffsetDateTime with +01:00"), // America/New_York – daylight‑saving time (UTC‑04:00)
        Arguments.of(ZonedDateTime.of(2023, 7, 15, 8, 0, 0, 0, ZoneId.of("America/New_York")), OffsetDateTime.of(LocalDateTime.of(2023, 7, 15, 8, 0, 0), ZoneOffset.ofHours(-4)), "Valid ZonedDateTime in America/New_York during DST (UTC‑04:00) should be converted to an OffsetDateTime with -04:00"), // UTC
        Arguments.of(ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC")), OffsetDateTime.of(LocalDateTime.of(2022, 12, 31, 23, 59, 59), ZoneOffset.UTC), "UTC ZonedDateTime should be converted to an OffsetDateTime with UTC offset"), // Asia/Kathmandu – non‑hour offset (UTC+05:45)
        Arguments.of(ZonedDateTime.of(2023, 3, 10, 12, 0, 0, 0, ZoneId.of("Asia/Kathmandu")), OffsetDateTime.of(LocalDateTime.of(2023, 3, 10, 12, 0, 0), ZoneOffset.ofHoursMinutes(5, 45)), "ZonedDateTime with a non‑hour offset (UTC+05:45) should preserve the offset"), // America/Caracas – negative minute offset (UTC‑04:30)
        Arguments.of(ZonedDateTime.of(2023, 2, 20, 15, 30, 0, 0, ZoneId.of("America/Caracas")), OffsetDateTime.of(LocalDateTime.of(2023, 2, 20, 15, 30, 0), ZoneOffset.ofHoursMinutes(-4, -30)), "ZonedDateTime with a negative minute offset (UTC‑04:30) should be converted correctly"), // Fixed ZoneOffset +02:30
        Arguments.of(ZonedDateTime.of(2023, 5, 5, 9, 45, 15, 0, ZoneOffset.ofHoursMinutes(2, 30)), OffsetDateTime.of(LocalDateTime.of(2023, 5, 5, 9, 45, 15), ZoneOffset.ofHoursMinutes(2, 30)), "ZonedDateTime with a fixed ZoneOffset (+02:30) should retain the same offset"), // Europe/London – DST period with nanosecond precision (BST, UTC+01:00)
        Arguments.of(ZonedDateTime.of(2023, 10, 29, 1, 30, 45, 123_456_789, ZoneId.of("Europe/London")), OffsetDateTime.of(LocalDateTime.of(2023, 10, 29, 1, 30, 45, 123_456_789), ZoneOffset.ofHours(1)), "ZonedDateTime with nanoseconds during DST (BST) should preserve nanoseconds and offset"));
    }

    @Test
    @DisplayName("toOffsetDateTime returns correct OffsetDateTime for a UTC ZonedDateTime")
    void testToOffsetDateTime_Utc() {
        // given
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneId.of("UTC"));
        // when
        OffsetDateTime result = ZonedDateTimeConversions.toOffsetDateTime(zdt, converter);
        // then
        OffsetDateTime expected = zdt.toOffsetDateTime();
        assertEquals(expected, result, "The OffsetDateTime should match the ZonedDateTime's offset version");
    }

    @Test
    @DisplayName("toOffsetDateTime returns correct OffsetDateTime for a non‑UTC zone")
    void testToOffsetDateTime_NonUtc() {
        // given
        // typically UTC‑04:00 in May (EDT)
        ZoneId zone = ZoneId.of("America/New_York");
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 8, 15, 0, 0, zone);
        // when
        OffsetDateTime result = ZonedDateTimeConversions.toOffsetDateTime(zdt, converter);
        // then
        OffsetDateTime expected = zdt.toOffsetDateTime();
        assertEquals(expected, result, "OffsetDateTime must preserve the instant and the zone offset");
        assertEquals(zdt.getOffset(), result.getOffset(), "The offset of the result should be the same as the original ZonedDateTime's offset");
    }

    @Test
    @DisplayName("toOffsetDateTime throws ClassCastException when source is not a ZonedDateTime")
    void testToOffsetDateTime_InvalidSource() {
        // given
        Object notZdt = "2023-05-10T12:30:45Z";
        // when / then
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toOffsetDateTime(notZdt, converter), "A non‑ZonedDateTime source should cause a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    @DisplayName("toOffsetDateTime converts various ZonedDateTime instances correctly")
    void testToOffsetDateTime_ValidCases(ZonedDateTime source, OffsetDateTime expected, String description) {
        // when
        OffsetDateTime result = ZonedDateTimeConversions.toOffsetDateTime(source, converter);
        // then
        assertEquals(expected, result, description);
    }

    @Test
    @DisplayName("toOffsetDateTime throws NullPointerException when source is null")
    void testToOffsetDateTime_NullSource() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toOffsetDateTime(nullSource, converter), "Passing null as the source should result in a NullPointerException");
    }

    @Test
    @DisplayName("toOffsetDateTime works with a non‑null Converter (including a throwing mock)")
    void testToOffsetDateTime_WithThrowingConverter() {
        // given a normal ZonedDateTime
        ZonedDateTime source = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        // and a mock Converter that throws on any method call (should never be invoked)
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be used");
        });
        // when
        OffsetDateTime result = ZonedDateTimeConversions.toOffsetDateTime(source, throwingConverter);
        // then
        OffsetDateTime expected = OffsetDateTime.of(LocalDateTime.of(2022, 12, 31, 23, 59, 59), ZoneOffset.UTC);
        assertEquals(expected, result, "Even with a throwing Converter, conversion must succeed and ignore the Converter");
    }
}