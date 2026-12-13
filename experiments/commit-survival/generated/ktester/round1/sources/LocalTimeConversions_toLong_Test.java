package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.time.LocalTime;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toLong_Test {

    /**
     * Mocked {@link Converter} – not used by the method under test but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Real instance used for the tests (the method is static, so the instance is not required).
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class is not needed for the conversion logic; a simple mock suffices.
        realConverter = mock(Converter.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock interactions before each test.
        Mockito.reset(mockConverter);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nullify the static reference to aid GC.
        realConverter = null;
    }

    private static Stream<Arguments> provideNormalConversions() {
        return Stream.of(// Midnight
        Arguments.of(LocalTime.of(0, 0, 0, 0), null, 0L, "Midnight (00:00) should convert to 0 milliseconds since start of day."), // Typical time 12:34:56.789
        Arguments.of(LocalTime.of(12, 34, 56, 789_000_000), null, 45_296_789L, "Typical time 12:34:56.789 should be converted to the correct millisecond count."), // One nanosecond before next day
        Arguments.of(LocalTime.of(23, 59, 59, 999_999_999), null, 86_399_999L, "One nanosecond before the next day should round down to 86,399,999 milliseconds."));
    }

    private static Stream<Arguments> provideRoundingDownNanoseconds() {
        return Stream.of(// 12:00:00 + 1ns -> same millisecond as 12:00:00
        Arguments.of(LocalTime.of(12, 0, 0, 1), null, 43_200_000L, "A single nanosecond after 12:00:00 should be truncated to the same millisecond count."), // 12:00:00 + 999_999_999ns -> 12:00:00.999 ms
        Arguments.of(LocalTime.of(12, 0, 0, 999_999_999), null, 43_200_999L, "Nanoseconds just shy of the next millisecond should be floored."));
    }

    @Test
    void toLong_midnight_returnsZero() {
        // GIVEN
        LocalTime midnight = LocalTime.MIDNIGHT;
        // WHEN
        long result = LocalTimeConversions.toLong(midnight, realConverter);
        // THEN
        assertEquals(0L, result, "Midnight should convert to 0 milliseconds");
    }

    @Test
    void toLong_oneSecond_returnsOneThousand() {
        // GIVEN
        LocalTime oneSecond = LocalTime.of(0, 0, 1, 0);
        // WHEN
        long result = LocalTimeConversions.toLong(oneSecond, mockConverter);
        // THEN
        assertEquals(1_000L, result, "One second should convert to 1000 milliseconds");
    }

    @Test
    void toLong_withNanoseconds_truncatesToWholeMilliseconds() {
        // GIVEN
        LocalTime halfMilli = LocalTime.of(0, 0, 0, 500_000);
        // WHEN
        long result = LocalTimeConversions.toLong(halfMilli, mockConverter);
        // THEN
        assertEquals(0L, result, "500,000 ns should truncate to 0 ms");
    }

    @Test
    void toLong_withMixedTime_returnsCorrectMilliseconds() {
        // GIVEN
        LocalTime mixed = LocalTime.of(1, 2, 3, 123_456_789);
        // Expected nanoseconds of day:
        // (1h * 3600 + 2m * 60 + 3s) * 1_000_000_000 = 3_723_000_000_000 ns
        // + 123_456_789 ns = 3_723_123_456_789 ns
        // Convert to ms: 3_723_123_456_789 / 1_000_000 = 3_723_123 ms (truncates)
        long expectedMs = 3_723_123L;
        // WHEN
        long result = LocalTimeConversions.toLong(mixed, mockConverter);
        // THEN
        assertEquals(expectedMs, result, "Mixed time should convert to correct milliseconds");
    }

    @Test
    void toLong_invalidObject_throwsClassCastException() {
        // GIVEN
        Object notATime = "2023-01-01T00:00:00";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toLong(notATime, mockConverter), "Passing a non-LocalTime object should result in ClassCastException");
    }

    /* ------------------------------------------------------------
     *  Normal conversions
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideNormalConversions")
    void toLong_normalConversions(LocalTime from, Converter converter, long expected, String description) {
        // WHEN
        long result = LocalTimeConversions.toLong(from, converter);
        // THEN
        assertEquals(expected, result, description);
    }

    /* ------------------------------------------------------------
     *  Null source
     * ------------------------------------------------------------ */
    @Test
    void toLong_nullSource_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toLong(nullSource, mockConverter), "Passing a null source should result in a NullPointerException.");
    }

    /* ------------------------------------------------------------
     *  Invalid type
     * ------------------------------------------------------------ */
    @Test
    void toLong_invalidType_throwsClassCastException() {
        // GIVEN
        Object notATime = "2021-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toLong(notATime, mockConverter), "Providing a non‑LocalTime object should cause a ClassCastException.");
    }

    /* ------------------------------------------------------------
     *  Rounding down nanoseconds
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideRoundingDownNanoseconds")
    void toLong_roundingDownNanoseconds(LocalTime from, Converter converter, long expected, String description) {
        long result = LocalTimeConversions.toLong(from, converter);
        assertEquals(expected, result, description);
    }

    /* ------------------------------------------------------------
     *  Exact millisecond boundary
     * ------------------------------------------------------------ */
    @Test
    void toLong_exactMillisecondBoundary() {
        // GIVEN
        LocalTime time = LocalTime.of(23, 59, 59, 998_000_000);
        long expected = 86_399_998L;
        // WHEN
        long result = LocalTimeConversions.toLong(time, mockConverter);
        // THEN
        assertEquals(expected, result, "Time 23:59:59.998 corresponds exactly to the 86 399 998‑th millisecond of the day.");
    }

    /* ------------------------------------------------------------
     *  Converter non‑null (unused)
     * ------------------------------------------------------------ */
    @Test
    void toLong_converterNonNull_isIgnored() {
        // GIVEN
        LocalTime time = LocalTime.of(1, 2, 3, 4_000_000);
        // (1*3600+2*60+3)*1000 + 4 = 3_723_004 ms
        long expected = 3_723_004L;
        Converter nonNullConverter = mock(Converter.class);
        // WHEN
        long result = LocalTimeConversions.toLong(time, nonNullConverter);
        // THEN
        assertEquals(expected, result, "Even when a non‑null Converter is supplied, the method should ignore it and return the correct milliseconds.");
    }
}
