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
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class NumberConversions_doubleToString_Test {

    /**
     * Mocked Converter – not used by the method but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Provides a stream of arguments representing the various scenarios described
     * in the supplied JSON test matrix.
     *
     * @return a stream of {@link Arguments}:
     *         from – the input object,
     *         expectedString – the expected return value (null when an exception is expected),
     *         expectedException – the exception class that should be thrown (null for normal returns),
     *         useMockConverter – true if a non‑null {@link Converter} should be passed,
     *         description – a human‑readable description used as the assertion message.
     */
    private static Stream<Arguments> doubleToStringProvider() {
        return Stream.of(// 0.0 literal
        Arguments.of(0.0d, "0", null, false, "When the double value is exactly 0.0 the method should return the string \"0\" regardless of the object's toString implementation."), // Positive non‑zero
        Arguments.of(5.5d, "5.5", null, false, "A positive non‑zero double should bypass the zero check and return the result of from.toString()."), // Negative non‑zero
        Arguments.of(-3.14d, "-3.14", null, false, "A negative non‑zero double also follows the else branch, returning its string representation."), // NaN
        Arguments.of(Double.NaN, "NaN", null, false, "NaN is not equal to 0.0, so the method should return the string \"NaN\" produced by Double.toString()."), // ClassCastException – not a Double
        Arguments.of("not a double", null, ClassCastException.class, false, "If the supplied object cannot be cast to a primitive double, a ClassCastException is thrown before any branch is evaluated."), // Negative zero
        Arguments.of(-0.0d, "0", null, false, "Negative zero is considered equal to 0.0, so the method should return the string \"0\"."), // Positive infinity
        Arguments.of(Double.POSITIVE_INFINITY, "Infinity", null, false, "Positive infinity is not equal to 0.0; the method should return its string representation."), // Negative infinity
        Arguments.of(Double.NEGATIVE_INFINITY, "-Infinity", null, false, "Negative infinity is not equal to 0.0; the method should return its string representation."), // Smallest positive non‑zero double
        Arguments.of(Double.MIN_VALUE, Double.toString(Double.MIN_VALUE), null, false, "The smallest positive non‑zero double should bypass the zero check and return its scientific notation string."), // Largest finite double
        Arguments.of(Double.MAX_VALUE, Double.toString(Double.MAX_VALUE), null, false, "The largest finite double should bypass the zero check and return its string representation."), // Wrapper containing 0.0
        Arguments.of(Double.valueOf(0.0), "0", null, false, "A Double wrapper containing 0.0 should be unboxed, hit the zero branch, and return \"0\"."), // Wrapper containing non‑zero
        Arguments.of(Double.valueOf(2.5), "2.5", null, false, "A Double wrapper with a non‑zero value should be unboxed and its toString() result returned."), // Null reference – should throw NPE
        Arguments.of(null, null, NullPointerException.class, false, "Casting a null reference to primitive double triggers a NullPointerException before any logic runs."), // Wrapper containing negative zero
        Arguments.of(Double.valueOf(-0.0), "0", null, false, "A Double wrapper containing negative zero should be treated as zero and return \"0\"."), // Non‑null converter does not affect output
        Arguments.of(5.0d, "5.0", null, true, "The method does not use the Converter argument; providing a non‑null converter should not affect the output."));
    }

    @Test
    void doubleZeroReturnsLiteralZeroString() {
        Double zero = 0.0d;
        String result = NumberConversions.doubleToString(zero, mockConverter);
        assertEquals("0", result, "When the double value is 0.0 the method should return the literal \"0\".");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void nonZeroDoubleReturnsItsToStringRepresentation() {
        Double value = 123.456d;
        String result = NumberConversions.doubleToString(value, mockConverter);
        assertEquals(value.toString(), result, "For non‑zero double values the method should delegate to Object#toString().");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void negativeZeroStillReturnsLiteralZeroString() {
        // -0.0 is considered equal to 0.0 for the == comparison on primitive doubles.
        Double negativeZero = -0.0d;
        String result = NumberConversions.doubleToString(negativeZero, mockConverter);
        assertEquals("0", result, "Negative zero should be treated the same as positive zero and return \"0\".");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void primitiveDoubleAutoboxedWorksTheSame() {
        // Autoboxing a primitive double to Double before passing to the method.
        double primitive = 42.0d;
        String result = NumberConversions.doubleToString(primitive, mockConverter);
        assertEquals("42.0", result, "Autoboxed primitive double should be handled identically to a Double instance.");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void converterIsNeverInvoked() {
        // Verify that the method does not interact with the Converter at all.
        Double value = 7.89d;
        NumberConversions.doubleToString(value, mockConverter);
        // No interactions expected – Mockito will fail the test if any method on the mock was called.
        verifyNoInteractions(mockConverter);
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("doubleToStringProvider")
    void doubleToStringParameterized(Object from, String expectedString, Class<? extends Throwable> expectedException, boolean useMockConverter, String description) {
        Converter converter = useMockConverter ? mockConverter : null;
        if (expectedException != null) {
            // Expect an exception – the result is irrelevant.
            assertThrows(expectedException, () -> NumberConversions.doubleToString(from, converter), description);
        } else {
            // Normal path – verify the returned string.
            String result = NumberConversions.doubleToString(from, converter);
            assertEquals(expectedString, result, description);
        }
        // Regardless of the scenario, the method must never interact with the Converter.
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }
}
