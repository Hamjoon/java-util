package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toBigDecimal_Test {

    /**
     * The Converter is required by the signature but not used by the method under test.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validInputsProvider() {
        return Stream.of(// Midnight – start of day
        arguments(LocalTime.of(0, 0, 0, 0), "0.000000000"), // Typical afternoon time with 250 ms fraction
        arguments(LocalTime.of(12, 30, 15, 250_000_000), "45015.250000000"), // One nanosecond before end of day
        arguments(LocalTime.of(23, 59, 59, 999_999_999), "86399.999999999"), // Single nanosecond after midnight
        arguments(LocalTime.of(0, 0, 0, 1), "0.000000001"), // Half‑second value
        arguments(LocalTime.of(0, 0, 0, 500_000_000), "0.500000000"));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(// String is not a LocalTime
        arguments("some string"), // Integer is not a LocalTime
        arguments(12345));
    }

    @Test
    void toBigDecimal_convertsTypicalLocalTimeCorrectly() {
        // given
        // 12:34:56.123456789
        LocalTime lt = LocalTime.of(12, 34, 56, 123_456_789);
        // expected value: 45296.123456789 (seconds with 9‑digit fractional part)
        BigDecimal expected = new BigDecimal("45296.123456789").setScale(9, RoundingMode.HALF_UP);
        // when
        BigDecimal actual = LocalTimeConversions.toBigDecimal(lt, mockConverter);
        // then
        assertEquals(expected, actual, "BigDecimal conversion of LocalTime is incorrect");
    }

    @Test
    void toBigDecimal_midnightReturnsZeroWithScaleNine() {
        // given
        // 00:00:00.000000000
        LocalTime midnight = LocalTime.MIDNIGHT;
        BigDecimal expected = BigDecimal.ZERO.setScale(9, RoundingMode.HALF_UP);
        // when
        BigDecimal actual = LocalTimeConversions.toBigDecimal(midnight, mockConverter);
        // then
        assertEquals(expected, actual, "Midnight should convert to zero with scale 9");
    }

    @Test
    void toBigDecimal_nullSourceThrowsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toBigDecimal(nullSource, mockConverter), "Passing null should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Valid input group – parameterised tests covering all JSON cases.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} ⇒ expected={1}")
    @MethodSource("validInputsProvider")
    void toBigDecimal_validInputs(LocalTime from, String expectedString) {
        // given – expected BigDecimal with scale 9 and HALF_UP rounding
        BigDecimal expected = new BigDecimal(expectedString).setScale(9, RoundingMode.HALF_UP);
        // when – the method under test (converter argument is irrelevant, pass null)
        BigDecimal actual = LocalTimeConversions.toBigDecimal(from, null);
        // then – compare exact values
        assertEquals(expected, actual, () -> "Conversion of " + from + " did not match expected value");
    }

    /* --------------------------------------------------------------
     *  Null input group – expects NullPointerException.
     * -------------------------------------------------------------- */
    @Test
    void toBigDecimal_nullInputThrowsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toBigDecimal(nullSource, mockConverter), "Passing null should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Invalid type group – expects ClassCastException for non‑LocalTime.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} (type={1}) ⇒ ClassCastException")
    @MethodSource("invalidTypeProvider")
    void toBigDecimal_invalidType(Object from) {
        // when / then – the cast inside the method should fail
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toBigDecimal(from, null), () -> "Expected ClassCastException when converting from type: " + from.getClass());
    }
}
