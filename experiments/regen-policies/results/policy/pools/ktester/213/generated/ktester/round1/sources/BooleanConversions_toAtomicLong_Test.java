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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toAtomicLong_Test {

    /**
     * The Converter is not used by the method under test, but it must be supplied.
     */
    @Mock
    private Converter converter;

    /**
     * A mock Converter that would throw if any method were invoked.
     */
    private Converter throwingConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a mock that would be passed to the method under test.
        // No stubbing is needed because the method should ignore the converter.
        throwingConverter = mock(Converter.class);
    }

    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(// Boolean.TRUE with null converter
        Arguments.of(Boolean.TRUE, null, 1L), // Boolean.FALSE with null converter
        Arguments.of(Boolean.FALSE, null, 0L), // Boolean.TRUE with a regular mock (ignored)
        Arguments.of(Boolean.TRUE, mock(Converter.class), 1L), // Boolean.FALSE with a regular mock (ignored)
        Arguments.of(Boolean.FALSE, mock(Converter.class), 0L));
    }

    private static Stream<Arguments> provideInvalidSourceCases() {
        return Stream.of(// String source
        Arguments.of("someString", ClassCastException.class), // Integer source
        Arguments.of(42, ClassCastException.class));
    }

    private static Stream<Arguments> provideConverterIgnoredCases() {
        return Stream.of(Arguments.of(Boolean.TRUE, 1L), Arguments.of(Boolean.FALSE, 0L));
    }

    @Test
    @DisplayName("toAtomicLong should return 1 when Boolean true is supplied")
    void testTrueReturnsOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        AtomicLong result = BooleanConversions.toAtomicLong(source, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(1L, result.get(), "AtomicLong value should be 1 for true");
    }

    @Test
    @DisplayName("toAtomicLong should return 0 when Boolean false is supplied")
    void testFalseReturnsZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        AtomicLong result = BooleanConversions.toAtomicLong(source, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(0L, result.get(), "AtomicLong value should be 0 for false");
    }

    @Test
    @DisplayName("toAtomicLong should throw NullPointerException when source is null")
    void testNullSourceThrowsNPE() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toAtomicLong(source, converter), "Null source should cause NullPointerException");
    }

    @ParameterizedTest(name = "{index} => from={0}, converter={1}, expected={2}")
    @MethodSource("provideNormalCases")
    @DisplayName("toAtomicLong normal conversion cases")
    void testNormalConversions(Object from, Converter conv, long expected) {
        // when
        AtomicLong result = BooleanConversions.toAtomicLong(from, conv);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), () -> "AtomicLong value should be " + expected + " for input " + from);
    }

    @ParameterizedTest(name = "{index} => from={0}, expectedException={1}")
    @MethodSource("provideInvalidSourceCases")
    @DisplayName("toAtomicLong should throw ClassCastException for non‑Boolean sources")
    void testInvalidSourceThrowsClassCastException(Object from, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> BooleanConversions.toAtomicLong(from, null), () -> "Expected " + expectedException.getSimpleName() + " for source: " + from);
    }

    @ParameterizedTest(name = "{index} => from={0}, expected={1}")
    @MethodSource("provideConverterIgnoredCases")
    @DisplayName("toAtomicLong ignores a Converter that would otherwise throw")
    void testConverterIgnoredEvenIfItThrows(Object from, long expected) {
        // when
        AtomicLong result = BooleanConversions.toAtomicLong(from, throwingConverter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), () -> "AtomicLong value should be " + expected + " even when converter throws");
    }
}
