package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class AtomicLongConversions_toAtomicLong_Test {

    @Mock
    private Converter // not used by the method, but required for signature
    mockConverter;

    private static Stream<Arguments> normalConversionProvider() {
        // case 1: normal value, null converter (null is allowed – method does not use it)
        AtomicLong a1 = new AtomicLong(123L);
        // case 2: edge value Long.MAX_VALUE, a dummy converter (mocked)
        AtomicLong a2 = new AtomicLong(Long.MAX_VALUE);
        Converter dummy = Mockito.mock(Converter.class);
        return Stream.of(arguments(a1, null, 123L), arguments(a2, dummy, Long.MAX_VALUE));
    }

    private static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(arguments(new AtomicLong(0L), 0L), arguments(new AtomicLong(Long.MIN_VALUE), Long.MIN_VALUE), arguments(new AtomicLong(-1L), -1L));
    }

    @Test
    void toAtomicLongCreatesNewInstanceWithSameValue() {
        // given
        AtomicLong original = new AtomicLong(12345L);
        // when
        AtomicLong result = AtomicLongConversions.toAtomicLong(original, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(original.get(), result.get(), "Result should contain the same long value");
        assertNotSame(original, result, "Result should be a different instance (a copy)");
    }

    @Test
    void toAtomicLongNullInputThrowsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicLongConversions.toAtomicLong(nullObj, mockConverter), "Calling with null should throw NullPointerException");
    }

    @Test
    void toAtomicLongInvalidTypeThrowsClassCastException() {
        // given
        Object notAnAtomicLong = "some string";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicLongConversions.toAtomicLong(notAnAtomicLong, mockConverter), "Calling with a non‑AtomicLong object should throw ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Normal conversion – parameterised
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("normalConversionProvider")
    void toAtomicLongNormalConversion(Object from, Converter converter, long expectedValue) {
        // when
        AtomicLong result = AtomicLongConversions.toAtomicLong(from, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(expectedValue, result.get(), "Result should contain the expected long value");
        // ensure a *new* instance is returned
        assertNotSame(from, result, "Result must be a different instance from the input AtomicLong");
    }

    /* -------------------------------------------------------------
     *  Boundary numeric values – parameterised
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("boundaryValuesProvider")
    void toAtomicLongBoundaryValues(AtomicLong input, long expected) {
        // when
        AtomicLong result = AtomicLongConversions.toAtomicLong(input, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(expected, result.get(), "Result should preserve the boundary numeric value");
        assertNotSame(input, result, "Result must be a new instance, not the original");
    }

    /* -------------------------------------------------------------
     *  Converter ignored even when it has side effects
     * ------------------------------------------------------------- */
    @Test
    void toAtomicLongConverterWithSideEffectsIsNeverInvoked() {
        // given: a converter that throws on any method call
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        AtomicLong source = new AtomicLong(42L);
        // when
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, throwingConverter);
        // then
        assertNotNull(result);
        assertEquals(42L, result.get(), "Result must contain the original value");
        assertNotSame(source, result, "Result must be a new instance");
        // verify that the converter was never interacted with
        Mockito.verifyNoInteractions(throwingConverter);
    }
}
