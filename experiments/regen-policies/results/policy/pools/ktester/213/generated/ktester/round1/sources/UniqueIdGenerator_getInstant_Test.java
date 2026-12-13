package com.cedarsoftware.util;

import java.time.Instant;
import org.junit.jupiter.api.*;
import static com.cedarsoftware.util.UniqueIdGenerator.getInstant;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class UniqueIdGenerator_getInstant_Test {

    /**
     * Provides a stream of arguments: {@code uniqueId} and the {@link Instant}
     * that {@code getInstant} is expected to return.
     *
     * <p>The data originates from the JSON test case description supplied with
     * the kata.  All values are expressed as {@link Instant} objects to avoid
     * string‑parsing in the test body.
     */
    private static Stream<Arguments> validInstantProvider() {
        return Stream.of(// ---- Valid inputs -------------------------------------------------
        // 0 → epoch
        Arguments.of(0L, Instant.ofEpochMilli(0L)), // 123456789 → 123456789 / 100_000 = 1234
        Arguments.of(123_456_789L, Instant.ofEpochMilli(1_234L)), // Long.MAX_VALUE → floor(Long.MAX_VALUE / 100_000) = 92_233_720_368_547
        Arguments.of(Long.MAX_VALUE, Instant.ofEpochMilli(92_233_720_368_547L)), // ---- Boundary division thresholds ---------------------------------
        // 99_999 → 0 (still before the first millisecond)
        Arguments.of(99_999L, Instant.ofEpochMilli(0L)), // 100_000 → 1
        Arguments.of(100_000L, Instant.ofEpochMilli(1L)), // 199_999 → 1 (integer division truncates)
        Arguments.of(199_999L, Instant.ofEpochMilli(1L)), // 200_000 → 2
        Arguments.of(200_000L, Instant.ofEpochMilli(2L)));
    }

    @Test
    @DisplayName("getInstant returns correct Instant for a valid positive uniqueId")
    void testGetInstantValid() {
        // Choose a fixed epoch millisecond value to make the test deterministic
        // corresponds to 2020‑09‑13T12:26:40Z
        long knownMillis = 1_600_000_000_000L;
        // the generator multiplies timestamp by 100_000
        long uniqueId = knownMillis * 100_000L;
        Instant expected = Instant.ofEpochMilli(knownMillis);
        Instant actual = getInstant(uniqueId);
        assertEquals(expected, actual, "Instant derived from uniqueId should match the original epoch millis");
    }

    @Test
    @DisplayName("getInstant throws IllegalArgumentException for a negative uniqueId")
    void testGetInstantNegativeThrows() {
        long negativeId = -1L;
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> getInstant(negativeId), "Calling getInstant with a negative uniqueId must throw IllegalArgumentException");
        assertTrue(thrown.getMessage().contains("Invalid uniqueId"), "Exception message should indicate that the uniqueId is invalid");
    }

    @ParameterizedTest(name = "uniqueId={0} → expected Instant={1}")
    @MethodSource("validInstantProvider")
    @DisplayName("getInstant returns expected Instant for a variety of valid uniqueIds")
    void testGetInstantVariousValidInputs(long uniqueId, Instant expected) {
        Instant actual = getInstant(uniqueId);
        assertEquals(expected, actual, () -> "For uniqueId=" + uniqueId + " expected " + expected + " but got " + actual);
    }
}