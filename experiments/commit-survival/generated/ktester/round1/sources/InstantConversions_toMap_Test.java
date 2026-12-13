package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toMap_Test {

    @Mock
    private Converter // not used by the method, but required by the signature
    converter;

    private static Stream<Arguments> provideInstantsForNormalConversion() {
        return Stream.of(// epoch start (both zero)
        Arguments.of(Instant.ofEpochSecond(0L, 0L), 0L, 0), // typical positive instant with non‑zero nanos
        Arguments.of(Instant.ofEpochSecond(1_622_548_800L, 123_456_789), 1_622_548_800L, 123_456_789), // negative instant (pre‑1970) with half‑second nanos
        Arguments.of(Instant.ofEpochSecond(-31_536_000L, 500_000_000), -31_536_000L, 500_000_000));
    }

    private static Stream<Arguments> provideInvalidSources() {
        return Stream.of(// String
        Arguments.of("2021-01-01T00:00:00Z"), // java.util.Date
        Arguments.of(new java.util.Date()), // Integer
        Arguments.of(Integer.valueOf(5)));
    }

    @Test
    void toMap_returnsCorrectSecondsAndNanos() {
        // given
        long expectedSeconds = 1_622_547_805L;
        int expectedNanos = 123_456_789;
        Instant instant = Instant.ofEpochSecond(expectedSeconds, expectedNanos);
        // when
        Map<String, Object> result = InstantConversions.toMap(instant, converter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertEquals(expectedSeconds, result.get("seconds"));
        assertEquals(expectedNanos, result.get("nanos"));
    }

    @Test
    void toMap_handlesEpochZero() {
        // given
        Instant instant = Instant.ofEpochSecond(0L, 0L);
        // when
        Map<String, Object> result = InstantConversions.toMap(instant, converter);
        // then
        assertEquals(0L, result.get("seconds"));
        assertEquals(0, result.get("nanos"));
    }

    @Test
    void toMap_throwsClassCastException_whenInputIsNotInstant() {
        // given
        Object notAnInstant = "2021-01-01T00:00:00Z";
        // when / then
        assertThrows(ClassCastException.class, () -> InstantConversions.toMap(notAnInstant, converter), "Method should throw ClassCastException for non‑Instant input");
    }

    @ParameterizedTest(name = "{index} => instant={0}, expectedSec={1}, expectedNanos={2}")
    @MethodSource("provideInstantsForNormalConversion")
    void toMap_convertsInstantCorrectly(Instant instant, long expectedSec, int expectedNanos) {
        // When
        Map<String, Object> result = InstantConversions.toMap(instant, converter);
        // Then
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(2, result.size(), "Map must contain exactly two entries");
        assertEquals(expectedSec, result.get("seconds"), "Incorrect seconds value");
        assertEquals(expectedNanos, result.get("nanos"), "Incorrect nanos value");
    }

    @Test
    void toMap_throwsNullPointerException_whenFromIsNull() {
        // When / Then
        assertThrows(NullPointerException.class, () -> InstantConversions.toMap(null, converter), "Method should throw NullPointerException for null `from` argument");
    }

    @ParameterizedTest(name = "{index} => invalidInput={0}")
    @MethodSource("provideInvalidSources")
    void toMap_throwsClassCastException_forInvalidSource(Object invalidInput) {
        // When / Then
        assertThrows(ClassCastException.class, () -> InstantConversions.toMap(invalidInput, converter), "Method should throw ClassCastException for non‑Instant input");
    }
}
