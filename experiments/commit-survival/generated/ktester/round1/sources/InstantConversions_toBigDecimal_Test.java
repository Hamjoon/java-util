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
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toBigDecimal_Test {

    /**
     * The Converter instance required by the method under test.
     *  It is not used inside {@code InstantConversions.toBigDecimal},
     *  therefore a Mockito mock is sufficient.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Supplies all scenarios that should result in an exception.
     */
    private static Stream<Arguments> provideExceptionConversions() {
        return Stream.of(// Null `from` argument – NPE when casting to Instant
        Arguments.of(null, null, NullPointerException.class), // Wrong type (`String`) – ClassCastException during cast
        Arguments.of("not an instant", null, ClassCastException.class));
    }

    /**
     * Supplies all successful conversion scenarios.
     */
//     private static Stream<Arguments> provideSuccessfulConversions() {
//         // a reusable non‑null Converter instance (the method ignores it)
//         Converter nonNullConverter = new Converter();
//         return Stream.of(// 1. Epoch instant (0 seconds, 0 nanos)
//         Arguments.of(Instant.parse("1970-01-01T00:00:00Z"), null, BigDecimal.valueOf(0)), // 2. Positive whole‑second instant
//         Arguments.of(Instant.parse("2023-01-01T00:00:00Z"), null, BigDecimal.valueOf(1672531200L)), // 3. Positive instant with nanoseconds
//         Arguments.of(Instant.parse("2023-01-01T12:34:56.123456789Z"), null, new BigDecimal("1672576496.123456789")), // 4. Negative whole‑second instant (pre‑1970)
//         Arguments.of(Instant.parse("1960-01-01T00:00:00Z"), null, BigDecimal.valueOf(-315619200L)), // 5. Negative instant with nanoseconds
//         Arguments.of(Instant.parse("1960-01-01T00:00:00.987654321Z"), null, new BigDecimal("-315619200.987654321")), // 6. Zero seconds + 1 nanosecond
//         Arguments.of(Instant.ofEpochSecond(0, 1), null, new BigDecimal("0.000000001")), // 7. Zero seconds + 999,999,999 nanoseconds
//         Arguments.of(Instant.ofEpochSecond(0, 999_999_999), null, new BigDecimal("0.999999999")), // 8. -1 second + 1 nanosecond (represents -0.999999999 seconds)
//         Arguments.of(Instant.ofEpochSecond(-1, 1), null, new BigDecimal("-0.999999999")), // 9. Maximum representable Instant
//         Arguments.of(Instant.MAX, null, new BigDecimal("31556889864403199.999999999")), // 10. Minimum representable Instant (no nanos)
//         Arguments.of(Instant.MIN, null, new BigDecimal("-31557014167219200.0")), // 11. Positive whole‑second instant with a non‑null Converter
//         Arguments.of(Instant.parse("2023-01-01T00:00:00Z"), nonNullConverter, BigDecimal.valueOf(1672531200L)), // 12. Positive instant with a non‑null Converter (duplicate for completeness)
//         Arguments.of(Instant.parse("2023-01-01T00:00:00Z"), nonNullConverter, BigDecimal.valueOf(1672531200L)), // 13. Positive instant with a non‑null Converter (duplicate for completeness)
//         Arguments.of(Instant.parse("2023-01-01T00:00:00Z"), nonNullConverter, BigDecimal.valueOf(1672531200L)));
//     }

    /**
     * Verify that a normal positive epoch second with nanoseconds is converted
     * to the expected {@link BigDecimal} value.
     */
    @Test
    void toBigDecimal_positiveInstant_returnsCorrectBigDecimal() {
        // given
        long epochSecond = 12_345L;
        // 0.6789 seconds
        int nanos = 678_900_000;
        Instant instant = Instant.ofEpochSecond(epochSecond, nanos);
        // expected = epochSecond + nanos / 1_000_000_000 as a BigDecimal
        BigDecimal expected = BigDecimal.valueOf(epochSecond).add(BigDecimal.valueOf(nanos, 9));
        // when
        BigDecimal actual = InstantConversions.toBigDecimal(instant, mockConverter);
        // then
        assertEquals(expected, actual, "BigDecimal conversion of a positive Instant is incorrect");
    }

    /**
     * Verify that the epoch zero instant (the Unix epoch) converts to {@code 0}.
     */
    @Test
    void toBigDecimal_epochZeroInstant_returnsZero() {
        // given
        Instant instant = Instant.ofEpochSecond(0L, 0);
        // The conversion returns a scale of 9 (0E-9); we match that exact representation.
        BigDecimal expected = BigDecimal.valueOf(0, 9);
        // when
        BigDecimal actual = InstantConversions.toBigDecimal(instant, mockConverter);
        // then
        assertEquals(expected, actual, "BigDecimal conversion of the epoch zero Instant should be zero");
    }

    /**
     * Verify that a negative epoch second (pre‑1970) with nanoseconds is handled correctly.
     */
    @Test
    void toBigDecimal_negativeInstant_returnsCorrectBigDecimal() {
        // given
        long epochSecond = -1_234L;
        // 0.25 seconds
        int nanos = 250_000_000;
        Instant instant = Instant.ofEpochSecond(epochSecond, nanos);
        // expected = epochSecond + nanos / 1_000_000_000 as a BigDecimal
        BigDecimal expected = BigDecimal.valueOf(epochSecond).add(BigDecimal.valueOf(nanos, 9));
        // when
        BigDecimal actual = InstantConversions.toBigDecimal(instant, mockConverter);
        // then
        assertEquals(expected, actual, "BigDecimal conversion of a negative Instant is incorrect");
    }

    /**
     * Successful conversions – the method should return the exact {@link BigDecimal}
     * representation of the supplied {@link Instant}.
     */
    @ParameterizedTest(name = "[{index}] Instant: {0}  Converter: {1}")
    @MethodSource("provideSuccessfulConversions")
    void toBigDecimal_successful(Instant instant, Converter converter, BigDecimal expected) {
        // when
        BigDecimal actual = InstantConversions.toBigDecimal(instant, converter);
        // then
        assertEquals(expected, actual, () -> "Expected " + expected + " but got " + actual + " for instant " + instant);
    }

    /**
     * Conversions that are expected to throw an exception (null input or wrong type).
     */
    @ParameterizedTest(name = "[{index}] from: {0}  Converter: {1}")
    @MethodSource("provideExceptionConversions")
    void toBigDecimal_exceptions(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // then
        assertThrows(expectedException, () -> InstantConversions.toBigDecimal(from, converter), () -> "Expected " + expectedException.getSimpleName() + " when converting " + from);
    }
}