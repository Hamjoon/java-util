package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toLong_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> validInstantProvider() {
        return Stream.of(arguments("Unix epoch (Instant.EPOCH) → 0L", Instant.EPOCH, 0L), arguments("Positive epoch milli Instant → 1234567890L", Instant.ofEpochMilli(1_234_567_890L), 1_234_567_890L), arguments("Negative epoch milli Instant → -1234567890L", Instant.ofEpochMilli(-1_234_567_890L), -1_234_567_890L), arguments("Maximum long epoch milli Instant → Long.MAX_VALUE", Instant.ofEpochMilli(Long.MAX_VALUE), Long.MAX_VALUE), arguments("Minimum long epoch milli Instant → Long.MIN_VALUE", Instant.ofEpochMilli(Long.MIN_VALUE), Long.MIN_VALUE));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(arguments("String value", "2020-01-01T00:00:00Z"), arguments("java.util.Date instance", new java.util.Date()), arguments("LocalDateTime instance", java.time.LocalDateTime.now()));
    }

    @Test
    void toLong_returnsEpochMilli_forInstant() {
        // given
        long expected = 1_617_283_945_123L;
        Instant instant = Instant.ofEpochMilli(expected);
        // when
        long actual = InstantConversions.toLong(instant, mockConverter);
        // then
        assertEquals(expected, actual, "InstantConversions.toLong should return the epoch milli of the provided Instant");
    }

    @Test
    void toLong_throwsNullPointerException_whenArgumentIsNull() {
        // given
        Object nullInstant = null;
        // when / then
        assertThrows(NullPointerException.class, () -> InstantConversions.toLong(nullInstant, mockConverter), "Calling toLong with a null Instant should throw NullPointerException");
    }

    @Test
    void toLong_throwsClassCastException_whenArgumentIsNotInstant() {
        // given
        Object notAnInstant = "2021-01-01T00:00:00Z";
        // when / then
        assertThrows(ClassCastException.class, () -> InstantConversions.toLong(notAnInstant, mockConverter), "Calling toLong with a non‑Instant argument should throw ClassCastException");
    }

    /* --------------------------------------------------------------------- *
     *  Valid Instant → long conversions (parameterised)
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validInstantProvider")
    void toLong_validInstant(String description, Instant instant, long expected) {
        // when
        // converter is ignored
        long actual = InstantConversions.toLong(instant, null);
        // then
        assertEquals(expected, actual, () -> "Expected epoch milli " + expected + " but got " + actual);
    }

    /* --------------------------------------------------------------------- *
     *  Null source argument – expect NullPointerException
     * --------------------------------------------------------------------- */
    @Test
    void toLong_nullInput_throwsNullPointerException() {
        // given
        Object nullInstant = null;
        // when / then
        assertThrows(NullPointerException.class, () -> InstantConversions.toLong(nullInstant, null), "Calling toLong with a null Instant should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     *  Invalid source types – expect ClassCastException
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidTypeProvider")
    void toLong_invalidType_throwsClassCastException(String description, Object invalidInput) {
        // when / then
        assertThrows(ClassCastException.class, () -> InstantConversions.toLong(invalidInput, null), () -> "Expected ClassCastException for input: " + description);
    }

    /* --------------------------------------------------------------------- *
     *  Converter argument is ignored – even if it would throw on use
     * --------------------------------------------------------------------- */
    @Test
    void toLong_converterIgnored_evenIfMockThrows() {
        // given: a mock Converter that throws on any interaction
        Converter throwingMock = Mockito.mock(Converter.class, invocation -> {
            throw new UnsupportedOperationException("Converter should not be used");
        });
        Instant instant = Instant.ofEpochMilli(5_555L);
        long expected = 5_555L;
        // when
        long actual = InstantConversions.toLong(instant, throwingMock);
        // then
        assertEquals(expected, actual, "The method must ignore the Converter argument and return the epoch milli");
    }
}
