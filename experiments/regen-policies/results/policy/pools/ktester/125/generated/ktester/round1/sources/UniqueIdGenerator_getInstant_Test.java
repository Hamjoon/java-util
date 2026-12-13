package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.time.Instant;
import static com.cedarsoftware.util.UniqueIdGenerator.getInstant;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class UniqueIdGenerator_getInstant_Test {

    /**
     * Supplies a stream of arguments representing valid unique IDs and their
     * expected {@link Instant} values (as ISO‑8601 strings).
     *
     * The data mirrors the JSON test cases provided in the task description.
     */
    private static Stream<Arguments> provideValidUniqueIds() {
        // List of IDs to test – includes zero, small values, typical values,
        // and the two largest positive long values.
        long[] ids = { 0L, 1L, 99_999L, 100_000L, 100_001L, 123_456_789L, 1_000_000_000L, Long.MAX_VALUE, Long.MAX_VALUE - 1 };
        // Convert each ID to the expected ISO‑8601 string representation.
        return Arrays.stream(ids).mapToObj(id -> Arguments.of(id, Instant.ofEpochMilli(id / 100_000L).toString()));
    }

    /**
     * Verify that a positive unique ID is correctly transformed into an {@link Instant}.
     * The implementation divides the ID by 100 000 to obtain the epoch‑millisecond value.
     */
    @Test
    void shouldConvertPositiveUniqueIdToInstant() {
        // Arrange: pick a known epoch‑millisecond and construct a unique ID that
        // would yield that epoch when divided by 100 000.
        long epochMilli = 1_640_995_123_456L;
        // reverse the conversion logic
        long uniqueId = epochMilli * 100_000L;
        // Act
        Instant result = getInstant(uniqueId);
        // Assert
        assertNotNull(result, "Resulting Instant must not be null");
        assertEquals(epochMilli, result.toEpochMilli(), "Instant epoch milli should match the original timestamp");
    }

    /**
     * Verify that the method throws {@link IllegalArgumentException} for a negative ID.
     */
    @Test
    void shouldThrowExceptionForNegativeUniqueId() {
        // Arrange
        long negativeId = -1L;
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> getInstant(negativeId), "Calling getInstant with a negative ID should throw IllegalArgumentException");
        assertEquals("Invalid uniqueId: must be positive", ex.getMessage(), "Exception message should be as documented");
    }

    /**
     * Edge‑case test: the smallest positive ID (zero) is allowed and should map to the epoch.
     */
    @Test
    void shouldHandleZeroUniqueId() {
        // Arrange
        long zeroId = 0L;
        // Act
        Instant instant = getInstant(zeroId);
        // Assert
        assertEquals(Instant.EPOCH, instant, "Zero unique ID should map to the Unix epoch (1970‑01‑01T00:00:00Z)");
    }

    /**
     * Parameterized test that checks conversion of various positive IDs
     * (including zero and very large values) to the expected {@link Instant}.
     *
     * @param uniqueId          the input unique ID
     * @param expectedInstant   the ISO‑8601 string representation of the expected Instant
     */
    @ParameterizedTest(name = "uniqueId={0} ⇒ expectedInstant={1}")
    @MethodSource("provideValidUniqueIds")
    void shouldConvertUniqueIdToInstant(long uniqueId, String expectedInstant) {
        // Act
        Instant result = getInstant(uniqueId);
        // Assert
        assertNotNull(result, "Resulting Instant must not be null");
        Instant expected = Instant.parse(expectedInstant);
        assertEquals(expected, result, () -> String.format("uniqueId %d should map to %s but was %s", uniqueId, expectedInstant, result));
    }
}
