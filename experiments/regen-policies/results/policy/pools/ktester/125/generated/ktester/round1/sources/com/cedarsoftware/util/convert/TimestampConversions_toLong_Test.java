package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.stream.Stream;
import org.mockito.Mockito;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toLong_Test {

    /**
     * The Converter is not used by {@code TimestampConversions.toLong}, but the signature requires it.
     *  A mock is sufficient and keeps the test lightweight.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A simple non‑null {@code Converter} implementation for the one test case
     *  that explicitly requires a concrete instance.
     */
    private static final Converter DUMMY_CONVERTER = new DummyConverter();

    /**
     * A stub implementation of {@link Converter}. The real {@code Converter}
     * API is not needed for {@code TimestampConversions.toLong}, so an empty
     * class suffices.
     */
//     private static final class DummyConverter extends Converter {
        // No methods required for the current test suite.
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        Timestamp tsZero = new Timestamp(0L);
        Timestamp tsNonZero = new Timestamp(1_672_576_496_789L);
        Timestamp tsMax = new Timestamp(Long.MAX_VALUE);
        Timestamp tsNegative = new Timestamp(-123_456_789L);
        Timestamp tsWithNanos = new Timestamp(1_609_459_200_123L);
        tsWithNanos.setNanos(987_654_321);
        Timestamp tsMin = new Timestamp(Long.MIN_VALUE);
        Timestamp tsDummy = new Timestamp(5_555_555L);
        Timestamp tsOneMs = Timestamp.valueOf("1970-01-01 00:00:00.001");
        // A mock Converter instance for the case that explicitly requires a non‑null converter.
        Converter dummyConverter = Mockito.mock(Converter.class);
        return Stream.of(Arguments.of(tsZero, null, 0L, "Convert a Timestamp representing the Unix epoch (0 ms) to long."), Arguments.of(tsNonZero, null, 1_672_576_496_789L, "Convert a non‑zero Timestamp (2023‑01‑01 12:34:56.789) to long."), Arguments.of(tsMax, null, Long.MAX_VALUE, "Convert a Timestamp with Long.MAX_VALUE milliseconds; expect no overflow."), Arguments.of(tsNegative, null, -123_456_789L, "Convert a Timestamp before the Unix epoch; negative value should be unchanged."), Arguments.of(tsWithNanos, null, 1_609_459_200_123L, "Convert a Timestamp with a non‑zero nanoseconds component; nanos are ignored."), Arguments.of(tsMin, null, Long.MIN_VALUE, "Convert a Timestamp created with Long.MIN_VALUE; ensure correct handling."), Arguments.of(tsDummy, dummyConverter, 5_555_555L, "Pass a non‑null Converter instance; result must be independent of the converter."), Arguments.of(tsOneMs, null, 1L, "Convert a Timestamp created via valueOf with a 1‑ms offset."));
    }

    private static Stream<Arguments> provideExceptionalConversions() {
        return Stream.of(Arguments.of(null, null, NullPointerException.class, "Pass a null reference as the source; expect NullPointerException."), Arguments.of(new Date(), null, ClassCastException.class, "Pass an object of type java.util.Date; expect ClassCastException."));
    }

    @Test
    @DisplayName("toLong returns the epoch milliseconds of a valid Timestamp")
    void toLong_WithValidTimestamp_ReturnsTime() {
        long expected = 1_617_283_945_123L;
        Timestamp ts = new Timestamp(expected);
        long actual = TimestampConversions.toLong(ts, mockConverter);
        assertEquals(expected, actual, "TimestampConversions.toLong should return the same millisecond value as Timestamp#getTime()");
    }

    @Test
    @DisplayName("toLong throws NullPointerException when source is null")
    void toLong_WithNullSource_ThrowsNPE() {
        Object nullSource = null;
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLong(nullSource, mockConverter), "Calling toLong with a null source should result in a NullPointerException");
    }

    @Test
    @DisplayName("toLong throws ClassCastException when source is not a Timestamp")
    void toLong_WithInvalidType_ThrowsClassCastException() {
        Object notATimestamp = "2023-01-01";
        assertThrows(ClassCastException.class, () -> TimestampConversions.toLong(notATimestamp, mockConverter), "Calling toLong with a non‑Timestamp source should result in a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("provideSuccessfulConversions")
    @DisplayName("toLong returns expected long value for valid inputs")
    void toLong_ReturnsExpectedValue(Object from, Converter converter, long expected, String description) {
        long actual = TimestampConversions.toLong(from, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideExceptionalConversions")
    @DisplayName("toLong throws expected exception for invalid inputs")
    void toLong_ThrowsExpectedException(Object from, Converter converter, Class<? extends Throwable> exceptionClass, String description) {
        assertThrows(exceptionClass, () -> TimestampConversions.toLong(from, converter), description);
    }
}