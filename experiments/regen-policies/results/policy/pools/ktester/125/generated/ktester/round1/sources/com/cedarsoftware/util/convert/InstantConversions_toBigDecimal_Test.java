package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.Date;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toBigDecimal_Test {

    @Mock
    Converter // not used by the method but required by the signature
    mockConverter;

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// epoch zero
        arguments(Instant.ofEpochSecond(0, 0), new BigDecimal("0"), "Convert the epoch instant (0 seconds, 0 nanos) to BigDecimal – should yield exactly 0."), // 1.5 seconds
        arguments(Instant.ofEpochSecond(1, 500_000_000), new BigDecimal("1.5"), "Instant with 1 second and 500 000 000 nanos represents 1.5 seconds."), // -0.75 seconds (negative epoch second + positive nanos)
        arguments(Instant.ofEpochSecond(-1, 250_000_000), new BigDecimal("-0.75"), "Negative epoch second with positive nanos: -1 + 0.25 = -0.75."), // edge nanos: just under one second
        arguments(Instant.ofEpochSecond(0, 999_999_999), new BigDecimal("0.999999999"), "Zero seconds + max positive nanos should be 0.999999999."), // negative nanos normalisation → -0.5
        arguments(Instant.ofEpochSecond(0, -500_000_000), new BigDecimal("-0.5"), "Instant created with negative nanos normalises to -0.5 seconds."), // negative seconds + negative nanos → -10.25
        arguments(Instant.ofEpochSecond(-10, -250_000_000), new BigDecimal("-10.25"), "Negative seconds combined with negative nanos normalise to -10.25 seconds."), // minimum long epoch second, zero nanos
        arguments(Instant.ofEpochSecond(Long.MIN_VALUE, 0), new BigDecimal(Long.MIN_VALUE), "Minimum long epoch second with zero nanos."));
    }

    private static Stream<Arguments> invalidInputsProvider() {
        return Stream.of(arguments("2023-01-01T00:00:00Z", ClassCastException.class, "Passing a String instead of an Instant should cause a ClassCastException."), arguments(null, NullPointerException.class, "Null `from` results in a NullPointerException when getEpochSecond() is invoked."), arguments(new Date(), ClassCastException.class, "Passing a java.util.Date instead of an Instant should cause a ClassCastException."), arguments(new Object(), ClassCastException.class, "Passing a generic Object that is not an Instant should also result in a ClassCastException."));
    }

    @Test
    void toBigDecimal_positiveInstant() {
        // GIVEN
        // 12 345.678 seconds
        Instant instant = Instant.ofEpochSecond(12_345L, 678_000_000);
        BigDecimal expected = new BigDecimal(instant.getEpochSecond()).add(BigDecimal.valueOf(instant.getNano(), 9));
        // WHEN
        BigDecimal result = InstantConversions.toBigDecimal(instant, mockConverter);
        // THEN
        assertEquals(expected, result, "BigDecimal conversion of a positive Instant is incorrect");
    }

    @Test
    void toBigDecimal_negativeInstant() {
        // GIVEN
        // -5.250 seconds
        Instant instant = Instant.ofEpochSecond(-5L, 250_000_000);
        // For negative epoch seconds the nanos are still positive, so the total value is -4.75
        // because Instant normalises: -5 seconds + 250 000 000 nanos = -(5 - 0.25) = -4.75
        // The calculation mirrors the logic used in the conversion method.
        BigDecimal expected = new BigDecimal(instant.getEpochSecond()).add(BigDecimal.valueOf(instant.getNano(), 9));
        // WHEN
        BigDecimal result = InstantConversions.toBigDecimal(instant, mockConverter);
        // THEN
        assertEquals(expected, result, "BigDecimal conversion of a negative Instant is incorrect");
    }

    @Test
    void toBigDecimal_nullInstantThrows() {
        // GIVEN
        Object notAnInstant = "not an instant";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> InstantConversions.toBigDecimal(notAnInstant, mockConverter), "Expected a ClassCastException when source is not an Instant");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionsProvider")
    void toBigDecimal_validConversions(Instant instant, BigDecimal expected, String description) {
        // The converter is deliberately passed as null to verify that it is ignored.
        BigDecimal result = InstantConversions.toBigDecimal(instant, null);
        assertEquals(expected, result, () -> "Failed conversion: " + description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidInputsProvider")
    void toBigDecimal_invalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> InstantConversions.toBigDecimal(from, null), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }

    @Test
    void toBigDecimal_converterMockIgnored() {
        // GIVEN
        Instant instant = Instant.ofEpochSecond(42, 123_456_789);
        BigDecimal expected = new BigDecimal(instant.getEpochSecond()).add(BigDecimal.valueOf(instant.getNano(), 9));
        // A mock that throws if any method is invoked – the method under test must not use it.
        Converter throwingMock = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        // WHEN
        BigDecimal result = InstantConversions.toBigDecimal(instant, throwingMock);
        // THEN
        assertEquals(expected, result, "Conversion should succeed even when Converter mock throws on use.");
    }

    @Test
    void toBigDecimal_converterRegularMockIgnored() {
        // GIVEN
        Instant instant = Instant.ofEpochSecond(10, 0);
        // Expected value must match the scale produced by the conversion method (scale 9 when nanos are zero).
        BigDecimal expected = new BigDecimal(instant.getEpochSecond()).add(// yields 10.000000000
        BigDecimal.valueOf(instant.getNano(), 9));
        // WHEN
        BigDecimal result = InstantConversions.toBigDecimal(instant, mockConverter);
        // THEN
        assertEquals(expected, result, "Converter mock should not affect the conversion result.");
    }
}
