package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toShortZero_Test {

    /**
     * A mock {@link Converter} – the method under test does not use it,
     *  but it is required by the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Supplies the test data for {@link #toShortZero_alwaysReturnsShortZero}.
     * Each {@link Arguments} entry represents one test case.
     */
    private static Stream<Arguments> provideToShortZeroCases() {
        return Stream.of(// Both arguments are null – the method should ignore inputs and always return SHORT_ZERO.
        Arguments.of(null, null), // Numeric source with a mock Converter – still must return SHORT_ZERO.
        Arguments.of(123, "mock"), // String source with a mock Converter – still must return SHORT_ZERO.
        Arguments.of("anyString", "mock"));
    }

    @Test
    void toShortZero_returnsZeroWhenSourceIsNull() {
        Short result = NumberConversions.toShortZero(null, mockConverter);
        assertEquals(Short.valueOf((short) 0), result, "Expected SHORT_ZERO when source is null");
    }

    @Test
    void toShortZero_returnsZeroWhenSourceIsNumber() {
        Short result = NumberConversions.toShortZero(12345, mockConverter);
        assertEquals(Short.valueOf((short) 0), result, "Expected SHORT_ZERO regardless of numeric source");
    }

    @Test
    void toShortZero_returnsZeroWhenSourceIsString() {
        Short result = NumberConversions.toShortZero("any string", mockConverter);
        assertEquals(Short.valueOf((short) 0), result, "Expected SHORT_ZERO regardless of string source");
    }

    @Test
    void toShortZero_returnsZeroWhenSourceIsCustomObject() {
        Object custom = new Object();
        Short result = NumberConversions.toShortZero(custom, mockConverter);
        assertEquals(Short.valueOf((short) 0), result, "Expected SHORT_ZERO regardless of arbitrary object source");
    }

    /**
     * Parameterized test that covers all defined scenarios for {@code toShortZero}.
     * The second argument is either {@code null} (meaning no converter) or the
     * string {@code "mock"} which signals that the injected {@code mockConverter}
     * should be used.
     */
    @ParameterizedTest(name = "{index}: from={0}, converter={1}")
    @MethodSource("provideToShortZeroCases")
    void toShortZero_alwaysReturnsShortZero(Object from, Object converterIndicator) {
        // Resolve the actual Converter instance based on the indicator.
        Converter converter = "mock".equals(converterIndicator) ? mockConverter : null;
        Short result = NumberConversions.toShortZero(from, converter);
        // The contract states the constant SHORT_ZERO (value 0) must be returned.
        assertEquals(Short.valueOf((short) 0), result, () -> String.format("Expected SHORT_ZERO for from=%s, converter=%s", from, converter));
    }
}
