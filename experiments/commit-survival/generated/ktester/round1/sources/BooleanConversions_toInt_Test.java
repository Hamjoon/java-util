package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toInt_Test {

    /**
     * Mocked {@link Converter} – the implementation does not use it, but the method signature requires it.
     */
    @Mock
    private Converter converter;

    /**
     * Supplies the full set of test cases extracted from the provided JSON description.
     */
    private static Stream<Arguments> provideToIntCases() {
        // a simple mock – behaviour is irrelevant because the method never calls it
        Converter dummyConverter = Mockito.mock(Converter.class);
        // a mock that throws on *any* interaction, proving that the method truly ignores the converter
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        return Stream.of(// true / false with null converter (already covered by explicit tests)
        arguments(Boolean.TRUE, null, CommonValues.INTEGER_ONE), arguments(Boolean.FALSE, null, CommonValues.INTEGER_ZERO), // null source should cause NPE
        arguments(null, null, NullPointerException.class), // non‑Boolean input should cause ClassCastException
        arguments("not a boolean", null, ClassCastException.class), // true / false with a non‑null (but harmless) converter
        arguments(Boolean.TRUE, dummyConverter, CommonValues.INTEGER_ONE), arguments(Boolean.FALSE, dummyConverter, CommonValues.INTEGER_ZERO), // true / false with a converter that would throw if used
        arguments(Boolean.TRUE, throwingConverter, CommonValues.INTEGER_ONE), arguments(Boolean.FALSE, throwingConverter, CommonValues.INTEGER_ZERO), // distinct Boolean instance created via `new Boolean(true)`
        arguments(new Boolean(true), null, CommonValues.INTEGER_ONE), // Boolean instance obtained via `Boolean.valueOf(false)`
        arguments(Boolean.valueOf(false), null, CommonValues.INTEGER_ZERO));
    }

    @Test
    @DisplayName("toInt returns 1 when source Boolean is true")
    void toInt_true_returnsOne() {
        // given
        Object from = Boolean.TRUE;
        // when
        Integer result = BooleanConversions.toInt(from, converter);
        // then
        assertEquals(CommonValues.INTEGER_ONE, result, "Expected INTEGER_ONE when converting Boolean.TRUE to int");
    }

    @Test
    @DisplayName("toInt returns 0 when source Boolean is false")
    void toInt_false_returnsZero() {
        // given
        Object from = Boolean.FALSE;
        // when
        Integer result = BooleanConversions.toInt(from, converter);
        // then
        assertEquals(CommonValues.INTEGER_ZERO, result, "Expected INTEGER_ZERO when converting Boolean.FALSE to int");
    }

    @Test
    @DisplayName("toInt throws NullPointerException when source is null")
    void toInt_null_throwsNPE() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toInt(from, converter), "Converting a null Boolean should throw NullPointerException");
    }

    /**
     * Parameterized test that drives all cases described in the JSON test matrix.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@code from} object to pass to {@code toInt}</li>
     *   <li>a {@link Converter} instance (may be {@code null}, a simple mock, or a "throwing" mock)</li>
     *   <li>the expected outcome – either an {@link Integer} value or an exception {@link Class}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}, expected={2}")
    @MethodSource("provideToIntCases")
    void toInt_parameterized(Object from, Converter conv, Object expected) {
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> BooleanConversions.toInt(from, conv), () -> "Expected exception " + exClass.getSimpleName() + " for input: " + from);
        } else {
            Integer result = BooleanConversions.toInt(from, conv);
            assertEquals(expected, result, () -> "Expected result " + expected + " but got " + result + " for input: " + from);
        }
    }
}
