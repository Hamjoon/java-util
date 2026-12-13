package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toBigDecimal_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    mockConverter;

    private static Stream<Arguments> successfulConversionProvider() {
        // Normal true/false with null converter
        return Stream.of(Arguments.of(new AtomicBoolean(true), null, BigDecimal.ONE), Arguments.of(new AtomicBoolean(false), null, BigDecimal.ZERO), // Non‑null converter (real mock) – should be ignored
        Arguments.of(new AtomicBoolean(true), mockConverterInstance(), BigDecimal.ONE), Arguments.of(new AtomicBoolean(false), mockConverterInstance(), BigDecimal.ZERO), // Converter that would throw if invoked – method must not call it
        Arguments.of(new AtomicBoolean(true), throwingConverter(), BigDecimal.ONE), Arguments.of(new AtomicBoolean(false), throwingConverter(), BigDecimal.ZERO));
    }

    /**
     * Helper that creates a fresh Mockito mock of {@link Converter}
     * with no stubbing (used for the “non‑null but ignored” cases).
     */
    private static Converter mockConverterInstance() {
        return mock(Converter.class);
    }

    /**
     * Helper that creates a mock Converter whose {@code convert} method throws
     * a RuntimeException. The test verifies that {@code toBigDecimal} never calls it.
     */
    private static Converter throwingConverter() {
        Converter c = mock(Converter.class);
        when(c.convert(any(), any())).thenThrow(new RuntimeException("Should not be called"));
        return c;
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Null source – NullPointerException when the cast succeeds and get() is called
        Arguments.of(null, NullPointerException.class), // Wrong type – ClassCastException at the cast operation
        Arguments.of(Boolean.TRUE, ClassCastException.class), Arguments.of(new AtomicInteger(5), ClassCastException.class), Arguments.of("some string", ClassCastException.class));
    }

    @Test
    @DisplayName("toBigDecimal returns BigDecimal.ONE when AtomicBoolean is true")
    void toBigDecimal_trueReturnsOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(BigDecimal.ONE, result, "Expected BigDecimal.ONE for true AtomicBoolean");
    }

    @Test
    @DisplayName("toBigDecimal returns BigDecimal.ZERO when AtomicBoolean is false")
    void toBigDecimal_falseReturnsZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(BigDecimal.ZERO, result, "Expected BigDecimal.ZERO for false AtomicBoolean");
    }

    @Test
    @DisplayName("toBigDecimal throws ClassCastException for non‑AtomicBoolean input")
    void toBigDecimal_invalidInputThrowsException() {
        // given
        Object notAtomicBoolean = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toBigDecimal(notAtomicBoolean, mockConverter), "Expected ClassCastException when input is not an AtomicBoolean");
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1} → expected={2}")
    @MethodSource("successfulConversionProvider")
    @DisplayName("toBigDecimal returns expected BigDecimal for valid AtomicBoolean inputs")
    void toBigDecimal_successful(Object from, Converter converter, BigDecimal expected) {
        // when
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(from, converter);
        // then
        assertEquals(expected, result, () -> "Expected " + expected + " but got " + result);
        // The method never uses the Converter, verify no interaction.
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }

    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("exceptionConversionProvider")
    @DisplayName("toBigDecimal throws expected exception for invalid inputs")
    void toBigDecimal_exceptions(Object from, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> AtomicBooleanConversions.toBigDecimal(from, null), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}
