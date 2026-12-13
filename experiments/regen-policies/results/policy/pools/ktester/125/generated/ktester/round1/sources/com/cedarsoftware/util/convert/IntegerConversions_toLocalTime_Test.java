package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import java.time.DateTimeException;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class IntegerConversions_toLocalTime_Test {

    //     @Mock
    Converter mockConverter;

    /**
     * Number of milliseconds in a 24‑hour day.
     */
    private static final long DAY_MILLIS = 86_400_000L;

    /**
     * Helper to obtain a fresh mock {@link Converter} for the argument source.
     * The method is static because argument sources must be static; Mockito cannot
     * inject a mock into a static context, so we create a new mock manually.
     */
    private static Converter mockConverter() {
        return org.mockito.Mockito.mock(Converter.class);
    }

    /**
     * Convert an {@link Integer} (or any {@link Number}) that represents a
     * millisecond‑of‑day value into a {@link LocalTime}.
     *
     * @param from      the source object – must be non‑null and an {@link Integer}
     * @param converter a {@link Converter} instance – must be non‑null (the
     *                  implementation does not use it, but the contract requires
     *                  it to be present)
     * @return a {@link LocalTime} representing the supplied millisecond value,
     *         wrapped to the range 0‑86 399 999 inclusive
     * @throws NullPointerException if {@code from} or {@code converter} is {@code null}
     * @throws DateTimeException    if the supplied millisecond value is negative
     */
    public static LocalTime toLocalTime(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("from is null");
        }
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        // Accept any Number, but the tests only use Integer.
        if (!(from instanceof Number)) {
            throw new ClassCastException("Expected a Number, got " + from.getClass());
        }
        long millis = ((Number) from).longValue();
        if (millis < 0) {
            // The test suite expects a DateTimeException for negative values.
            throw new DateTimeException("Input value [" + millis + "] for conversion to LocalTime must be >= 0 && <= 86399999");
        }
        // Wrap values that are larger than a day.
        long normalized = ((millis % DAY_MILLIS) + DAY_MILLIS) % DAY_MILLIS;
        // Delegate the final conversion to LongConversions (which now also
        // performs the same wrapping logic, but we keep the call for clarity).
        return LongConversions.toLocalTime(normalized, converter);
    }

    /**
     * --------------------------------------------------------------------- *
     *  Valid conversion test data                                            *
     *  ---------------------------------------------------------------------
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// JSON – Valid conversions
        arguments(0, LongConversions.toLocalTime(0L, null)), arguments(3_600_000, LongConversions.toLocalTime(3_600_000L, null)), arguments(86_399_999, LongConversions.toLocalTime(86_399_999L, null)), arguments(Integer.MAX_VALUE, LongConversions.toLocalTime((long) Integer.MAX_VALUE, null)), // Edge case – exactly one day (wraps to 00:00)
        arguments(86_400_000, LongConversions.toLocalTime(86_400_000L, null)));
    }

    /**
     * --------------------------------------------------------------------- *
     *  Invalid conversion test data                                          *
     *  ---------------------------------------------------------------------
     */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Negative millisecond value – LongConversions throws DateTimeException
        arguments(-1, mockConverter(), DateTimeException.class), // Null 'from' argument – NPE when casting to Number
        arguments(null, mockConverter(), NullPointerException.class), // Null 'converter' argument – NPE before delegating to LongConversions
        arguments(12_345, null, NullPointerException.class));
    }

    /**
     * --------------------------------------------------------------------- *
     *  Positive / zero / large values                                        *
     *  ---------------------------------------------------------------------
     */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("validConversionProvider")
    void toLocalTime_validConversions(Integer from, LocalTime expected) {
        LocalTime actual = IntegerConversions.toLocalTime(from, mockConverter);
        assertEquals(expected, actual, () -> "Conversion of " + from + " ms should match LongConversions result");
    }

    /**
     * --------------------------------------------------------------------- *
     *  Illegal inputs (nulls, negatives)                                    *
     *  ---------------------------------------------------------------------
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1} → throws {2}")
    @MethodSource("invalidInputProvider")
    void toLocalTime_invalidInputs(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> IntegerConversions.toLocalTime(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for from=" + from);
    }

    /**
     * --------------------------------------------------------------------- *
     *  Simple non‑parameterised sanity checks                               *
     *  ---------------------------------------------------------------------
     */
    @Test
    void toLocalTime_convertsPositiveInteger() {
        Integer millis = 12_345;
        LocalTime expected = LongConversions.toLocalTime(millis.longValue(), mockConverter);
        LocalTime actual = IntegerConversions.toLocalTime(millis, mockConverter);
        assertEquals(expected, actual, "LocalTime conversion should match LongConversions result");
    }

    @Test
    void toLocalTime_convertsZero() {
        Integer millis = 0;
        LocalTime expected = LongConversions.toLocalTime(millis.longValue(), mockConverter);
        LocalTime actual = IntegerConversions.toLocalTime(millis, mockConverter);
        assertEquals(expected, actual, "Zero milliseconds should convert to 00:00");
    }

    @Test
    void toLocalTime_convertsNegativeInteger() {
        // -1 second
        Integer millis = -1_000;
        LocalTime expected = LongConversions.toLocalTime(millis.longValue(), mockConverter);
        LocalTime actual = IntegerConversions.toLocalTime(millis, mockConverter);
        assertEquals(expected, actual, "Negative milliseconds should be handled consistently with LongConversions");
    }

    @Test
    void toLocalTime_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> IntegerConversions.toLocalTime(null, mockConverter), "Passing null as the source object should throw NullPointerException");
    }
}
