package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_doubleToString_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> successCasesProvider() {
        return Stream.of(// Zero and Near‑Zero Values
        arguments("Zero value 0.0 should return \"0\"", Double.valueOf(0.0), "0"), arguments("Negative zero -0.0 should also return \"0\"", Double.valueOf(-0.0), "0"), // Non‑zero Double Values
        arguments("Positive non‑zero double 3.1415", Double.valueOf(3.1415), "3.1415"), arguments("Negative non‑zero double -2.71828", Double.valueOf(-2.71828), "-2.71828"), arguments("Very large double 1e+30 in scientific notation", Double.valueOf(1e30), "1.0E30"), arguments("Smallest positive subnormal double 5e-324 in scientific notation", Double.valueOf(5e-324), "5.0E-324"), // Special Floating‑Point Values
        arguments("NaN should be returned as \"NaN\"", Double.valueOf(Double.NaN), "NaN"), arguments("Positive infinity should be returned as \"Infinity\"", Double.valueOf(Double.POSITIVE_INFINITY), "Infinity"), arguments("Negative infinity should be returned as \"-Infinity\"", Double.valueOf(Double.NEGATIVE_INFINITY), "-Infinity"));
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(// Invalid Input Types
        arguments("Integer input should cause ClassCastException", Integer.valueOf(42), ClassCastException.class), arguments("String input should cause ClassCastException", "123.45", ClassCastException.class), arguments("Boolean input should cause ClassCastException", Boolean.TRUE, ClassCastException.class), // Null Input
        arguments("Null input should cause NullPointerException", null, NullPointerException.class));
    }

    @Test
    void doubleZeroReturnsStringZero() {
        Double value = 0.0;
        String result = NumberConversions.doubleToString(value, mockConverter);
        assertEquals("0", result, "When the double value is 0.0 the method should return the literal \"0\"");
    }

    @Test
    void nonZeroDoubleReturnsItsToString() {
        Double value = 123.456;
        String result = NumberConversions.doubleToString(value, mockConverter);
        assertEquals(value.toString(), result, "For non‑zero double values the method should delegate to Object.toString()");
    }

    @Test
    void doubleNaNIsHandledLikeNonZero() {
        Double value = Double.NaN;
        String result = NumberConversions.doubleToString(value, mockConverter);
        assertEquals(value.toString(), result, "NaN is not equal to 0.0, so the method should return its toString representation");
    }

    @Test
    void nonDoubleObjectThrowsClassCastException() {
        Object notADouble = "not a double";
        assertThrows(ClassCastException.class, () -> NumberConversions.doubleToString(notADouble, mockConverter), "Passing a non‑double object should result in a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successCasesProvider")
    void doubleToString_ReturnsExpectedString(String description, Object from, String expected) {
        // Act
        String result = NumberConversions.doubleToString(from, mockConverter);
        // Assert
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionCasesProvider")
    void doubleToString_ThrowsExpectedException(String description, Object from, Class<? extends Throwable> expectedException) {
        // Act & Assert
        assertThrows(expectedException, () -> NumberConversions.doubleToString(from, mockConverter), description);
    }
}
