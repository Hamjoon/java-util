package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static com.cedarsoftware.util.convert.BigIntegerConversions.BILLION;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toBigInteger_Test {

    @Mock
    private Converter // Converter is not used by the method but required by signature
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the mock is clean before each test
        reset(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the converter mock was not interacted with (the method does not use it)
        verifyNoInteractions(mockConverter);
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// 1. Epoch instant – already covered but kept for completeness
        Arguments.of(Instant.EPOCH, BigInteger.ZERO, "Convert the epoch instant (1970‑01‑01T00:00:00Z) – both seconds and nanoseconds are zero."), // 2. Positive instant with non‑zero nanoseconds
        Arguments.of(Instant.ofEpochSecond(1672576496L, 123_456_789L), BigInteger.valueOf(1672576496L).multiply(BILLION).add(BigInteger.valueOf(123_456_789L)), "Positive instant with non‑zero nanoseconds – seconds multiplied by 1_000_000_000 and nanos added."), // 3. Instant before the epoch (1960‑01‑01T00:00:00Z)
        Arguments.of(Instant.ofEpochSecond(-315_619_200L, 0L), BigInteger.valueOf(-315_619_200L).multiply(BILLION), "Instant before the epoch – negative seconds, zero nanos."), // 4. Maximum possible epoch seconds with maximum nanoseconds
        Arguments.of(Instant.ofEpochSecond(Long.MAX_VALUE, 999_999_999L), BigInteger.valueOf(Long.MAX_VALUE).multiply(BILLION).add(BigInteger.valueOf(999_999_999L)), "Maximum epoch seconds with maximum nanoseconds – ensures no overflow."), // 5. Zero seconds with half‑second nanoseconds
        Arguments.of(Instant.ofEpochSecond(0L, 500_000_000L), BigInteger.valueOf(500_000_000L), "Zero seconds with half‑second nanoseconds – only nanos contribute."), // 6. Positive seconds with a negative nanosecond adjustment
        // Instant normalises to 9 seconds + 500_000_000 nanos => 9_500_000_000 ns
        Arguments.of(Instant.ofEpochSecond(10L, -500_000_000L), BigInteger.valueOf(9L).multiply(BILLION).add(BigInteger.valueOf(500_000_000L)), "Positive seconds with negative nanos – normalised to 9.5 seconds."), // 7. Nanosecond overflow normalisation (1_000_000_000 nanos => +1 second)
        Arguments.of(Instant.ofEpochSecond(0L, 1_000_000_000L), BigInteger.valueOf(1_000_000_000L), "Nanosecond overflow – 1_000_000_000 nanos become exactly one second."), // 8. Minimum possible epoch seconds with zero nanoseconds
        Arguments.of(Instant.ofEpochSecond(Long.MIN_VALUE, 0L), BigInteger.valueOf(Long.MIN_VALUE).multiply(BILLION), "Minimum epoch seconds with zero nanos – tests most negative long value."), // 9. Negative second combined with maximum positive nanoseconds – net -1 nanosecond
        Arguments.of(Instant.ofEpochSecond(-1L, 999_999_999L), BigInteger.valueOf(-1L), "Negative second + max positive nanos results in -1 nanosecond."), // 10. Maximum epoch seconds with zero nanoseconds
        Arguments.of(Instant.ofEpochSecond(Long.MAX_VALUE, 0L), BigInteger.valueOf(Long.MAX_VALUE).multiply(BILLION), "Maximum epoch seconds with zero nanos – upper bound handling."), // 11. Converter argument is non‑null but unused (using the mock)
        Arguments.of(Instant.EPOCH, BigInteger.ZERO, "Non‑null converter (mock) does not affect conversion of epoch instant."));
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Null source object – should throw NullPointerException due to cast
        Arguments.of(null, NullPointerException.class, "Null source object – cast to Instant triggers NullPointerException."), // Source object is a String – should throw ClassCastException
        Arguments.of("2020-01-01T00:00:00Z", ClassCastException.class, "Source object is not an Instant (String) – cast should fail."));
    }

    @Test
    void toBigInteger_EpochZero_ReturnsZero() {
        // given
        Instant instant = Instant.ofEpochSecond(0, 0);
        // when
        BigInteger result = InstantConversions.toBigInteger(instant, mockConverter);
        // then
        assertEquals(BigInteger.ZERO, result, "Instant at epoch should convert to BigInteger zero");
    }

    @Test
    void toBigInteger_PositiveSecondsAndNanos_ReturnsCorrectValue() {
        // given
        long seconds = 5L;
        int nanos = 123_456_789;
        Instant instant = Instant.ofEpochSecond(seconds, nanos);
        BigInteger expected = BigInteger.valueOf(seconds).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(nanos));
        // when
        BigInteger result = InstantConversions.toBigInteger(instant, mockConverter);
        // then
        assertEquals(expected, result, "Conversion should combine seconds and nanos correctly");
    }

    @Test
    void toBigInteger_NegativeSecondsAndPositiveNanos_ReturnsCorrectValue() {
        // given
        long seconds = -10L;
        // 0.5 seconds
        int nanos = 500_000_000;
        Instant instant = Instant.ofEpochSecond(seconds, nanos);
        // The Instant API normalises the representation, so the total nanoseconds are:
        // (-10 * 1_000_000_000) + 500_000_000 = -9_500_000_000
        BigInteger expected = BigInteger.valueOf(seconds).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(nanos));
        // when
        BigInteger result = InstantConversions.toBigInteger(instant, mockConverter);
        // then
        assertEquals(expected, result, "Negative epoch seconds with nanos should be handled correctly");
    }

    @Test
    void toBigInteger_NonInstantInput_ThrowsClassCastException() {
        // given
        Object notAnInstant = "2023-01-01T00:00:00Z";
        // when / then
        assertThrows(ClassCastException.class, () -> InstantConversions.toBigInteger(notAnInstant, mockConverter), "Passing a non‑Instant object should result in ClassCastException");
    }

    /**
     * Successful conversion cases – each argument supplies the source object,
     * the expected {@link BigInteger} result, and a description used as the
     * test name.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("successfulConversionProvider")
    void toBigInteger_successfulConversions(Object from, BigInteger expected, String description) {
        // when
        BigInteger result = InstantConversions.toBigInteger(from, mockConverter);
        // then
        assertEquals(expected, result, description);
    }

    /**
     * Cases that are expected to throw an exception (null source or wrong type).
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("exceptionConversionProvider")
    void toBigInteger_exceptionCases(Object from, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> InstantConversions.toBigInteger(from, mockConverter), description);
    }
}
