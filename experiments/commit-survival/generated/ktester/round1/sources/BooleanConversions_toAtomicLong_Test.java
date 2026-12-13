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
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toAtomicLong_Test {

    /**
     * The Converter is required by the signature but not used by the implementation.
     *  We therefore provide a mock instance.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> provideBooleanAndConverterCombinations() {
        // true cases
        return Stream.of(Arguments.of(Boolean.TRUE, null, 1L), Arguments.of(Boolean.TRUE, mockConverterPlaceholder(), 1L), Arguments.of(new Boolean(true), null, 1L), Arguments.of(new Boolean(true), mockConverterPlaceholder(), 1L), // false cases
        Arguments.of(Boolean.FALSE, null, 0L), Arguments.of(Boolean.FALSE, mockConverterPlaceholder(), 0L), Arguments.of(new Boolean(false), null, 0L), Arguments.of(new Boolean(false), mockConverterPlaceholder(), 0L));
    }

    /**
     * Placeholder method used only for the static method source. The actual mock instance
     * will be injected by Mockito at runtime; the placeholder is never used in execution.
     */
    private static Converter mockConverterPlaceholder() {
        // will be replaced by the injected mock at test time
        return null;
    }

    @Test
    void toAtomicLong_givenTrueBoolean_returnsAtomicLongWithOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        AtomicLong result = BooleanConversions.toAtomicLong(source, mockConverter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(1L, result.get(), "AtomicLong should contain 1 for Boolean.TRUE");
    }

    @Test
    void toAtomicLong_givenFalseBoolean_returnsAtomicLongWithZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        AtomicLong result = BooleanConversions.toAtomicLong(source, mockConverter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(0L, result.get(), "AtomicLong should contain 0 for Boolean.FALSE");
    }

    @Test
    void toAtomicLong_givenNull_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toAtomicLong(source, mockConverter), "Passing null should result in NullPointerException");
    }

    @Test
    void toAtomicLong_givenNonBoolean_throwsClassCastException() {
        // given
        Object source = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toAtomicLong(source, mockConverter), "Passing a non‑Boolean object should result in ClassCastException");
    }

    @ParameterizedTest(name = "{index} => from={0}, converter={1}, expected={2}")
    @MethodSource("provideBooleanAndConverterCombinations")
    void toAtomicLong_variousInputs(Object from, Converter converter, long expectedValue) {
        // when
        AtomicLong result = BooleanConversions.toAtomicLong(from, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(expectedValue, result.get(), () -> String.format("AtomicLong should contain %d for input %s", expectedValue, from));
    }

    @Test
    void toAtomicLong_givenTrueBoolean_returnsDistinctInstancesOnEachCall() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        AtomicLong first = BooleanConversions.toAtomicLong(source, mockConverter);
        AtomicLong second = BooleanConversions.toAtomicLong(source, mockConverter);
        // then
        assertNotSame(first, second, "Each invocation should return a distinct AtomicLong instance");
        assertEquals(1L, first.get(), "First instance should contain 1");
        assertEquals(1L, second.get(), "Second instance should contain 1");
    }

    @Test
    void toAtomicLong_converterArgumentIgnored_evenWhenMockProvided() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        AtomicLong resultWithMock = BooleanConversions.toAtomicLong(source, mockConverter);
        AtomicLong resultWithNull = BooleanConversions.toAtomicLong(source, null);
        // then
        assertEquals(1L, resultWithMock.get(), "Result should be 1 irrespective of mock converter");
        assertEquals(1L, resultWithNull.get(), "Result should be 1 irrespective of null converter");
    }
}
