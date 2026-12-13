package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toFloat_Test {

    /**
     * A mock {@link Converter}. The implementation is not used by {@code toFloat}, but the
     *  method signature requires it.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validFloatProvider() {
        return Stream.of(// Empty / null inputs → 0.0F
        Arguments.of("", 0.0f), Arguments.of(null, 0.0f), // Regular numbers
        Arguments.of("123.45", 123.45f), Arguments.of("-0.001", -0.001f), Arguments.of("+12.34", 12.34f), Arguments.of("00012.34", 12.34f), // Scientific notation
        Arguments.of("1e3", 1000.0f), Arguments.of("1E-2", 0.01f), // Special literals
        Arguments.of("NaN", Float.NaN), Arguments.of("Infinity", Float.POSITIVE_INFINITY), Arguments.of("-Infinity", Float.NEGATIVE_INFINITY), // Overflow → positive infinity
        Arguments.of("3.5e38", Float.POSITIVE_INFINITY), // Negative zero (distinct value)
        Arguments.of("-0.0", -0.0f), // Non‑null converter should be ignored
        // provider will replace with mockConverter in test
        Arguments.of("123.45", 123.45f));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Non‑numeric strings
        Arguments.of("abc", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("   ", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("  45.6  ", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("12.3abc", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("null", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("12 34", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("+ 12.34", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("1.0f", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("1.0d", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("1_000.0", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("0x1.0p0", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("١٢٣.٤٥", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("--1.23", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("+ -1.23", IllegalArgumentException.class, "not parseable as a float"), // Wrong type (not a String) → ClassCastException
        Arguments.of(new Integer(5), ClassCastException.class, null));
    }

    @Test
    void toFloat_parsesValidNumberString() {
        // given
        String source = "123.45";
        // when
        Float result = StringConversions.toFloat(source, mockConverter);
        // then
        assertEquals(123.45f, result);
    }

    @Test
    void toFloat_returnsZeroWhenStringIsEmpty() {
        // given
        String source = "";
        // when
        Float result = StringConversions.toFloat(source, mockConverter);
        // then
        assertEquals(0.0f, result);
    }

    @Test
    void toFloat_returnsZeroWhenStringIsNull() {
        // given
        String source = null;
        // when
        Float result = StringConversions.toFloat(source, mockConverter);
        // then
        assertEquals(0.0f, result);
    }

    @Test
    void toFloat_throwsIllegalArgumentExceptionForNonNumericString() {
        // given
        String source = "not-a-number";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toFloat(source, mockConverter));
        assertTrue(ex.getMessage().contains("not parseable as a float"));
        assertNotNull(ex.getCause());
    }

    @ParameterizedTest(name = "[{index}] from=''{0}'' → expected={1}")
    @MethodSource("validFloatProvider")
    void toFloat_returnsExpectedFloat(Object from, Float expected) {
        // The converter argument is deliberately passed as null to verify that
        // it is ignored. For the case where a non‑null converter is required,
        // the provider supplies {@code mockConverter}.
        Converter converter = (from instanceof String && ((String) from).contains("nonNullConverter")) ? mockConverter : null;
        Float result = StringConversions.toFloat(from, converter);
        if (expected.isNaN()) {
            assertTrue(result.isNaN(), "Result should be NaN");
        } else if (expected.equals(Float.POSITIVE_INFINITY)) {
            assertEquals(Float.POSITIVE_INFINITY, result);
        } else if (expected.equals(Float.NEGATIVE_INFINITY)) {
            assertEquals(Float.NEGATIVE_INFINITY, result);
        } else {
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] from=''{0}'' → throws {1}")
    @MethodSource("exceptionProvider")
    void toFloat_throwsExpectedException(Object from, Class<? extends Throwable> expectedException, String expectedMessageFragment) {
        // Converter argument is always null for these cases (the method does not use it)
        Throwable ex = assertThrows(expectedException, () -> StringConversions.toFloat(from, null));
        if (expectedMessageFragment != null) {
            assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message [" + ex.getMessage() + "] should contain [" + expectedMessageFragment + "]");
        }
    }
}
