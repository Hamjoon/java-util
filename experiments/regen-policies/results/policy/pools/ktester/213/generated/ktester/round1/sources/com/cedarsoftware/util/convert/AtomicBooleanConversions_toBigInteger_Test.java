package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toBigInteger_Test {

    /**
     * The Converter is a dependency of the method under test, but the implementation does not use it.
     *  We therefore provide a mock instance – it satisfies the signature without pulling in any real
     *  conversion logic.
     */
    @Mock
    Converter mockConverter;

    private static Stream<Arguments> normalCasesProvider() {
        // 1. true value, null converter
        AtomicBoolean trueAb = new AtomicBoolean(true);
        // 2. false value, null converter
        AtomicBoolean falseAb = new AtomicBoolean(false);
        // 3. true value, converter that would throw if called
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new IllegalStateException("Converter should not be called");
        });
        // 4. false value, converter that records invocation (but should not be called)
        Converter recordingConverter = mock(Converter.class);
        return Stream.of(Arguments.of("AtomicBoolean true → BigInteger.ONE (null converter)", trueAb, null, BigInteger.ONE), Arguments.of("AtomicBoolean false → BigInteger.ZERO (null converter)", falseAb, null, BigInteger.ZERO), Arguments.of("AtomicBoolean true → BigInteger.ONE (converter that would throw)", trueAb, throwingConverter, BigInteger.ONE), Arguments.of("AtomicBoolean false → BigInteger.ZERO (converter that records invocation)", falseAb, recordingConverter, BigInteger.ZERO));
    }

    private static Stream<Arguments> exceptionalCasesProvider() {
        // 1. null source → NullPointerException
        // 2. non‑AtomicBoolean source (plain Boolean) → ClassCastException
        return Stream.of(Arguments.of("null source → NullPointerException", null, null, NullPointerException.class), Arguments.of("plain Boolean source → ClassCastException", Boolean.TRUE, null, ClassCastException.class));
    }

    private static Stream<Arguments> getExceptionCasesProvider() {
        // Mock AtomicBoolean where get() throws IllegalStateException
        AtomicBoolean illegalStateAb = mock(AtomicBoolean.class);
        when(illegalStateAb.get()).thenThrow(new IllegalStateException("forced"));
        // Mock AtomicBoolean where get() throws a generic RuntimeException
        AtomicBoolean runtimeAb = mock(AtomicBoolean.class);
        when(runtimeAb.get()).thenThrow(new RuntimeException("runtime"));
        return Stream.of(Arguments.of("AtomicBoolean#get() throws IllegalStateException → propagate", illegalStateAb, IllegalStateException.class), Arguments.of("AtomicBoolean#get() throws RuntimeException → propagate", runtimeAb, RuntimeException.class));
    }

    @Test
    void toBigInteger_trueAtomicBoolean_returnsOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        BigInteger result = AtomicBooleanConversions.toBigInteger(source, mockConverter);
        // then
        assertEquals(BigInteger.ONE, result, "AtomicBoolean true should convert to BigInteger.ONE");
    }

    @Test
    void toBigInteger_falseAtomicBoolean_returnsZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        BigInteger result = AtomicBooleanConversions.toBigInteger(source, mockConverter);
        // then
        assertEquals(BigInteger.ZERO, result, "AtomicBoolean false should convert to BigInteger.ZERO");
    }

    @Test
    void toBigInteger_nullSource_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toBigInteger(source, mockConverter), "Passing null should result in NullPointerException");
    }

    @Test
    void toBigInteger_nonAtomicBooleanSource_throwsClassCastException() {
        // given
        Object source = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toBigInteger(source, mockConverter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalCasesProvider")
    void toBigInteger_normalCases(String description, AtomicBoolean source, Converter converter, BigInteger expected) {
        // when
        BigInteger result = AtomicBooleanConversions.toBigInteger(source, converter);
        // then
        assertEquals(expected, result, description);
        // The method must not touch the Converter – verify zero interactions.
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionalCasesProvider")
    void toBigInteger_exceptionalCases(String description, Object source, Converter converter, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> AtomicBooleanConversions.toBigInteger(source, converter), description);
    }

    @Test
    void toBigInteger_exceptionalCases_handleNonExceptionScenarios() {
        // false with recording converter
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter recordingConverter = mock(Converter.class);
        BigInteger resultFalse = AtomicBooleanConversions.toBigInteger(falseAb, recordingConverter);
        assertEquals(BigInteger.ZERO, resultFalse, "False AtomicBoolean should yield ZERO even with a converter");
        verifyNoInteractions(recordingConverter);
        // true with unexpected‑return converter (no stubbing needed)
        AtomicBoolean trueAb = new AtomicBoolean(true);
        Converter unexpectedConverter = mock(Converter.class);
        BigInteger resultTrue = AtomicBooleanConversions.toBigInteger(trueAb, unexpectedConverter);
        assertEquals(BigInteger.ONE, resultTrue, "True AtomicBoolean should yield ONE even with a converter");
        verifyNoInteractions(unexpectedConverter);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("getExceptionCasesProvider")
    void toBigInteger_getExceptionCases(String description, AtomicBoolean source, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> AtomicBooleanConversions.toBigInteger(source, null), description);
    }
}
