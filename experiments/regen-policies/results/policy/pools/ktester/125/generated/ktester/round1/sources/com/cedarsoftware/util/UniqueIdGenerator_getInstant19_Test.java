package com.cedarsoftware.util;

import java.time.Instant;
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
        return Stream.of(Arguments.of(0L), Arguments.of(1L), Arguments.of(1234567890L), Arguments.of(999_999L), Arguments.of(1_000_000L), Arguments.of(1_000_001L), Arguments.of(1_999_999L), Arguments.of(2_000_000L), Arguments.of(2_147_483_647L), Arguments.of(Long.MAX_VALUE));
    }

    /**
     * Provides a stream of negative {@code uniqueId19} values that must trigger
     * an {@link IllegalArgumentException}.
     */
    private static Stream<Arguments> negativeCases() {
        return Stream.of(Arguments.of(-1L), Arguments.of(Long.MIN_VALUE));
    }

    /**
     * Verify that a positive {@code uniqueId19} is correctly converted to an {@link Instant}.
     * The conversion logic is {@code Instant.ofEpochMilli(uniqueId19 / 1_000_000)}.
     */
    @Test
    void shouldReturnInstantForPositiveUniqueId19() {
        // Arrange: a deterministic positive number
        long uniqueId19 = 1_638_000_123_456_789L;
        long expectedEpochMilli = uniqueId19 / 1_000_000L;
        Instant expectedInstant = Instant.ofEpochMilli(expectedEpochMilli);
        // Act
        Instant actualInstant = UniqueIdGenerator.getInstant19(uniqueId19);
        // Assert
        assertEquals(expectedInstant, actualInstant, "The Instant returned by getInstant19 should correspond to uniqueId19 divided by 1_000_000 milliseconds.");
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
        // Expected instant based on the documented conversion rule
        Instant expected = Instant.ofEpochMilli(uniqueId19 / 1_000_000L);
        // Act
        Instant actual = UniqueIdGenerator.getInstant19(uniqueId19);
        // Assert
        assertEquals(expected, actual, () -> "Instant for uniqueId19=" + uniqueId19 + " should be " + expected);
    }
}
