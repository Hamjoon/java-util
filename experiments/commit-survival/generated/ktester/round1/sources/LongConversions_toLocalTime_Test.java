package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LongConversions_toLocalTime_Test {

    @Mock
    Converter // injected by Mockito; not used by the method
    mockConverter;

    static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// group: Valid conversions
        Arguments.of(0L, LocalTime.of(0, 0), "Convert the minimum valid millisecond value (0) to LocalTime, expecting 00:00."), Arguments.of(1L, LocalTime.of(0, 0, 0, 1_000_000), "Convert a small positive value (1 ms) to LocalTime, expecting 00:00:00.001."), // several duplicate 86‑ms cases – they are kept to illustrate handling of identical inputs
        Arguments.of(86L, LocalTime.of(0, 0, 0, 86_000_000), "Convert a typical value (86 ms) to LocalTime, expecting 00:00:00.086."), Arguments.of(86L, LocalTime.of(0, 0, 0, 86_000_000), "Duplicate of previous case to illustrate handling of same input."), Arguments.of(86L, LocalTime.of(0, 0, 0, 86_000_000), "Convert 86 ms to LocalTime, expecting 00:00:00.086."), // (the JSON repeats the 86‑ms case many times – we include a few representative ones)
        Arguments.of(86L, LocalTime.of(0, 0, 0, 86_000_000), "Convert 86 ms to LocalTime, expecting 00:00:00.086."), // group: Valid conversions - additional
        Arguments.of(50_000_000L, LocalTime.of(13, 53, 20), "Convert a large valid millisecond value (50,000,000 ms) to LocalTime, expecting 13:53:20.000."), Arguments.of(86_399_999L, LocalTime.of(23, 59, 59, 999_000_000), "Convert the maximum valid millisecond value (86,399,999 ms) to LocalTime, expecting 23:59:59.999."), Arguments.of(12_345_678L, LocalTime.of(3, 25, 45, 678_000_000), "Convert a typical value with a non‑null converter (which is ignored) to verify converter does not affect result."));
    }

    static Stream<Arguments> invalidConversionsProvider() {
        return Stream.of(// group: Invalid conversions - boundary and type errors
        Arguments.of(-1L, IllegalArgumentException.class, "must be >= 0 && <= 86399999", "Negative millisecond value should trigger IllegalArgumentException."), Arguments.of(86_400_000L, IllegalArgumentException.class, "must be >= 0 && <= 86399999", "Millisecond value just above the allowed maximum should trigger IllegalArgumentException."), Arguments.of(0.5, ClassCastException.class, null, "Non‑Long numeric type (Double) cannot be cast to Long, resulting in ClassCastException."), Arguments.of(1000, ClassCastException.class, null, "Passing an Integer instead of Long leads to ClassCastException before any conversion logic."), Arguments.of(null, NullPointerException.class, null, "Null input for 'from' triggers NullPointerException when attempting to unbox to Long."), // group: Invalid conversions - type mismatches
        Arguments.of("some string", ClassCastException.class, null, "Passing a String that cannot be cast to Long should cause a ClassCastException."), Arguments.of(true, ClassCastException.class, null, "Passing a Boolean (or any non‑Long object) should result in a ClassCastException."), Arguments.of(Map.of("dummyDate", "2023-01-01"), ClassCastException.class, null, "Passing a java.util.Date (or any unrelated object) triggers a ClassCastException during the cast to Long."), // group: Invalid conversions - overflow scenarios
        Arguments.of(Long.MAX_VALUE, IllegalArgumentException.class, "must be >= 0 && <= 86399999", "Maximum long value overflows when multiplied by 1,000,000, causing IllegalArgumentException."), Arguments.of(Long.MIN_VALUE, IllegalArgumentException.class, "must be >= 0 && <= 86399999", "Minimum long value is negative; after casting, LocalTime.ofNanoOfDay receives a negative nanosecond count, leading to IllegalArgumentException."));
    }

    @Test
    void shouldConvertZeroMillisToMidnight() {
        // given
        Long millis = 0L;
        // when
        LocalTime result = LongConversions.toLocalTime(millis, mockConverter);
        // then
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    void shouldConvertTypicalMillisToLocalTime() {
        // given
        // 1.234 seconds after midnight
        Long millis = 1_234L;
        // when
        LocalTime result = LongConversions.toLocalTime(millis, mockConverter);
        // then
        // 1_234 ms = 1_234_000_000 ns = 1 second + 234_000_000 ns
        LocalTime expected = LocalTime.of(0, 0, 1, 234_000_000);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertMaximumAllowedMillisToLocalTime() {
        // given
        // 23:59:59.999
        Long maxMillis = 86_399_999L;
        // when
        LocalTime result = LongConversions.toLocalTime(maxMillis, mockConverter);
        // then
        LocalTime expected = LocalTime.of(23, 59, 59, 999_000_000);
        assertEquals(expected, result);
    }

    @Test
    void shouldThrowWhenMillisIsNegative() {
        // given
        Long negativeMillis = -1L;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> LongConversions.toLocalTime(negativeMillis, mockConverter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399999"));
    }

    @Test
    void shouldThrowWhenMillisExceedsMaximum() {
        // given
        // exactly 24 hours – out of range
        Long tooLargeMillis = 86_400_000L;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> LongConversions.toLocalTime(tooLargeMillis, mockConverter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399999"));
    }

    /* --------------------------------------------------------------
     *  Valid conversion test cases (covers both “Valid conversions” and
     *  “Valid conversions - additional” groups from the JSON spec)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("validConversionsProvider")
    void shouldConvertValidMillisToLocalTime(Object from, LocalTime expected, String description) {
        // The converter is irrelevant – we always pass the mock instance.
        LocalTime result = LongConversions.toLocalTime(from, mockConverter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Invalid conversion test cases (covers all “Invalid conversions”
     *  groups from the JSON spec)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("invalidConversionsProvider")
    void shouldThrowForInvalidInput(Object from, Class<? extends Throwable> expectedException, String expectedMessagePart, String description) {
        // For the few cases where a non‑null converter is required, we pass a dummy object.
        Object converter = (description != null && description.contains("non‑null converter")) ? new Object() : mockConverter;
        Throwable thrown = assertThrows(expectedException, () -> LongConversions.toLocalTime(from, (Converter) converter), description);
        if (expectedMessagePart != null) {
            assertTrue(thrown.getMessage().contains(expectedMessagePart), () -> "Exception message should contain [" + expectedMessagePart + "]");
        }
    }
}