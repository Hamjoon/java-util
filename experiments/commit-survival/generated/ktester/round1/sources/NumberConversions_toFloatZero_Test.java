package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.DayOfWeek;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
// enables non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class NumberConversions_toFloatZero_Test {

    /**
     * A mock {@link Converter} – the method under test does not use it,
     *  but providing a mock makes the contract explicit and avoids
     *  needing a real {@code ConverterOptions} instance.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Helper class to emulate a user‑defined object used in the JSON data.
     */
    private static final class CustomObject {

        private final String value;

        CustomObject(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomObject:" + value;
        }
    }

    /**
     * Parameter source for the “basic behavior” group.
     */
    Stream<Arguments> basicBehaviorCases() {
        return Stream.of(// description,            from value,                converter
        arguments("both arguments null", null, null), arguments("numeric source (Integer)", 42, null), arguments("string representation of a number", "123.45", null), arguments("custom object with mock Converter", new CustomObject("any"), mockConverter), arguments("boolean source with mock Converter", true, mockConverter));
    }

    /**
     * Parameter source for the “diverse inputs” group.
     */
    Stream<Arguments> diverseInputCases() {
        return Stream.of(arguments("Double source value", 3.14159D, null), arguments("Float source value", 2.718F, null), arguments("BigDecimal source value", new BigDecimal("12345.6789"), null), arguments("BigInteger source value", new BigInteger("9876543210"), null), arguments("AtomicInteger source value", new AtomicInteger(5), null), arguments("AtomicLong source value", new AtomicLong(10L), null), arguments("java.util.Date source value", new Date(), null), arguments("Calendar source value", Calendar.getInstance(), null), arguments("int array source value", new int[] { 1, 2, 3 }, null), arguments("List source value", List.of(1, 2, 3), null), arguments("Enum constant source value", DayOfWeek.MONDAY, null), arguments("User‑defined object source value", new CustomObject("test"), null));
    }

    @Test
    void returnsZeroWhenFromIsNull() {
        // GIVEN
        Object from = null;
        // WHEN
        Float result = NumberConversions.toFloatZero(from, mockConverter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(0.0f, result.floatValue(), "Result must be Float zero");
        // The constant is cached, so the same instance should be returned.
        assertSame(CommonValues.FLOAT_ZERO, result, "Should return the shared constant instance");
    }

    @Test
    void returnsZeroForVariousNonNullInputs() {
        // GIVEN
        Object[] inputs = { // Integer
        123, // Double
        45.67, // String
        "some string", // Date
        new java.util.Date(), new java.math.BigDecimal("9.99"), new java.math.BigInteger("12345678901234567890") };
        for (Object from : inputs) {
            // WHEN
            Float result = NumberConversions.toFloatZero(from, mockConverter);
            // THEN
            assertNotNull(result, "Result should never be null for input: " + from);
            assertEquals(0.0f, result.floatValue(), "Result must be Float zero for input: " + from);
            assertSame(CommonValues.FLOAT_ZERO, result, "Should return the shared constant instance for input: " + from);
        }
    }

    @Test
    void returnsZeroEvenWhenConverterIsNull() {
        // GIVEN
        Object from = "any value";
        // WHEN
        Float result = NumberConversions.toFloatZero(from, null);
        // THEN
        assertNotNull(result);
        assertEquals(0.0f, result.floatValue());
        assertSame(CommonValues.FLOAT_ZERO, result);
    }

    @ParameterizedTest(name = "[basic] {0}")
    @MethodSource("basicBehaviorCases")
    void toFloatZero_basicBehavior(String description, Object from, Converter converter) {
        // WHEN
        Float result = NumberConversions.toFloatZero(from, converter);
        // THEN
        assertNotNull(result, description + " – result must not be null");
        assertEquals(0.0f, result.floatValue(), description + " – result must be Float zero");
        assertSame(CommonValues.FLOAT_ZERO, result, description + " – should return the shared constant instance");
    }

    @ParameterizedTest(name = "[diverse] {0}")
    @MethodSource("diverseInputCases")
    void toFloatZero_diverseInputs(String description, Object from, Converter converter) {
        // WHEN
        Float result = NumberConversions.toFloatZero(from, converter);
        // THEN
        assertNotNull(result, description + " – result must not be null");
        assertEquals(0.0f, result.floatValue(), description + " – result must be Float zero");
        assertSame(CommonValues.FLOAT_ZERO, result, description + " – should return the shared constant instance");
    }
}
