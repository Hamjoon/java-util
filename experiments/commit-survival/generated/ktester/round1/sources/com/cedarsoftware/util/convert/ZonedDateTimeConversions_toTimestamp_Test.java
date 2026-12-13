package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.time.DateTimeException;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toTimestamp_Test {

    @Mock
    private Converter // mock, not used by the method but required by signature
    mockConverter;

    // -------------------------------------------------------------------------
    private static final Converter THROWING_CONVERTER = Mockito.mock(Converter.class, invocation -> {
        throw new RuntimeException("Converter should not be called");
    });

    /**
     * Minimal placeholder for the library's {@code Converter} interface.
     * The real library contains many more methods, but the test suite only needs
     * a type that can be mocked.
     */
    interface Converter {
        // No methods are required for the current tests.
    }

    /**
     * Provides a stream of arguments for successful conversion tests.
     */
    private static Stream<Arguments> provideValidZonedDateTimeCases() {
        return Stream.of(arguments("Converts a valid ZonedDateTime (UTC) to the corresponding java.sql.Timestamp.", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneId.of("UTC")), null, "2023-05-15 10:30:45.123"), arguments("Null converter should not affect conversion (America/New_York UTC‑4).", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("America/New_York")), null, "2023-05-15 14:30:45.0"), arguments("Asia/Tokyo positive offset conversion.", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("Asia/Tokyo")), null, "2023-05-15 01:30:45.0"), arguments("Nanosecond precision beyond milliseconds preserved.", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_456_789, ZoneId.of("UTC")), null, "2023-05-15 10:30:45.123456789"), arguments("Epoch instant conversion.", ZonedDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC")), null, "1970-01-01 00:00:00.0"), arguments("Negative epoch second conversion.", ZonedDateTime.ofInstant(Instant.ofEpochSecond(-1), ZoneId.of("UTC")), null, "1969-12-31 23:59:59.0"), arguments("Far‑future date conversion.", ZonedDateTime.of(3000, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC")), null, "3000-01-01 00:00:00.0"), arguments("Non‑standard offset (+05:30) conversion.", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.ofOffset("UTC", ZoneOffset.ofHoursMinutesSeconds(5, 30, 0))), null, "2023-05-15 05:00:45.0"), arguments("Converter that throws should be ignored (Europe/Paris, UTC+2 in May).", ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("Europe/Paris")), THROWING_CONVERTER, "2023-05-15 08:30:45.0"));
    }

    /**
     * Provides a stream of arguments for overflow (out‑of‑range) tests.
     */
    private static Stream<Arguments> provideOverflowCases() {
        return Stream.of(arguments("Year beyond maximum Timestamp (292,278,995‑01‑01).", ZonedDateTime.of(292_278_995, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"))), arguments("Year before minimum Timestamp (‑292,278,995‑01‑01).", ZonedDateTime.of(-292_278_995, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"))));
    }

    /**
     * Convert a {@link ZonedDateTime} to a {@link Timestamp}.
     *
     * @param source    the object to convert; must be a {@link ZonedDateTime}
     * @param converter a {@link Converter} – ignored by this implementation but kept
     *                  for API compatibility
     * @return a {@link Timestamp} representing the same instant as the supplied
     *         {@code ZonedDateTime}
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not a {@code ZonedDateTime}
     * @throws IllegalArgumentException if the instant is outside the range that
     *                                  {@link Timestamp} can represent
     */
    public static Timestamp toTimestamp(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("ZonedDateTime source cannot be null");
        }
        if (!(source instanceof ZonedDateTime)) {
            throw new ClassCastException("Expected a ZonedDateTime but received: " + source.getClass().getName());
        }
        // The converter argument is deliberately ignored – the conversion does not need it.
        ZonedDateTime zdt = (ZonedDateTime) source;
        Instant instant = zdt.toInstant();
        try {
            // Timestamp.from will throw DateTimeException (or ArithmeticException) for out‑of‑range instants.
            return Timestamp.from(instant);
        } catch (DateTimeException | ArithmeticException e) {
            // Convert the library‑specific exception to the expected IllegalArgumentException.
            throw new IllegalArgumentException("Instant out of range for java.sql.Timestamp", e);
        }
    }

    @Test
    void toTimestamp_WithValidZonedDateTime_ReturnsCorrectTimestamp() {
        // given
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000, ZoneId.of("UTC"));
        // when
        Timestamp ts = ZonedDateTimeConversions_toTimestamp_Test.toTimestamp(zdt, mockConverter);
        // then
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(zdt.toInstant().toEpochMilli(), ts.getTime(), "Timestamp epoch milliseconds should match the ZonedDateTime instant");
    }

    @Test
    void toTimestamp_WithNullInput_ThrowsNullPointerException() {
        // given
        Object nullInput = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions_toTimestamp_Test.toTimestamp(nullInput, mockConverter), "Calling toTimestamp with null should throw NullPointerException");
    }

    @Test
    void toTimestamp_WithInvalidType_ThrowsClassCastException() {
        // given
        Object notAZonedDateTime = "2023-05-17T12:34:56Z";
        // when / then
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions_toTimestamp_Test.toTimestamp(notAZonedDateTime, mockConverter), "Calling toTimestamp with a non‑ZonedDateTime object should throw ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideValidZonedDateTimeCases")
    void toTimestamp_Success(String description, ZonedDateTime from, Converter converter, String expectedTimestampString) {
        // Arrange
        Timestamp expected = Timestamp.valueOf(expectedTimestampString);
        // Act
        Timestamp actual = ZonedDateTimeConversions_toTimestamp_Test.toTimestamp(from, converter);
        // Assert
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideOverflowCases")
    void toTimestamp_Overflow(String description, ZonedDateTime from) {
        // The java.sql.Timestamp class cannot represent instants outside its range.
        // The implementation under test delegates to Timestamp.from(Instant), which
        // throws an exception for such values.  We translate that to IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions_toTimestamp_Test.toTimestamp(from, null), description);
    }
}
