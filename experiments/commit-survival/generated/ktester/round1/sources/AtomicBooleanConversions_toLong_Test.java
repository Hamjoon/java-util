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

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toLong_Test {

    /**
     * Mocked {@link Converter} – the conversion logic does not use it, but the method signature requires it.
     */
    @Mock
    Converter converter;

    /**
     * Mocked {@link Converter}. The method under test does not use it, but we keep it for signature compatibility.
     */
    @Mock
    Converter mockConverter;

    private static Stream<Arguments> trueFalseProvider() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), CommonValues.LONG_ONE, "true"), Arguments.of(new AtomicBoolean(false), CommonValues.LONG_ZERO, "false"));
    }

    @Test
    void toLong_returnsOne_whenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Long result = AtomicBooleanConversions.toLong(source, converter);
        // then
        assertEquals(CommonValues.LONG_ONE, result, "Conversion of AtomicBoolean(true) should yield LONG_ONE");
    }

    @Test
    void toLong_returnsZero_whenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Long result = AtomicBooleanConversions.toLong(source, converter);
        // then
        assertEquals(CommonValues.LONG_ZERO, result, "Conversion of AtomicBoolean(false) should yield LONG_ZERO");
    }

    @Test
    void toLong_throwsClassCastException_whenSourceIsNotAtomicBoolean() {
        // given
        Object notAtomicBoolean = Integer.valueOf(5);
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toLong(notAtomicBoolean, mockConverter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }

    @ParameterizedTest(name = "toLong returns {2} when AtomicBoolean is {2} and converter is null")
    @MethodSource("trueFalseProvider")
    void toLong_returnsExpectedValue_whenConverterIsNull(AtomicBoolean source, Long expected, String description) {
        // when
        Long result = AtomicBooleanConversions.toLong(source, null);
        // then
        assertEquals(expected, result, "Conversion of AtomicBoolean(" + description + ") with null converter should yield " + expected);
    }

    @ParameterizedTest(name = "toLong returns {2} when AtomicBoolean is {2} and a non‑null Converter is supplied")
    @MethodSource("trueFalseProvider")
    void toLong_returnsExpectedValue_whenConverterIsNonNull(AtomicBoolean source, Long expected, String description) {
        // when
        Long result = AtomicBooleanConversions.toLong(source, mockConverter);
        // then
        assertEquals(expected, result, "Conversion of AtomicBoolean(" + description + ") with non‑null converter should yield " + expected);
    }

    @Test
    void toLong_throwsNullPointerException_whenSourceIsNull() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toLong(nullSource, mockConverter), "Passing a null source should result in NullPointerException");
    }

    @Test
    void toLong_doesNotMutateSourceAtomicBoolean_true() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        boolean original = source.get();
        // when
        Long result = AtomicBooleanConversions.toLong(source, mockConverter);
        // then
        assertEquals(CommonValues.LONG_ONE, result, "Result should be LONG_ONE for true value");
        assertEquals(original, source.get(), "The source AtomicBoolean must remain unchanged after conversion");
    }

    @Test
    void toLong_doesNotMutateSourceAtomicBoolean_false() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        boolean original = source.get();
        // when
        Long result = AtomicBooleanConversions.toLong(source, mockConverter);
        // then
        assertEquals(CommonValues.LONG_ZERO, result, "Result should be LONG_ZERO for false value");
        assertEquals(original, source.get(), "The source AtomicBoolean must remain unchanged after conversion");
    }
}
