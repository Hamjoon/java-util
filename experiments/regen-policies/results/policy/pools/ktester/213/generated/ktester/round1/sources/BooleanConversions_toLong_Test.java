package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toLong_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (the @Mock field)
        MockitoAnnotations.openMocks(this);
    }

    private static Stream<Arguments> booleanSourceProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, CommonValues.LONG_ONE), Arguments.of(Boolean.FALSE, CommonValues.LONG_ZERO));
    }

    private static Stream<Arguments> exceptionSourceProvider() {
        return Stream.of(// Null source leads to a NullPointerException when unboxing
        Arguments.of(null, NullPointerException.class), // Non‑Boolean sources cause a ClassCastException during the cast
        Arguments.of("true", ClassCastException.class), Arguments.of(1, ClassCastException.class));
    }

    @Test
    void toLong_returnsOneWhenTrue() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        Long result = BooleanConversions.toLong(source, mockConverter);
        // then
        assertEquals(Long.valueOf(1L), result, "Boolean.TRUE should convert to Long 1");
    }

    @Test
    void toLong_returnsZeroWhenFalse() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        Long result = BooleanConversions.toLong(source, mockConverter);
        // then
        assertEquals(Long.valueOf(0L), result, "Boolean.FALSE should convert to Long 0");
    }

    @Test
    void toLong_throwsNPEWhenSourceIsNull() {
        // given
        Object source = null;
        // then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toLong(source, mockConverter), "Passing null as source should throw NullPointerException");
    }

    @Test
    void toLong_throwsClassCastExceptionWhenSourceIsNotBoolean() {
        // given
        Object source = "true";
        // then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toLong(source, mockConverter), "Passing a non‑Boolean source should throw ClassCastException");
    }

    /**
     * Parameterized test that verifies {@code Boolean.TRUE} maps to {@code 1L}
     * and {@code Boolean.FALSE} maps to {@code 0L}.
     */
    @ParameterizedTest(name = "toLong({0}) should return {1}")
    @MethodSource("booleanSourceProvider")
    void toLong_returnsExpectedLong(Boolean source, Long expected) {
        // when
        Long result = BooleanConversions.toLong(source, mockConverter);
        // then
        assertEquals(expected, result, () -> "Expected conversion of " + source + " to be " + expected);
    }

    /**
     * Parameterized test that verifies the method throws the correct exception
     * for invalid inputs (null, non‑Boolean objects).
     */
    @ParameterizedTest(name = "toLong({0}) should throw {1}")
    @MethodSource("exceptionSourceProvider")
    void toLong_throwsExpectedException(Object source, Class<? extends Throwable> expectedException) {
        // then
        assertThrows(expectedException, () -> BooleanConversions.toLong(source, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " for source: " + source);
    }
}
