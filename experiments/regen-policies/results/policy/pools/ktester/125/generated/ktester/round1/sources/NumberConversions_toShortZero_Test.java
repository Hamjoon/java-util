package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// Allows non‑static @MethodSource
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class NumberConversions_toShortZero_Test {

    /**
     * Real Converter that can be used for non‑mocked scenarios.
     */
    private static Converter realConverter;

    /**
     * Mocked Converter – the method under test does not use it, but we verify no interaction.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // An empty options object gives the default behaviour.
//         realConverter = new Converter(new ConverterOptions());
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to ensure a clean interaction history.
        Mockito.reset(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the method under test never touches the Converter instance.
        verifyNoInteractions(mockConverter);
    }

    @AfterAll
    static void teardownAfterAll() {
        realConverter = null;
    }

    /**
     * Supplies the arguments for {@link #toShortZero_returnsZero_forAllScenarios}.
     *
     * The cases mirror the JSON test data, covering nulls, primitive wrappers,
     * strings, booleans, collections, and various object types.
     *
     * @return a stream of arguments (from, converter, description)
     */
    Stream<Arguments> toShortZeroProvider() {
        return Stream.of(// Both parameters are null
        Arguments.of(null, null, "Both parameters are null; the method should still return Short zero."), // Non‑null numeric 'from' with a null converter
        Arguments.of(Integer.valueOf(5), null, "Non‑null numeric 'from' with a null converter; the method must return Short zero."), // String 'from' together with a dummy Converter instance
        Arguments.of("some string", mockConverter, "String 'from' together with a dummy Converter instance; the result should still be Short zero."), // Boolean 'from' with a dummy Converter
        Arguments.of(Boolean.TRUE, mockConverter, "Boolean 'from' with a dummy Converter; the method must always return Short zero."), // Null 'from' with a non‑null Converter
        Arguments.of(null, mockConverter, "Null 'from' with a non‑null Converter; method must still return Short zero."), // Arbitrary non‑null object as 'from' and null Converter
        Arguments.of(new Object(), null, "Arbitrary non‑null object as 'from' and null Converter; result should be Short zero."), // Maximum int value as 'from' with a dummy Converter
        Arguments.of(Integer.MAX_VALUE, mockConverter, "Maximum int value as 'from' with a dummy Converter; method must ignore the value and return Short zero."), // BigDecimal instance as 'from' together with a Converter
        Arguments.of(new BigDecimal("12345.6789"), mockConverter, "BigDecimal instance as 'from' together with a Converter; method should still return Short zero."), // AtomicLong instance as 'from' with a dummy Converter
        Arguments.of(new AtomicLong(10L), mockConverter, "AtomicLong instance as 'from' with a dummy Converter; expected result is Short zero."), // Array of primitives as 'from' and a non‑null Converter
        Arguments.of(new int[] { 1, 2, 3 }, mockConverter, "Array of primitives as 'from' and a non‑null Converter; method must return Short zero without error."), // Duplicate of first case to confirm idempotent behavior
        Arguments.of(null, null, "Both parameters explicitly set to null (same as existing case) to confirm idempotent behavior."));
    }

    @Test
    void toShortZero_returnsZero_whenInputIsNull_andRealConverter() {
        Short result = NumberConversions.toShortZero(null, realConverter);
        assertEquals(CommonValues.SHORT_ZERO, result, "toShortZero should return CommonValues.SHORT_ZERO for null input");
    }

    @Test
    void toShortZero_returnsZero_whenInputIsNull_andMockConverter() {
        Short result = NumberConversions.toShortZero(null, mockConverter);
        assertEquals(CommonValues.SHORT_ZERO, result, "toShortZero should return CommonValues.SHORT_ZERO for null input even with a mock");
    }

    @Test
    void toShortZero_returnsZero_forVariousNonNullInputs() {
        Object[] testValues = { Integer.valueOf(123), Long.valueOf(456L), "789", Boolean.TRUE, new Date(), new BigDecimal("10.5"), new AtomicInteger(5) };
        for (Object value : testValues) {
            Short result = NumberConversions.toShortZero(value, realConverter);
            assertEquals(CommonValues.SHORT_ZERO, result, "toShortZero should always return CommonValues.SHORT_ZERO for input: " + value);
        }
    }

    @Test
    void toShortZero_returnsZero_forVariousNonNullInputs_usingMockConverter() {
        Object[] testValues = { Integer.valueOf(123), Long.valueOf(456L), "789", Boolean.TRUE, new Date(), new BigDecimal("10.5"), new AtomicInteger(5) };
        for (Object value : testValues) {
            Short result = NumberConversions.toShortZero(value, mockConverter);
            assertEquals(CommonValues.SHORT_ZERO, result, "toShortZero should always return CommonValues.SHORT_ZERO for input: " + value);
        }
    }

    /**
     * Parameterized test that iterates over every scenario described in the
     * supplied JSON test matrix. Each case asserts that the method returns
     * {@link CommonValues#SHORT_ZERO} and does not interact with the converter.
     *
     * @param from        the value passed as the first argument to {@code toShortZero}
     * @param converter   the {@link Converter} instance (may be {@code null})
     * @param description a human‑readable description of the scenario
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("toShortZeroProvider")
    void toShortZero_returnsZero_forAllScenarios(Object from, Converter converter, String description) {
        Short result = NumberConversions.toShortZero(from, converter);
        assertEquals(CommonValues.SHORT_ZERO, result, () -> "Expected SHORT_ZERO for scenario: " + description);
    }
}