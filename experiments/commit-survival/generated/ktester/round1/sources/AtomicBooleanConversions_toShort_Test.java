package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toShort_Test {

    @Mock
    Converter // mocked – not used by the method but required by the signature
    converter;

    @Mock
    Converter // not used by the method but created by Mockito
    ignoredMockConverter;

    private static Stream<Arguments> provideSuccessfulConversions() {
        // a dummy (non‑null) converter – a plain Mockito mock
        Converter dummyConverter = Mockito.mock(Converter.class);
        // a converter that throws on any interaction – still ignored by toShort
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        // AtomicBoolean that is mutated before conversion
        AtomicBoolean mutatedToTrue = new AtomicBoolean(false);
        mutatedToTrue.set(true);
        AtomicBoolean mutatedToFalse = new AtomicBoolean(true);
        mutatedToFalse.set(false);
        return Stream.of(// true value, null converter
        arguments(new AtomicBoolean(true), null, CommonValues.SHORT_ONE, "AtomicBoolean true with null converter → SHORT_ONE"), // false value, null converter
        arguments(new AtomicBoolean(false), null, CommonValues.SHORT_ZERO, "AtomicBoolean false with null converter → SHORT_ZERO"), // true value, dummy non‑null converter
        arguments(new AtomicBoolean(true), dummyConverter, CommonValues.SHORT_ONE, "AtomicBoolean true with dummy converter → SHORT_ONE"), // true value, throwing converter (should be ignored)
        arguments(new AtomicBoolean(true), throwingConverter, CommonValues.SHORT_ONE, "AtomicBoolean true with throwing converter → SHORT_ONE"), // false value, throwing converter (should be ignored)
        arguments(new AtomicBoolean(false), throwingConverter, CommonValues.SHORT_ZERO, "AtomicBoolean false with throwing converter → SHORT_ZERO"), // mutated to true
        arguments(mutatedToTrue, null, CommonValues.SHORT_ONE, "AtomicBoolean mutated to true before conversion → SHORT_ONE"), // mutated to false
        arguments(mutatedToFalse, null, CommonValues.SHORT_ZERO, "AtomicBoolean mutated to false before conversion → SHORT_ZERO"));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// null source should cause NPE
        arguments(null, null, NullPointerException.class, "Null source should trigger NullPointerException"), // non‑AtomicBoolean source should cause ClassCastException
        arguments(new Object(), null, ClassCastException.class, "Non‑AtomicBoolean source should trigger ClassCastException"));
    }

    @Test
    @DisplayName("toShort returns SHORT_ONE when AtomicBoolean is true")
    void toShort_returnsOne_whenTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Short result = AtomicBooleanConversions.toShort(source, ignoredMockConverter);
        // then
        assertEquals(CommonValues.SHORT_ONE, result, "Expected SHORT_ONE (1) for a true AtomicBoolean");
    }

    @Test
    @DisplayName("toShort returns SHORT_ZERO when AtomicBoolean is false")
    void toShort_returnsZero_whenFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Short result = AtomicBooleanConversions.toShort(source, ignoredMockConverter);
        // then
        assertEquals(CommonValues.SHORT_ZERO, result, "Expected SHORT_ZERO (0) for a false AtomicBoolean");
    }

    @Test
    @DisplayName("toShort throws NullPointerException when source is null")
    void toShort_throwsNPE_whenSourceIsNull() {
        // given
        AtomicBoolean source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toShort(source, ignoredMockConverter), "Casting null to AtomicBoolean yields null, and calling get() should NPE");
    }

    @Test
    @DisplayName("toShort throws ClassCastException when source is not AtomicBoolean")
    void toShort_throwsClassCast_whenInvalidSource() {
        // given
        Object notAtomicBoolean = new Object();
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toShort(notAtomicBoolean, ignoredMockConverter), "Providing a non‑AtomicBoolean source should result in ClassCastException");
    }

    /**
     * Successful conversion cases – the method should return the expected Short
     * value regardless of the converter supplied (null, dummy mock, or throwing mock).
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideSuccessfulConversions")
    void toShort_returnsExpectedShort(Object from, Converter converter, Short expected, String description) {
        // when
        Short result = AtomicBooleanConversions.toShort(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    /**
     * Exception cases – the method should throw the expected exception type.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideExceptionCases")
    void toShort_throwsExpectedException(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> AtomicBooleanConversions.toShort(from, converter), description);
    }
}
