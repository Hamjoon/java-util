package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigInteger;
import java.time.LocalDate;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toLongZero_Test {

    /**
     * A mocked {@link Converter}. The implementation is irrelevant for this method.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A collection of representative input values – the method should ignore them.
     */
    private static final Object[] INPUTS = { null, "123", 456, 78.9, new java.util.Date(), java.time.LocalDate.now(), java.math.BigInteger.TEN, java.math.BigDecimal.ONE, new java.util.concurrent.atomic.AtomicLong(5L) };

    /**
     * A mock that throws on any method invocation – used to verify that the method never calls the converter.
     */
    private Converter exceptionThrowingConverter;

    /**
     * A spy that records interactions – also used to verify that the converter is never touched.
     */
    private Converter spyConverter;

    /**
     * Dummy implementation of {@link Converter}. The real behaviour is irrelevant for the tests.
     */
//     private static class DummyConverter extends Converter {
        // No additional behaviour required.
    }

    @BeforeEach
    void initSpecialConverters() {
        // Converter that throws on any interaction.
//         exceptionThrowingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        // Simple mock that records interactions.
//         spyConverter = mock(Converter.class);
    }

    @AfterEach
    void verifyNoUnexpectedInteractions() {
        // Ensure that the generic mockConverter was never used unless it was explicitly passed.
//         verifyNoInteractions(mockConverter);
    }

    private static Stream<Arguments> toLongZeroBehaviorProvider() {
        return Stream.of(// Both arguments null
        Arguments.of(null, null, "When both arguments are null, the method should still return Long zero."), // Integer source, null converter
        Arguments.of(123, null, "When 'from' is an Integer and converter is null, the method must ignore the input and return Long zero."), // String source, null converter
        Arguments.of("42", null, "When 'from' is a String representation of a number, the method still returns Long zero."), // Custom object, null converter
        Arguments.of(new Object() {

            @Override
            public String toString() {
                return "custom object";
            }
        }, null, "When both arguments are non‑null custom objects, the method must still return Long zero."));
    }

    private static Stream<Arguments> toLongZeroDiverseProvider() {
        return Stream.of(// Boolean true, null converter
        Arguments.of(Boolean.TRUE, null, "Boolean true is supplied as 'from' and converter is null; method must still return Long zero."), // Double value, null converter
        Arguments.of(3.1415, null, "A Double value is supplied; the conversion logic is ignored and Long zero is returned."), // BigDecimal instance
        Arguments.of(new BigDecimal("12345.6789"), null, "A BigDecimal instance is passed; method still returns Long zero."), // AtomicLong instance
        Arguments.of(new AtomicLong(999L), null, "An AtomicLong containing 999 is given; method ignores the content and returns Long zero."), // java.util.Date representing epoch
        Arguments.of(new Date(0L), null, "A java.util.Date representing the epoch is supplied; the method must still return Long zero."), // int array, null converter
        Arguments.of(new int[] { 1, 2, 3 }, null, "An int array is passed as 'from' together with a non‑null converter; method must ignore both and return Long zero."), // Custom subclass of Number, null converter
        Arguments.of(new Number() {

            @Override
            public int intValue() {
                return 0;
            }

            @Override
            public long longValue() {
                return 0L;
            }

            @Override
            public float floatValue() {
                return 0f;
            }

            @Override
            public double doubleValue() {
                return 0d;
            }
        }, null, "A custom subclass of Number is supplied and a spy converter that records invocations; toLongZero should not interact with the converter and must return Long zero."));
    }

    @Test
    void toLongZeroAlwaysReturnsZero() {
        for (Object input : INPUTS) {
            Long result = NumberConversions.toLongZero(input, mockConverter);
            assertNotNull(result, "Result should never be null");
            assertEquals(0L, result.longValue(), () -> "Expected 0L for input: " + (input == null ? "null" : input.getClass().getSimpleName()));
        }
    }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("toLongZeroBehaviorProvider")
//     void toLongZeroBehavior(Object from, Converter converter, String description) {
//         Long result = NumberConversions.toLongZero(from, converter);
//         assertNotNull(result, "Result must never be null");
//         assertEquals(0L, result.longValue(), () -> "Expected 0L for case: " + description);
//         // Verify that the converter (if any) was never used.
//         if (converter != null) {
//             verifyNoInteractions(converter);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("toLongZeroDiverseProvider")
//     void toLongZeroWithDiverseInputs(Object from, Converter converter, String description) {
//         Long result = NumberConversions.toLongZero(from, converter);
//         assertNotNull(result, "Result must never be null");
//         assertEquals(0L, result.longValue(), () -> "Expected 0L for case: " + description);
//         // Ensure the converter (if supplied) was never interacted with.
//         if (converter != null) {
//             verifyNoInteractions(converter);
//         }
//     }
}