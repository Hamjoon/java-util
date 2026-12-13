package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toDuration_Test {

    /**
     * A mock {@link Converter}. The method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us via the @Mock annotation.
        // Ensure the mock is reset before each test (good practice).
        reset(mockConverter);
    }

    /**
     * Provides a stream of arguments: each argument consists of a {@link Timestamp}
     * and the expected {@link Duration} result.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> validTimestampProvider() {
        // Epoch timestamp → zero duration
        Timestamp epochTs = Timestamp.valueOf("1970-01-01 00:00:00.0");
        Duration epochDur = Duration.ZERO;
        // After‑epoch timestamp
        Timestamp afterTs = Timestamp.valueOf("2023-03-15 12:30:45.123");
        Duration afterDur = Duration.between(Instant.EPOCH, afterTs.toInstant());
        // Before‑epoch timestamp (negative duration)
        Timestamp beforeTs = Timestamp.valueOf("1960-01-01 00:00:00.0");
        Duration beforeDur = Duration.between(Instant.EPOCH, beforeTs.toInstant());
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(epochTs, epochDur, "Timestamp exactly at the epoch should produce a zero Duration."), org.junit.jupiter.params.provider.Arguments.of(afterTs, afterDur, "Timestamp after the epoch should produce a positive Duration equal to the elapsed time since 1970‑01‑01T00:00:00Z."), org.junit.jupiter.params.provider.Arguments.of(beforeTs, beforeDur, "Timestamp before the epoch should produce a negative Duration representing the time before 1970‑01‑01T00:00:00Z."));
    }

    @Test
    void toDuration_returnsCorrectDurationForValidTimestamp() {
        // GIVEN
        // Create a Timestamp representing 2023‑01‑01T12:34:56.789Z
        Instant instant = Instant.parse("2023-01-01T12:34:56.789Z");
        Timestamp ts = Timestamp.from(instant);
        // WHEN
        Duration result = TimestampConversions.toDuration(ts, mockConverter);
        // THEN
        Duration expected = Duration.between(Instant.EPOCH, instant);
        assertEquals(expected, result, "Duration should represent the elapsed time since the epoch");
    }

    @Test
    void toDuration_throwsClassCastExceptionWhenInputIsNotTimestamp() {
        // GIVEN
        Object notATimestamp = "2023-01-01T00:00:00Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimestampConversions.toDuration(notATimestamp, mockConverter), "A non‑Timestamp input should cause a ClassCastException");
    }

    @Test
    void toDuration_throwsNullPointerExceptionWhenInputIsNull() {
        // GIVEN
        Object nullInput = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toDuration(nullInput, mockConverter), "A null input should cause a NullPointerException due to the cast");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validTimestampProvider")
    void toDuration_returnsExpectedDurationForValidTimestamps(Timestamp ts, Duration expected, String description) {
        // GIVEN – the Timestamp is supplied; the converter is irrelevant (null is fine)
        // WHEN
        Duration result = TimestampConversions.toDuration(ts, null);
        // THEN
        assertEquals(expected, result, description);
    }
}
