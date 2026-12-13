package com.cedarsoftware.util;

import java.time.Instant;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class UniqueIdGenerator_getInstant19_Test {

    /**
     * Provides a stream of valid {@code uniqueId19} values together with the
     * expected ISO‑8601 {@link Instant} string.
     *
     * The expected instant is calculated as:
     * <pre>
     *   Instant.ofEpochMilli(uniqueId19 / 1_000_000)
     * </pre>
     */
    private static Stream<Arguments> positiveCases() {
        return Stream.of(// Zero maps to the epoch instant.
        Arguments.of(0L, "1970-01-01T00:00:00Z"), // Values < 1_000_000 truncate to 0 ms → epoch.
        Arguments.of(1L, "1970-01-01T00:00:00Z"), // Typical small positive value.
        Arguments.of(1234567890L, "1970-01-01T00:20:34.567Z"), // Just below one million microseconds → epoch.
        Arguments.of(999_999L, "1970-01-01T00:00:00Z"), // Exactly one million microseconds → 1 ms after epoch.
        Arguments.of(1_000_000L, "1970-01-01T00:00:00.001Z"), // One microsecond above one million still yields 1 ms.
        Arguments.of(1_000_001L, "1970-01-01T00:00:00.001Z"), // Two million minus one microsecond → still 1 ms.
        Arguments.of(1_999_999L, "1970-01-01T00:00:00.001Z"), // Exactly two million microseconds → 2 ms.
        Arguments.of(2_000_000L, "1970-01-01T00:00:00.002Z"), // Max 32‑bit signed int value.
        Arguments.of(2_147_483_647L, "1970-01-01T00:00:02.147Z"), // Very large value (max long) – far‑future instant.
        Arguments.of(Long.MAX_VALUE, "292278994-08-17T07:12:55.807Z"));
    }

    /**
     * Provides a stream of negative {@code uniqueId19} values that must trigger
     * an {@link IllegalArgumentException}.
     */
    private static Stream<Arguments> negativeCases() {
        return Stream.of(Arguments.of(-1L), // -9_223_372_036_854_775_808
        Arguments.of(Long.MIN_VALUE));
    }

    /**
     * Verify that a positive {@code uniqueId19} is correctly converted to an {@link Instant}.
     * The conversion logic is {@code Instant.ofEpochMilli(uniqueId19 / 1_000_000)}.
     */
    @Test
    void shouldReturnInstantForPositiveUniqueId19() {
        // Arrange: a deterministic positive value
        // arbitrary positive number
        long uniqueId19 = 1_638_000_123_456_789L;
        // Expected instant: epoch milli is uniqueId19 divided by 1,000,000
        long expectedEpochMilli = uniqueId19 / 1_000_000L;
        Instant expectedInstant = Instant.ofEpochMilli(expectedEpochMilli);
        // Act
        Instant actualInstant = UniqueIdGenerator.getInstant19(uniqueId19);
        // Assert
        assertEquals(expectedInstant, actualInstant, "The Instant returned by getInstant19 should correspond to uniqueId19 divided by 1,000,000 milliseconds.");
    }

    /**
     * Verify that a negative {@code uniqueId19} causes an {@link IllegalArgumentException}
     * to be thrown, as required by the method contract.
     */
    @Test
    void shouldThrowExceptionWhenUniqueId19IsNegative() {
        long negativeId = -12345L;
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> UniqueIdGenerator.getInstant19(negativeId), "Calling getInstant19 with a negative value must throw IllegalArgumentException.");
        assertTrue(thrown.getMessage().contains("Invalid uniqueId19"), "Exception message should indicate that the uniqueId19 value is invalid.");
    }

    /**
     * Verifies that a positive {@code uniqueId19} is correctly converted to an {@link Instant}.
     *
     * @param uniqueId19   the input ID
     * @param expectedIso  the expected ISO‑8601 representation of the resulting instant
     */
    @ParameterizedTest(name = "uniqueId19={0} → {1}")
    @MethodSource("positiveCases")
    void shouldConvertPositiveUniqueId19ToInstant(long uniqueId19, String expectedIso) {
        // Arrange
        Instant expected = Instant.parse(expectedIso);
        // Act
        Instant actual = UniqueIdGenerator.getInstant19(uniqueId19);
        // Assert
        assertEquals(expected, actual, () -> "Instant for uniqueId19=" + uniqueId19 + " should be " + expectedIso);
    }
}
