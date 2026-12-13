package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toLong_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (needed because we use a field mock without @InjectMocks)
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito session to avoid memory leaks.
        if (mocks != null) {
            mocks.close();
        }
        // Verify that the converter was not interacted with – the method should ignore it.
        verifyNoInteractions(mockConverter);
    }

    private static Stream<Arguments> normalConversionsProvider() {
        return Stream.of(// Midnight → 0 ms
        Arguments.of(LocalTime.of(0, 0, 0, 0), 0L, "Midnight (00:00:00.000) should convert to 0 milliseconds."), // Typical time 12:34:56.789123456 → 45 296 789 ms
        Arguments.of(LocalTime.of(12, 34, 56, 789_123_456), 45_296_789L, "Typical time 12:34:56.789123456 converts to 45,296,789 milliseconds."), // One nanosecond before end of day → 86 399 999 ms
        Arguments.of(LocalTime.of(23, 59, 59, 999_999_999), 86_399_999L, "One nanosecond before end of day converts to 86,399,999 milliseconds."), // LocalTime created from 1,234,567,890 ns → 1 234 ms (truncation)
        Arguments.of(LocalTime.ofNanoOfDay(1_234_567_890L), 1_234L, "LocalTime from 1,234,567,890 ns yields 1,234 milliseconds after truncation."));
    }

    private static Stream<Arguments> boundaryTruncationProvider() {
        return Stream.of(// 1 ns after midnight → 0 ms
        Arguments.of(LocalTime.of(0, 0, 0, 1), 0L, "1 nanosecond after midnight should be truncated to 0 milliseconds."), // 999,999,999 ns (just under 1 ms) → 0 ms
        Arguments.of(LocalTime.of(0, 0, 0, 999_999_999), 0L, "Maximum nanoseconds within the first second (just under 1 ms) should still truncate to 0 milliseconds."), // Exactly 1 ms → 1 ms
        Arguments.of(LocalTime.of(0, 0, 0, 1_000_000), 1L, "Exactly 1 ms after midnight should convert to 1 millisecond."), // One full second → 1 000 ms
        Arguments.of(LocalTime.of(0, 0, 1, 0), 1_000L, "One full second after midnight should be 1 000 milliseconds."), // Exactly noon → 43 200 000 ms
        Arguments.of(LocalTime.of(12, 0, 0, 0), 43_200_000L, "Exactly noon (12:00:00.000) should be 43,200,000 milliseconds."));
    }

    @Test
    void toLong_midnight_returnsZero() {
        // GIVEN
        // 00:00:00.000000000
        LocalTime midnight = LocalTime.MIDNIGHT;
        // WHEN
        long result = LocalTimeConversions.toLong(midnight, mockConverter);
        // THEN
        assertEquals(0L, result, "Midnight should convert to 0 milliseconds");
    }

    @Test
    void toLong_randomTime_returnsCorrectMilliseconds() {
        // GIVEN
        // 01:02:03.456789123
        LocalTime time = LocalTime.of(1, 2, 3, 456_789_123);
        // conversion performed by the method under test
        long expected = time.toNanoOfDay() / 1_000_000L;
        // WHEN
        long result = LocalTimeConversions.toLong(time, mockConverter);
        // THEN
        assertEquals(expected, result, "Conversion should match LocalTime.toNanoOfDay() divided by 1_000_000");
    }

    @Test
    void toLong_lastMillisecondOfDay_returnsCorrectValue() {
        // GIVEN
        // 23:59:59.999999999 – the last nanosecond of the day
        LocalTime time = LocalTime.of(23, 59, 59, 999_999_999);
        long expected = time.toNanoOfDay() / 1_000_000L;
        // WHEN
        long result = LocalTimeConversions.toLong(time, mockConverter);
        // THEN
        assertEquals(expected, result, "The last millisecond of the day should be correctly calculated");
    }

    @Test
    void toLong_nullInput_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toLong(nullObj, mockConverter), "Passing null should result in a NullPointerException because of the cast");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalConversionsProvider")
    void toLong_normalConversions(LocalTime from, long expected, String description) {
        // WHEN
        long result = LocalTimeConversions.toLong(from, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("boundaryTruncationProvider")
    void toLong_boundaryAndTruncation(LocalTime from, long expected, String description) {
        // WHEN
        long result = LocalTimeConversions.toLong(from, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    @Test
    void toLong_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toLong(nullFrom, mockConverter), "Passing a null 'from' argument should result in a NullPointerException.");
    }

    @Test
    void toLong_nonLocalTimeFrom_throwsClassCastException() {
        // GIVEN
        Object notALocalTime = "12:34";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toLong(notALocalTime, mockConverter), "Providing an object that is not a LocalTime should cause a ClassCastException.");
    }
}
