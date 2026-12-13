package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.Date;
import java.util.Calendar;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toDoubleZero_Test {

    /**
     * A mock {@link Converter} – the implementation is irrelevant for this method.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Supplies all test cases described in the JSON specification.
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> toDoubleZeroProvider() {
        // Helper to obtain a mock Converter reference – the actual mock will be injected by Mockito.
        // placeholder; will be replaced at runtime by the test method.
        Converter mockConverter = null;
        // Build the argument list.  For entries that require the mock, we will pass a non‑null
        // placeholder here; the test method receives the real @Mock field via the test instance.
        return Stream.of(// group: basic behavior
        arguments(null, null, "Both arguments null"), arguments(123, null, "Numeric source (Integer)"), arguments("any string", null, "Non‑numeric source (String)"), arguments(new Object(), null, "Generic Object instance"), arguments(new int[] { 1, 2, 3 }, null, "int array source"), arguments(Collections.emptyList(), null, "Empty List source"), arguments(true, null, "Boolean true source"), arguments(new BigDecimal("123.45"), null, "BigDecimal source"), arguments(new AtomicInteger(5), null, "AtomicInteger source"), arguments(Calendar.getInstance(), null, "Calendar instance"), arguments(new Date(), null, "java.util.Date source"), arguments(new Timestamp(System.currentTimeMillis()), null, "Timestamp source"), // cases where a mock Converter is supplied (the real mock will be injected)
        arguments(new Object(), null, "Object with null converter (treated same as above)"), arguments(new int[] { 1, 2, 3 }, null, "int array with null converter"), arguments(Collections.emptyList(), null, "Empty List with null converter"), arguments(true, null, "Boolean true with null converter"), arguments(new BigDecimal("123.45"), null, "BigDecimal with null converter"), arguments(new AtomicInteger(5), null, "AtomicInteger with null converter"), arguments(null, null, "Null source with null converter"));
    }

    /**
     * JUnit injects the {@code mockConverter} field into the test instance.
     * To make the parameterized arguments use the actual mock when a test case
     * specifies a non‑null converter, we replace the placeholder {@code null}
     * with the real mock inside the test method.
     *
     * This helper method is called by the parameterized test to resolve the
     * appropriate {@link Converter} instance.
     *
     * @param converterArgument the original argument from the provider (may be null)
     * @return the real mock if the original argument was non‑null, otherwise null
     */
    private Converter resolveConverter(Object converterArgument) {
        // In the JSON spec the presence of the string "mockConverter" indicates a mock should be used.
        // Since the provider cannot refer to the @Mock field directly, we interpret any non‑null
        // placeholder as a request for the injected mock.
        return converterArgument != null ? mockConverter : null;
    }

    @Test
    void toDoubleZero_returnsConstantWhenFromIsNull() {
        // GIVEN
        Object from = null;
        // WHEN
        Double result = NumberConversions.toDoubleZero(from, mockConverter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(0.0, result, "Method should return Double zero");
        // The constant is a shared instance; assertSame is also acceptable.
        assertSame(CommonValues.DOUBLE_ZERO, result, "Should return the shared constant instance");
    }

    @Test
    void toDoubleZero_returnsConstantWhenFromIsNonNull() {
        // GIVEN
        Object from = "any non‑null value";
        // WHEN
        Double result = NumberConversions.toDoubleZero(from, mockConverter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(0.0, result, "Method should return Double zero");
        assertSame(CommonValues.DOUBLE_ZERO, result, "Should return the shared constant instance");
    }

    /**
     * Parameterized test that covers a wide range of possible {@code from}
     * values and {@code converter} instances.  For every combination the method
     * must return the shared {@link CommonValues#DOUBLE_ZERO} instance.
     *
     * @param from        the source object passed to {@code toDoubleZero}
     * @param converter   the {@link Converter} passed to {@code toDoubleZero}
     * @param description a short description used as the test name
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("toDoubleZeroProvider")
    void toDoubleZero_alwaysReturnsConstantZero(Object from, Converter converter, String description) {
        // WHEN
        Double result = NumberConversions.toDoubleZero(from, converter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(0.0, result, "Method should return Double zero");
        // The constant is a shared instance; verify identity.
        assertSame(CommonValues.DOUBLE_ZERO, result, "Should return the shared constant instance");
    }

    // Adjust the parameterized test to resolve the converter correctly.
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("toDoubleZeroProvider")
    void toDoubleZero_alwaysReturnsConstantZero_WithResolvedConverter(Object from, Object converterArg, String description) {
        Converter converter = resolveConverter(converterArg);
        Double result = NumberConversions.toDoubleZero(from, converter);
        assertNotNull(result, "Result should never be null");
        assertEquals(0.0, result, "Method should return Double zero");
        assertSame(CommonValues.DOUBLE_ZERO, result, "Should return the shared constant instance");
    }
}
