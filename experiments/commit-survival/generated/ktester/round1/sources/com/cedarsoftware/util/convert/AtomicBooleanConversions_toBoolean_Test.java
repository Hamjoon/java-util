package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toBoolean_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> provideSuccessfulConversions() {
        // 1. true value, null converter
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        // 2. false value, null converter
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        // 3. true value, non‑null mock converter (recording mock)
        AtomicBoolean trueAtomic2 = new AtomicBoolean(true);
        // 4. false value, non‑null mock converter (recording mock)
        AtomicBoolean falseAtomic2 = new AtomicBoolean(false);
        // 5. mutated from false → true, null converter
        AtomicBoolean mutatedToTrue = new AtomicBoolean(false);
        mutatedToTrue.set(true);
        // 6. mutated from true → false, null converter
        AtomicBoolean mutatedToFalse = new AtomicBoolean(true);
        mutatedToFalse.set(false);
        // 7. true value, converter that would throw if used
        AtomicBoolean trueAtomic3 = new AtomicBoolean(true);
        // 8. false value, converter that would throw if used
        AtomicBoolean falseAtomic3 = new AtomicBoolean(false);
        // Create a converter that throws on any method call.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new UnsupportedOperationException();
        });
        // Create a regular mock converter that records invocations (but we expect none).
        Converter recordingConverter = Mockito.mock(Converter.class);
        return Stream.of(Arguments.of(trueAtomic, null, true), Arguments.of(falseAtomic, null, false), Arguments.of(trueAtomic2, recordingConverter, true), Arguments.of(falseAtomic2, recordingConverter, false), Arguments.of(mutatedToTrue, null, true), Arguments.of(mutatedToFalse, null, false), Arguments.of(trueAtomic3, throwingConverter, true), Arguments.of(falseAtomic3, throwingConverter, false));
    }

    @Test
    void toBoolean_returnsTrueWhenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        boolean result = AtomicBooleanConversions.toBoolean(source, mockConverter);
        // then
        assertTrue(result, "Expected true when source AtomicBoolean holds true");
    }

    @Test
    void toBoolean_returnsFalseWhenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        boolean result = AtomicBooleanConversions.toBoolean(source, mockConverter);
        // then
        assertFalse(result, "Expected false when source AtomicBoolean holds false");
    }

    @Test
    void toBoolean_throwsNpeWhenSourceIsNull() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toBoolean(source, mockConverter), "Expected NullPointerException when source is null");
    }

    /* -------------------------------------------------------------
     *  Successful conversion scenarios (returning a boolean value)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0}, converter={1} ⇒ expected={2}")
    @MethodSource("provideSuccessfulConversions")
    void toBoolean_returnsExpectedValue(Object from, Converter converter, boolean expected) {
        // when
        boolean result = AtomicBooleanConversions.toBoolean(from, converter);
        // then
        assertEquals(expected, result, () -> String.format("Expected %s for source %s", expected, from));
        // Verify that the converter was never used.
        if (converter != null) {
            Mockito.verifyNoInteractions(converter);
        }
    }

    @Test
    void toBoolean_throwsClassCastExceptionWhenSourceIsIncompatible() {
        // given an object that is NOT an AtomicBoolean
        Object source = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toBoolean(source, mockConverter), "Expected ClassCastException for incompatible source type");
    }

    @Test
    void toBoolean_doesNotInteractWithProvidedConverter() {
        // given a normal AtomicBoolean and a mock converter that records interactions
        AtomicBoolean source = new AtomicBoolean(true);
        Converter recordingConverter = Mockito.mock(Converter.class);
        // when
        boolean result = AtomicBooleanConversions.toBoolean(source, recordingConverter);
        // then
        assertTrue(result, "Method should return true for source holding true");
        // Verify absolutely no interaction with the converter.
        Mockito.verifyNoInteractions(recordingConverter);
    }

    @Test
    void toBoolean_ignoresConverterEvenIfItThrowsOnInvocation() {
        // given a converter that would throw on any method call
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new UnsupportedOperationException();
        });
        AtomicBoolean source = new AtomicBoolean(false);
        // when (should NOT throw)
        boolean result = AtomicBooleanConversions.toBoolean(source, throwingConverter);
        // then
        assertFalse(result, "Method must ignore the converter and return the stored value");
    }
}
