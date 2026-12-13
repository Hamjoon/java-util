package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.time.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toTimestamp_Test {

    @Mock
    private Converter // Converter is not used by the method but required by signature
    mockConverter;

    // -------------------------------------------------------------------------
    private static final Converter THROWING_CONVERTER = Mockito.mock(Converter.class, invocation -> {
        throw new RuntimeException("Converter should not be called");
    });

    /**
     * Provides a stream of arguments for successful conversion tests.
     * Each argument contains:
     *   1. A human‑readable description (used as test name).
     *   2. The {@link ZonedDateTime} to convert.
     *   3. The {@link Converter} instance (null, mock, or throwing).
     *   4. The expected {@link Timestamp} expressed as a {@code Timestamp.valueOf} string.
     */
    private static Stream<Arguments> provideValidZonedDateTimeCases() {
        return Stream.of(// UTC – straightforward case
        arguments("Converts a valid ZonedDateTime (UTC) to the corresponding java.sql.Timestamp.", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneId.of("UTC")), null, "2023-05-15 10:30:45.123"), // Null converter – method should ignore it
        arguments("Null converter should not affect conversion (America/New_York UTC‑4).", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("America/New_York")), null, "2023-05-15 14:30:45.0"), // Positive offset (Asia/Tokyo, UTC+9) – instant moves back 9 h
        arguments("Asia/Tokyo positive offset conversion.", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("Asia/Tokyo")), null, "2023-05-15 01:30:45.0"), // Nanosecond precision beyond milliseconds
        arguments("Nanosecond precision beyond milliseconds preserved.", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_456_789, ZoneId.of("UTC")), null, "2023-05-15 10:30:45.123456789"), // Epoch instant (1970‑01‑01T00:00:00Z)
        arguments("Epoch instant conversion.", ZonedDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC")), null, "1970-01-01 00:00:00.0"), // Negative epoch second (one second before epoch)
        arguments("Negative epoch second conversion.", ZonedDateTime.ofInstant(Instant.ofEpochSecond(-1), ZoneId.of("UTC")), null, "1969-12-31 23:59:59.0"), // Far‑future date (year 3000)
        arguments("Far‑future date conversion.", ZonedDateTime.of(3000, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC")), null, "3000-01-01 00:00:00.0"), // Non‑standard offset (+05:30)
        arguments("Non‑standard offset (+05:30) conversion.", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.ofOffset("UTC", ZoneOffset.ofHoursMinutesSeconds(5, 30, 0))), null, "2023-05-15 05:00:45.0"), // Converter that throws – should be ignored
        arguments("Converter that throws should be ignored (Europe/Paris, UTC+2 in May).", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("Europe/Paris")), THROWING_CONVERTER, "2023-05-15 08:30:45.0"));
    }

    private static Stream<Arguments> provideOverflowCases() {
        return Stream.of(arguments("Year beyond maximum Timestamp (292,278,995‑01‑01).", ZonedDateTime.of(292_278_995, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"))), arguments("Year before minimum Timestamp (‑292,278,995‑01‑01).", ZonedDateTime.of(-292_278_995, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"))));
    }

    @Test
    void toTimestamp_WithValidZonedDateTime_ReturnsCorrectTimestamp() {
        // given
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000, ZoneId.of("UTC"));
        // when
        Timestamp ts = ZonedDateTimeConversions.toTimestamp(zdt, mockConverter);
        // then
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(zdt.toInstant().toEpochMilli(), ts.getTime(), "Timestamp epoch milliseconds should match the ZonedDateTime instant");
    }

    @Test
    void toTimestamp_WithNullInput_ThrowsNullPointerException() {
        // given
        Object nullInput = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toTimestamp(nullInput, mockConverter), "Calling toTimestamp with null should throw NullPointerException");
    }

    @Test
    void toTimestamp_WithInvalidType_ThrowsClassCastException() {
        // given
        Object notAZonedDateTime = "2023-05-17T12:34:56Z";
        // when / then
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toTimestamp(notAZonedDateTime, mockConverter), "Calling toTimestamp with a non‑ZonedDateTime object should throw ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideValidZonedDateTimeCases")
    void toTimestamp_Success(String description, ZonedDateTime from, Converter converter, String expectedTimestampString) {
        // Arrange
        Timestamp expected = Timestamp.valueOf(expectedTimestampString);
        // Act
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(from, converter);
        // Assert
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideOverflowCases")
    void toTimestamp_Overflow(String description, ZonedDateTime from) {
        // The java.sql.Timestamp class cannot represent instants outside its range.
        // The implementation under test delegates to Timestamp.from(Instant), which
        // throws IllegalArgumentException for such values.
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toTimestamp(from, null), description);
    }
}
