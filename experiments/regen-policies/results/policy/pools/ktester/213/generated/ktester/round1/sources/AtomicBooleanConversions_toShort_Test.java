package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toShort_Test {

    /**
     * The mock Converter is sufficient – the implementation of {@code toShort} does not use it.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> normalBehaviourProvider() {
        return Stream.of(// true value, null converter
        arguments(new AtomicBoolean(true), null, CommonValues.SHORT_ONE), // false value, null converter
        arguments(new AtomicBoolean(false), null, CommonValues.SHORT_ZERO), // true value, regular mock (unused)
        arguments(new AtomicBoolean(true), MockitoExtension.class.cast(null), CommonValues.SHORT_ONE), // false value, regular mock (unused)
        arguments(new AtomicBoolean(false), MockitoExtension.class.cast(null), CommonValues.SHORT_ZERO));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(// plain Boolean
        arguments(Boolean.TRUE), // other atomic type
        arguments(new java.util.concurrent.atomic.AtomicInteger(5)), // completely unrelated type
        arguments("just a string"));
    }

    @Test
    void toShort_returnsOneWhenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Short result = AtomicBooleanConversions.toShort(source, mockConverter);
        // then
        assertEquals(Short.valueOf((short) 1), result, "AtomicBoolean true should be converted to Short value 1");
    }

    @Test
    void toShort_returnsZeroWhenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Short result = AtomicBooleanConversions.toShort(source, mockConverter);
        // then
        assertEquals(Short.valueOf((short) 0), result, "AtomicBoolean false should be converted to Short value 0");
    }

    @Test
    void toShort_throwsClassCastExceptionWhenSourceIsNotAtomicBoolean() {
        // given
        Object notAtomic = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toShort(notAtomic, mockConverter), "Passing a non‑AtomicBoolean should result in a ClassCastException");
    }

    @Test
    void toShort_throwsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toShort(nullSource, mockConverter), "Passing null as the source should result in a NullPointerException");
    }

    @ParameterizedTest(name = "{index} => from={0}, converter={1}, expected={2}")
    @MethodSource("normalBehaviourProvider")
    void toShort_normalBehaviour(AtomicBoolean from, Converter converter, Short expected) {
        // when
        Short result = AtomicBooleanConversions.toShort(from, converter);
        // then
        assertEquals(expected, result, () -> "AtomicBoolean " + from.get() + " should be converted to " + expected);
    }

    @Test
    void toShort_ignoresMisbehavingConverter_whenAtomicIsTrue() {
        // given a misbehaving mock that throws on any interaction
        Converter explodingConverter = org.mockito.Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Short result = AtomicBooleanConversions.toShort(source, explodingConverter);
        // then
        assertEquals(CommonValues.SHORT_ONE, result, "Method must ignore the misbehaving Converter and return SHORT_ONE for true");
    }

    @Test
    void toShort_ignoresMisbehavingConverter_whenAtomicIsFalse() {
        // given a misbehaving mock that throws on any interaction
        Converter explodingConverter = org.mockito.Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Short result = AtomicBooleanConversions.toShort(source, explodingConverter);
        // then
        assertEquals(CommonValues.SHORT_ZERO, result, "Method must ignore the misbehaving Converter and return SHORT_ZERO for false");
    }
}
