package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.Date;
import static com.cedarsoftware.util.UniqueIdGenerator.getDate19;
import static com.cedarsoftware.util.UniqueIdGenerator.getUniqueId19;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class UniqueIdGenerator_getDate19_Test {

    /**
     * Supplies the data for {@link #getDate19ProducesExpectedDate(long, String)}.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>The {@code uniqueId} to feed into {@code getDate19}.</li>
     *   <li>The expected UTC date/time in ISO‑8601 format.</li>
     * </ul>
     */
    private static Stream<Arguments> provideGetDate19Cases() {
        return Stream.of(// Zero input should produce the epoch start date.
        Arguments.of(0L, "1970-01-01T00:00:00.000Z"), // Typical positive value; verifies correct division by 1,000,000.
        Arguments.of(1_600_000_000_000L, "1970-01-01T00:26:40.000Z"), // Negative value just below zero; ensures sign is preserved after division.
        Arguments.of(-1_000_000L, "1969-12-31T23:59:59.999Z"), // Maximum long value; tests handling of very large timestamps without overflow.
        Arguments.of(Long.MAX_VALUE, "2262-04-11T23:47:16.854Z"), // Minimum long value; tests handling of very small (negative) timestamps without overflow.
        Arguments.of(Long.MIN_VALUE, "1677-09-21T00:12:43.146Z"), // Value just below 1,000,000 should truncate to 0 milliseconds, yielding the epoch start date.
        Arguments.of(999_999L, "1970-01-01T00:00:00.000Z"), // Value just above 1,000,000 should truncate to 1 millisecond.
        Arguments.of(1_000_001L, "1970-01-01T00:00:00.001Z"), // Negative value just above -1,000,000 truncates toward zero, resulting in epoch start date.
        Arguments.of(-999_999L, "1970-01-01T00:00:00.000Z"), // Negative value just below -1,000,000 truncates to -1 millisecond, producing the last millisecond of the previous day.
        Arguments.of(-1_000_001L, "1969-12-31T23:59:59.999Z"), // Large positive value that converts to exactly 25 minutes after epoch.
        Arguments.of(1_500_000_000_000L, "1970-01-01T00:25:00.000Z"), // Large negative value that converts to exactly 25 minutes before epoch.
        Arguments.of(-1_500_000_000_000L, "1969-12-31T23:35:00.000Z"), // Non‑multiple of 1,000,000 to ensure integer division drops remainder; expected 1,234,567 ms after epoch.
        Arguments.of(1_234_567_890_123L, "1970-01-01T00:20:34.567Z"), // Negative non‑multiple of 1,000,000; division truncates toward zero giving -1,234,567 ms.
        Arguments.of(-1_234_567_890_123L, "1969-12-31T23:39:25.433Z"));
    }

    /**
     * Verify that {@code getDate19} converts the timestamp portion of a 19‑digit unique id
     * back to a {@link Date} whose epoch‑millis matches {@code uniqueId / 1_000_000}.
     */
    @Test
    void getDate19ReturnsCorrectDateFromGeneratedId() {
        // generate a fresh id
        long id = getUniqueId19();
        // convert to Date
        Date date = getDate19(id);
        // timestamp component (ms)
        long expectedMillis = id / 1_000_000L;
        assertEquals(expectedMillis, date.getTime(), "Date returned by getDate19 should represent the timestamp part of the id");
    }

    /**
     * The conversion must be deterministic – calling the method twice with the same id
     * must yield equal {@link Date} instances (equal epoch‑millis).
     */
    @Test
    void getDate19IsDeterministic() {
        long id = getUniqueId19();
        Date first = getDate19(id);
        Date second = getDate19(id);
        assertEquals(first.getTime(), second.getTime(), "Repeated calls with the same id should produce identical dates");
    }

    /**
     * Use a handcrafted id to ensure the arithmetic inside {@code getDate19} works
     * for known values. The id is composed of a known timestamp, a dummy sequence,
     * and a dummy server id.
     */
    @Test
    void getDate19HandlesManuallyConstructedId() {
        // some fixed epoch‑millis
        long timestamp = 1_600_000_000_000L;
        // arbitrary sequence part
        long sequence = 1234L;
        // arbitrary server id (0‑99)
        long serverId = 42L;
        // The format used by getUniqueId19 is:
        //   timestampMs * 1_000_000 + sequence * 100 + serverId
        long craftedId = timestamp * 1_000_000L + sequence * 100L + serverId;
        Date date = getDate19(craftedId);
        assertEquals(timestamp, date.getTime(), "Date should reflect the timestamp component of a manually crafted id");
    }

    /**
     * Ensure that the method does not throw for the maximum positive long value that still
     * yields a sensible date (i.e., division does not overflow). This is a sanity check
     * rather than a functional requirement.
     */
    @Test
    void getDate19DoesNotThrowForLargeId() {
        // a large but safe positive value
        long largeId = Long.MAX_VALUE / 2;
        assertDoesNotThrow(() -> {
            Date date = getDate19(largeId);
            // The result should be a non‑null Date; we do not assert its exact value.
            assertNotNull(date);
        });
    }

    /**
     * Parameterized test that verifies {@code getDate19} against a comprehensive set of
     * edge‑case inputs. Expected results are expressed as ISO‑8601 UTC strings and
     * converted to epoch milliseconds for comparison.
     */
    @ParameterizedTest(name = "[{index}] uniqueId={0} → expected={1}")
    @MethodSource("provideGetDate19Cases")
    void getDate19ProducesExpectedDate(long uniqueId, String expectedIso) {
        // Act
        Date actualDate = getDate19(uniqueId);
        // Convert the expected ISO‑8601 string to epoch milliseconds.
        Instant expectedInstant = Instant.parse(expectedIso);
        long expectedMillis = expectedInstant.toEpochMilli();
        // Assert
        assertEquals(expectedMillis, actualDate.getTime(), () -> "For uniqueId=" + uniqueId + " expected " + expectedIso + " but got " + Instant.ofEpochMilli(actualDate.getTime()));
    }
}
