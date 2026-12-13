package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.DateTimeException;
import java.util.stream.Stream;
import static org.mockito.Mockito.reset;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toLong_Test {

    /**
     * Mocked Converter – not used by the method under test but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        // (MockitoExtension already resets mocks, but explicit reset makes intent clear.)
        org.mockito.Mockito.reset(mockConverter);
    }

    private static Stream<Arguments> validInstantProvider() {
        return Stream.of(Arguments.of("A normal Instant (123,456,789 ms after the epoch) should be converted to the same long value.", Instant.ofEpochMilli(123_456_789L), 123_456_789L), Arguments.of("The epoch Instant (0 ms) must return 0.", Instant.ofEpochMilli(0L), 0L), Arguments.of("An Instant before the epoch (‑1 ms) should return a negative long.", Instant.ofEpochMilli(-1L), -1L));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of("Passing a String (or any non‑Instant type) should cause a ClassCastException.", "2020-01-01T00:00:00Z"), Arguments.of("A java.util.Date is not an Instant; the cast fails.", new java.util.Date()));
    }

    private static Stream<Arguments> boundaryInstantProvider() {
        return Stream.of(Arguments.of("Instant.MIN is far before the epoch; toEpochMilli() throws DateTimeException because the value is out of range.", Instant.MIN), Arguments.of("Instant.MAX is far after the epoch; toEpochMilli() throws DateTimeException because the value is out of range.", Instant.MAX));
    }

    @Test
    void toLong_returnsEpochMilli_ofInstant() {
        // GIVEN
        Instant instant = Instant.parse("2023-08-15T12:34:56.789Z");
        long expected = instant.toEpochMilli();
        // WHEN
        long actual = InstantConversions.toLong(instant, mockConverter);
        // THEN
        assertEquals(expected, actual, "The epoch milli returned should match Instant.toEpochMilli()");
    }

    @Test
    void toLong_nullInstant_throwsNullPointerException() {
        // GIVEN
        Object nullInstant = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toLong(nullInstant, mockConverter), "Passing a null Instant should result in NPE because the method casts without a null‑check");
    }

    /**
     * Valid Instant conversions – the method should return the exact epoch‑millis value.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validInstantProvider")
    void toLong_validInstants(String description, Instant input, long expected) {
        // WHEN
        // converter can be null
        long actual = InstantConversions.toLong(input, null);
        // THEN
        assertEquals(expected, actual, description);
    }

    /**
     * Passing a {@code null} Converter must not affect the result.
     */
    @Test
    void toLong_nullConverter_isIgnored() {
        // GIVEN
        Instant instant = Instant.ofEpochMilli(987_654_321L);
        long expected = instant.toEpochMilli();
        // WHEN
        long actual = InstantConversions.toLong(instant, null);
        // THEN
        assertEquals(expected, actual, "The method does not use the Converter argument, so passing null must still work for a valid Instant.");
    }

    /**
     * Invalid source types – the cast to {@link Instant} should fail with {@link ClassCastException}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidTypeProvider")
    void toLong_invalidTypes(String description, Object input) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> InstantConversions.toLong(input, null), description);
    }

    /**
     * Boundary Instants – {@link Instant#toEpochMilli()} throws {@link DateTimeException}
     * when the value cannot be represented as a millisecond offset from the epoch.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryInstantProvider")
    void toLong_boundaryInstants(String description, Instant input) {
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> InstantConversions.toLong(input, null), description);
    }
}
