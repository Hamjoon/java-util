package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AtomicIntegerConversions_toAtomicInteger_Test {

    /**
     * Mocked Converter – not used by the method but required for the signature.
     */
    @Mock
    private Converter mockConverter;

    /* -------------------------------------------------------------
     *  Group: Valid conversion - normal behavior
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(42), 42, "regular value"), Arguments.of(new AtomicInteger(Integer.MAX_VALUE), Integer.MAX_VALUE, "max int"), Arguments.of(new AtomicInteger(Integer.MIN_VALUE), Integer.MIN_VALUE, "min int"));
    }

    /* -------------------------------------------------------------
     *  Group: Valid conversion - zero and small values
     * ------------------------------------------------------------- */
    private static Stream<Arguments> smallValuesProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(0), 0, "zero value"), Arguments.of(new AtomicInteger(1), 1, "small positive"), Arguments.of(new AtomicInteger(-1), -1, "small negative"));
    }

    /* -------------------------------------------------------------
     *  Group: Valid conversion - instance independence
     * ------------------------------------------------------------- */
    private static Stream<Arguments> independenceProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(5), 5, 10, "original changed after conversion (small)"), Arguments.of(new AtomicInteger(Integer.MAX_VALUE - 1), Integer.MAX_VALUE - 1, 0, "original changed after conversion (large)"));
    }

    /* -------------------------------------------------------------
     *  Group: Error handling - invalid inputs
     * ------------------------------------------------------------- */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of(null, mock(Converter.class), NullPointerException.class, "null source should trigger NPE"), Arguments.of(Integer.valueOf(10), mock(Converter.class), ClassCastException.class, "Integer (non‑AtomicInteger) should trigger CCE"), Arguments.of("some string", null, ClassCastException.class, "String input should trigger CCE"));
    }

    /**
     * Verify that a new AtomicInteger is created with the same int value as the source.
     */
    @Test
    void toAtomicInteger_copiesValueAndCreatesNewInstance() {
        // GIVEN
        AtomicInteger source = new AtomicInteger(42);
        // WHEN
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(source.intValue(), result.intValue(), "Result should contain the same int value as the source");
        assertNotSame(source, result, "Result should be a different instance from the source");
    }

    /**
     * Verify that passing a non‑AtomicInteger object results in a ClassCastException.
     */
    @Test
    void toAtomicInteger_nonAtomicInteger_throwsClassCastException() {
        // GIVEN
        Object notAnAtomicInt = "not an atomic integer";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> AtomicIntegerConversions.toAtomicInteger(notAnAtomicInt, mockConverter), "Casting a non‑AtomicInteger should throw ClassCastException");
    }

    /**
     * Verify that a null source triggers a NullPointerException (as the method casts without check).
     */
    @Test
    void toAtomicInteger_nullSource_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> AtomicIntegerConversions.toAtomicInteger(nullSource, mockConverter), "Passing null as the source should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalConversionProvider")
    void toAtomicInteger_normalConversion_copiesValueAndCreatesNewInstance(AtomicInteger source, int expected, String description) {
        // WHEN
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.intValue(), "Result should contain the same int value as the source");
        assertNotSame(source, result, "Result must be a different instance from the source");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("smallValuesProvider")
    void toAtomicInteger_smallValues_copiesCorrectly(AtomicInteger source, int expected, String description) {
        // WHEN
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, mockConverter);
        // THEN
        assertEquals(expected, result.intValue(), "Result should preserve the small value");
        assertNotSame(source, result, "Result must be a new instance, not the original");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("independenceProvider")
    void toAtomicInteger_independence_originalMutationDoesNotAffectResult(AtomicInteger original, int expectedOriginalValue, int newValue, String description) {
        // GIVEN
        AtomicInteger copy = AtomicIntegerConversions.toAtomicInteger(original, mockConverter);
        assertEquals(expectedOriginalValue, copy.intValue(), "Pre‑condition: copy must contain the original value");
        // WHEN: mutate the original after conversion
        original.set(newValue);
        // THEN: the copy must remain unchanged
        assertEquals(expectedOriginalValue, copy.intValue(), "Copy must remain unchanged after the original is mutated");
    }

    /* -------------------------------------------------------------
     *  Group: Valid conversion - converter argument ignored
     * ------------------------------------------------------------- */
    @Test
    void toAtomicInteger_converterIgnored_evenIfThrowing() {
        // GIVEN: a Converter that throws on any method call
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        AtomicInteger source = new AtomicInteger(7);
        // WHEN
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, throwingConverter);
        // THEN
        assertNotNull(result);
        assertEquals(7, result.intValue(), "Result should contain the same value as the source");
        assertNotSame(source, result, "Result must be a new instance");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidInputProvider")
    void toAtomicInteger_invalidInputs_throwExpectedException(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> AtomicIntegerConversions.toAtomicInteger(from, converter), description);
    }

    /* -------------------------------------------------------------
     *  Group: Error handling - incompatible atomic types
     * ------------------------------------------------------------- */
    @Test
    void toAtomicInteger_atomicLongInput_throwsClassCastException() {
        // GIVEN
        AtomicLong atomicLong = new AtomicLong(10L);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> AtomicIntegerConversions.toAtomicInteger(atomicLong, mockConverter), "AtomicLong cannot be cast to AtomicInteger and should throw CCE");
    }
}
