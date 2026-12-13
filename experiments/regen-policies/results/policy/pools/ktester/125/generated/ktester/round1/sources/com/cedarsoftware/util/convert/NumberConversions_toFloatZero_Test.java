package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

class NumberConversions_toFloatZero_Test {

    /**
     * The Converter instance used for the tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The real Converter requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current test suite.
        converter = null;
    }

    /**
     * Supplies the test data extracted from the JSON description.
     */
//     private static Stream<Arguments> provideToFloatZeroCases() {
//         // Mock converter that throws if its convert method is called.
//         Converter throwingConverter = mock(Converter.class);
//         doThrow(new RuntimeException("Converter should not be invoked")).when(throwingConverter).convert(any(), any());
//         return Stream.of(// 1. from = null, converter = null
//         Arguments.of(null, null, false), // 2. from = Integer 123, converter = null
//         Arguments.of(Integer.valueOf(123), null, false), // 3. from = String "123.45", converter = null
//         Arguments.of("123.45", null, false), // 4. from = double primitive 45.67d, converter = null
//         Arguments.of(Double.valueOf(45.67), null, false), // 5. from = new BigDecimal("987.65"), converter = null
//         Arguments.of(new BigDecimal("987.65"), null, false), // 6. from = Boolean true, converter = null
//         Arguments.of(Boolean.TRUE, null, false), // 7. from = new Object(), converter = null
//         Arguments.of(new Object(), null, false), // 8. from = null, converter = real (default) Converter
//         Arguments.of(null, new Converter(new ConverterOptions()), false), // 9. from = "any", converter = throwing mock
//         Arguments.of("any", throwingConverter, false), // 10. from = new AtomicInteger(5), converter = null
//         Arguments.of(new AtomicInteger(5), null, false), // 11. from = new Date(), converter = null
//         Arguments.of(new Date(), null, false), // 12. from = null, converter = null, identity check
//         Arguments.of(null, null, true));
//     }

    @Test
    void toFloatZero_returnsZero_whenSourceIsNull() {
        // GIVEN a null source value
        Object source = null;
        // WHEN the method under test is invoked
        Float result = NumberConversions.toFloatZero(source, converter);
        // THEN the result must be the Float zero constant
        assertEquals(Float.valueOf(0f), result, "toFloatZero should return Float zero for a null source");
    }

    @Test
    void toFloatZero_returnsZero_whenSourceIsNonNull() {
        // GIVEN a non‑null source value (any type – here a String)
        Object source = "any value";
        // WHEN the method under test is invoked
        Float result = NumberConversions.toFloatZero(source, converter);
        // THEN the result must still be the Float zero constant
        assertEquals(Float.valueOf(0f), result, "toFloatZero should always return Float zero irrespective of the source");
    }

    @Test
    void toFloatZero_ignoresConverterBehaviour() {
        // GIVEN a mock Converter that would throw if used
        Converter mockConverter = mock(Converter.class);
        doThrow(new RuntimeException("Should not be called")).when(mockConverter).convert(any(), any());
        // WHEN the method is called – it must not delegate to the converter
        Float result = NumberConversions.toFloatZero("test", mockConverter);
        // THEN no exception is thrown and the result is still zero
        assertEquals(Float.valueOf(0f), result, "toFloatZero must not invoke the supplied Converter");
    }

    /**
     * Parameterised test that iterates over the remaining JSON‑specified cases.
     *
     * @param from                the source value passed to {@code toFloatZero}
     * @param converter           the Converter instance (may be null or a throwing mock)
     * @param expectSameInstance  if {@code true}, the test asserts identity with {@link CommonValues#FLOAT_ZERO}
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("provideToFloatZeroCases")
    void toFloatZero_variousInputs(Object from, Converter converter, boolean expectSameInstance) {
        // WHEN
        Float result = NumberConversions.toFloatZero(from, converter);
        // THEN
        assertEquals(Float.valueOf(0f), result, "toFloatZero must always return Float zero regardless of input");
        if (expectSameInstance) {
            // Identity check – the returned Float must be the exact constant instance.
            assertSame(CommonValues.FLOAT_ZERO, result, "Result should be the same instance as CommonValues.FLOAT_ZERO");
        }
    }
}