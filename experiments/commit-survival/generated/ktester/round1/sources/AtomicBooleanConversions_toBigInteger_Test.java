package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toBigInteger_Test {

    /**
     * Mocked Converter – not used by the method under test.
     */
    @Mock
    private Converter converter;

    /**
     * Mocked Converter – not used by the method under test.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock automatically via the @Mock annotation.
        // Reset any previous interactions to keep each test isolated.
        Mockito.reset(converter);
    }

    /**
     * Provides combinations of {@code AtomicBoolean} values and
     * {@code Converter} instances (null or a mock) together with the
     * expected {@link BigInteger} result.
     */
    private static Stream<Arguments> validInputProvider() {
        return Stream.of(// true → ONE
        Arguments.of(new AtomicBoolean(true), null, BigInteger.ONE), Arguments.of(new AtomicBoolean(true), mock(Converter.class), BigInteger.ONE), // false → ZERO
        Arguments.of(new AtomicBoolean(false), null, BigInteger.ZERO), Arguments.of(new AtomicBoolean(false), mock(Converter.class), BigInteger.ZERO));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(42)), Arguments.of("true"));
    }

    @Test
    void toBigInteger_returnsOneWhenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        BigInteger result = AtomicBooleanConversions.toBigInteger(source, converter);
        // then
        assertEquals(BigInteger.ONE, result, "Expected ONE for true AtomicBoolean");
        // The converter should not have been interacted with.
        verifyNoInteractions(converter);
    }

    @Test
    void toBigInteger_returnsZeroWhenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        BigInteger result = AtomicBooleanConversions.toBigInteger(source, converter);
        // then
        assertEquals(BigInteger.ZERO, result, "Expected ZERO for false AtomicBoolean");
        verifyNoInteractions(converter);
    }

    @Test
    void toBigInteger_throwsClassCastExceptionWhenSourceIsNotAtomicBoolean() {
        // given
        Object notAtomic = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toBigInteger(notAtomic, converter), "Expected ClassCastException for non‑AtomicBoolean source");
        verifyNoInteractions(converter);
    }

    @Test
    void toBigInteger_throwsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toBigInteger(nullSource, mockConverter), "Expected NullPointerException when source is null");
        verifyNoInteractions(mockConverter);
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1} → {2}")
    @MethodSource("validInputProvider")
    void toBigInteger_returnsExpectedValueForValidInputs(AtomicBoolean from, Converter converter, BigInteger expected) {
        // When
        BigInteger result = AtomicBooleanConversions.toBigInteger(from, converter);
        // Then
        assertEquals(expected, result, () -> "Expected " + expected + " for AtomicBoolean value " + from.get());
        // The method never touches the converter, regardless of null / mock.
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("invalidTypeProvider")
    void toBigInteger_throwsClassCastExceptionForInvalidFrom(Object invalidFrom) {
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toBigInteger(invalidFrom, mockConverter), "Expected ClassCastException for non‑AtomicBoolean source");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBigInteger_ignoresNonNullConverter() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        Converter anotherMock = mock(Converter.class);
        // when
        BigInteger result = AtomicBooleanConversions.toBigInteger(source, anotherMock);
        // then
        assertEquals(BigInteger.ONE, result, "Converter should be ignored and ONE returned for true");
        verifyNoInteractions(anotherMock);
    }
}
