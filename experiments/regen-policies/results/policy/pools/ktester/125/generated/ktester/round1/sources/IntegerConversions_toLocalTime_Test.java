package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.DateTimeException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class IntegerConversions_toLocalTime_Test {

    /**
     * A mock {@link Converter} – the real conversion logic in {@code LongConversions} does not depend on it
     * for the simple millisecond‑to‑{@code LocalTime} conversion, so a mock is sufficient.
     */
    @Mock
    Converter mockConverter;

    /**
     * Supplies the arguments for {@link #toLocalTime_validConversions(Integer, LocalTime)}.
     * Includes the three cases from the JSON “Valid conversions” group and the two
     * edge‑case scenarios.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// JSON – Valid conversions
        Arguments.of(0, LongConversions.toLocalTime(0L, null)), Arguments.of(3_600_000, LongConversions.toLocalTime(3_600_000L, null)), Arguments.of(86_399_999, LongConversions.toLocalTime(86_399_999L, null)), // JSON – Edge cases
        Arguments.of(Integer.MAX_VALUE, LongConversions.toLocalTime((long) Integer.MAX_VALUE, null)), Arguments.of(86_400_000, LongConversions.toLocalTime(86_400_000L, null)));
    }

    /**
     * Supplies arguments for {@link #toLocalTime_invalidInputs(Object, Converter, Class)}.
     * The JSON “Invalid inputs” group defines three scenarios.
     */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Negative millisecond value – LongConversions throws DateTimeException
        Arguments.of(-1, mockConverter(), DateTimeException.class), // Null 'from' argument – NPE when casting to Integer
        Arguments.of(null, mockConverter(), NullPointerException.class), // Null 'converter' argument – NPE inside LongConversions (or earlier)
        Arguments.of(12_345, null, NullPointerException.class));
    }

    /**
     * Helper to obtain a fresh mock {@link Converter} for the argument source.
     * The method is static because argument sources must be static; Mockito cannot
     * inject a mock into a static context, so we create a new mock manually.
     */
    private static Converter mockConverter() {
        return org.mockito.Mockito.mock(Converter.class);
    }

    @Test
    void toLocalTime_convertsPositiveInteger() {
        // 12.345 seconds
        Integer millis = 12_345;
        // Expected result using the same logic that IntegerConversions delegates to.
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
        // -1 second (should wrap according to LongConversions implementation)
        Integer millis = -1_000;
        LocalTime expected = LongConversions.toLocalTime(millis.longValue(), mockConverter);
        LocalTime actual = IntegerConversions.toLocalTime(millis, mockConverter);
        assertEquals(expected, actual, "Negative milliseconds should be handled consistently with LongConversions");
    }

    @Test
    void toLocalTime_nullInput_throwsNullPointerException() {
        // The method casts the input to Integer, so a null argument will cause NPE.
        assertThrows(NullPointerException.class, () -> IntegerConversions.toLocalTime(null, mockConverter), "Passing null as the source object should throw NullPointerException");
    }

    /**
     * Parameterized test that verifies correct delegation for a range of
     * positive, zero and large integer millisecond values.
     *
     * Expected results are obtained by delegating to {@link LongConversions}
     * directly – this mirrors the behaviour of the method under test.
     */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("validConversionProvider")
    void toLocalTime_validConversions(Integer from, LocalTime expected) {
        LocalTime actual = IntegerConversions.toLocalTime(from, mockConverter);
        assertEquals(expected, actual, () -> "Conversion of " + from + " ms should match LongConversions result");
    }

    /**
     * Parameterized test that checks the method throws the expected exception
     * for various illegal inputs (null arguments, negative values, etc.).
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1} → throws {2}")
    @MethodSource("invalidInputProvider")
    void toLocalTime_invalidInputs(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> IntegerConversions.toLocalTime(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for from=" + from);
    }
}
