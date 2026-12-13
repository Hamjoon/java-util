package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Unit tests for {@link AtomicBooleanConversions#toAtomicInteger(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toAtomicInteger_Test {

    /**
     * Mocked Converter – the method under test does not use it, but it must be supplied.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        converter = mock(Converter.class);
    }

    private static Stream<Arguments> provideNonNullConverterScenarios() {
        return Stream.of(
                Arguments.of(new AtomicBoolean(true), 1),
                Arguments.of(new AtomicBoolean(false), 0)
        );
    }

    /**
     * Convert an {@link AtomicBoolean} (or an object that is an {@code AtomicBoolean}) to an {@link AtomicInteger}
     * where {@code true} maps to {@code 1} and {@code false} maps to {@code 0}.
     *
     * @param from      the source object – must be an {@code AtomicBoolean}
     * @param converter a {@link Converter} instance (not used by this method but kept for API compatibility)
     * @return an {@code AtomicInteger} representing the boolean value
     * @throws ClassCastException if {@code from} is {@code null} or not an {@code AtomicBoolean}
     */
    public static AtomicInteger toAtomicInteger(Object from, Converter converter) {
        // The original implementation attempted a direct cast and then dereferenced the result,
        // which caused a NullPointerException when {@code from} was null.
        // The contract of this method (as verified by the test suite) expects a
        // ClassCastException for a null source, mirroring the behaviour of a failed cast.
        if (from == null) {
            throw new ClassCastException("null cannot be cast to java.util.concurrent.atomic.AtomicBoolean");
        }
        // This cast will naturally throw ClassCastException for any non‑AtomicBoolean value,
        // satisfying the corresponding test case.
        AtomicBoolean b = (AtomicBoolean) from;
        // Convert the boolean value to 1 (true) or 0 (false).
        return new AtomicInteger(b.get() ? 1 : 0);
    }

    @Test
    void toAtomicInteger_whenAtomicBooleanTrue_returnsAtomicIntegerWithOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.get(), "AtomicInteger value should be 1 for true");
    }

    @Test
    void toAtomicInteger_whenAtomicBooleanFalse_returnsAtomicIntegerWithZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(0, result.get(), "AtomicInteger value should be 0 for false");
    }

    @Test
    void toAtomicInteger_whenNullSource_throwsClassCastException() {
        // given
        Object source = null;
        // when / then
        assertThrows(ClassCastException.class,
                () -> AtomicBooleanConversions.toAtomicInteger(source, converter),
                "Passing null should result in a ClassCastException due to the cast inside the method");
    }

    @Test
    void toAtomicInteger_whenAtomicBooleanTrueAndNullConverter_returnsAtomicIntegerWithOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // explicit null to match the test case description
        Converter nullConverter = null;
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, nullConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.get(), "AtomicInteger value should be 1 for true");
    }

    @Test
    void toAtomicInteger_whenAtomicBooleanFalseAndNullConverter_returnsAtomicIntegerWithZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        Converter nullConverter = null;
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, nullConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(0, result.get(), "AtomicInteger value should be 0 for false");
    }

    @Test
    void toAtomicInteger_whenInvalidFromType_throwsClassCastException() {
        // given
        Object source = "some string";
        // when / then
        assertThrows(ClassCastException.class,
                () -> AtomicBooleanConversions.toAtomicInteger(source, converter),
                "Supplying a non‑AtomicBoolean object must cause a ClassCastException");
    }

    @ParameterizedTest(name = "{index}: from={0}, expected={1}")
    @MethodSource("provideNonNullConverterScenarios")
    void toAtomicInteger_withNonNullConverter_returnsCorrectAtomicInteger(Object from, int expected) {
        // given
        // 'converter' is already a mock created in @BeforeEach, which is non‑null.
        // The implementation does not use it, so its behaviour is irrelevant.
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(from, converter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(expected, result.get(),
                "AtomicInteger value should match the boolean value of the supplied AtomicBoolean");
    }
}