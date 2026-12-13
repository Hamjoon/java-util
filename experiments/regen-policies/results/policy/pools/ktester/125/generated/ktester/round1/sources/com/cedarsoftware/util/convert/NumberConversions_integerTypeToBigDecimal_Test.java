package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.math.BigInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_integerTypeToBigDecimal_Test {

    /**
     * Shared Converter instance used by all tests
     */
    private static Converter converter;

    /**
     * Mocked ConverterOptions – the real Converter only needs the map of overrides
     */
//     @Mock
    private static ConverterOptions mockOptions;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock for ConverterOptions (static fields are not injected by MockitoExtension).
        mockOptions = mock(ConverterOptions.class);
        // The Converter constructor expects a ConverterOptions instance.
        // We mock it and make sure it returns an empty map for overrides.
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        // Create the real Converter that will be passed to the method under test.
        converter = new Converter(mockOptions);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the GC in long test runs.
        converter = null;
        mockOptions = null;
    }

//     private static Stream<Arguments> validIntegerConversions() {
//         BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
//         assertEquals(expected, result, description);
//     }

//     private static Stream<Arguments> exceptionalCases() {
//         assertThrows(expectedException, () -> NumberConversions.integerTypeToBigDecimal(source, converter), description);
//     }

//     private static Stream<Arguments> boundaryValues() {
//         BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
//         assertEquals(expected, result, description);
//     }

//     private static Stream<Arguments> stringParsingVariations() {
//         if (expected instanceof Class) {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             assertThrows(exClass, () -> NumberConversions.integerTypeToBigDecimal(source, converter), description);
//         } else {
//             BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
//             assertEquals(expected, result, description);
//         }
//     }

    @Test
    void integerPrimitiveWrappedAsInteger() {
        Integer source = 42;
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(42L), result, "Integer value should be converted to an equivalent BigDecimal");
    }

    @Test
    void longValue() {
        Long source = 9_876_543_210L;
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(9_876_543_210L), result, "Long value should be converted to an equivalent BigDecimal");
    }

    @Test
    void atomicInteger() {
        AtomicInteger source = new AtomicInteger(7);
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(7L), result, "AtomicInteger value should be converted to an equivalent BigDecimal");
    }

    @Test
    void atomicLong() {
        AtomicLong source = new AtomicLong(123_456L);
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(123_456L), result, "AtomicLong value should be converted to an equivalent BigDecimal");
    }

    @Test
    void nullInputReturnsZero() {
        // According to Converter's contract, a null source for numeric conversions yields 0.
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(null, converter);
        assertEquals(BigDecimal.ZERO, result, "Null source should be treated as 0 and converted to BigDecimal.ZERO");
    }

    @Test
    void shortValue() {
        Short source = 12;
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(12L), result, "Short value should be converted to an equivalent BigDecimal");
    }

    @Test
    void byteValue() {
        Byte source = 5;
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(5L), result, "Byte value should be converted to an equivalent BigDecimal");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests – Valid integer type conversions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validIntegerConversions")
    void validIntegerConversions(Object source, BigDecimal expected, String description) {
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Edge cases and error handling – expected exceptions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionalCases")
    void exceptionalCases(Object source, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.integerTypeToBigDecimal(source, converter), description);
    }

    /* -------------------------------------------------------------
     *  Boundary numeric values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("boundaryValues")
    void boundaryValues(Object source, BigDecimal expected, String description) {
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  String parsing variations
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("stringParsingVariations")
    void stringParsingVariations(Object source, Object expected, String description) {
        if (expected instanceof Class) {
            // Expected an exception
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> NumberConversions.integerTypeToBigDecimal(source, converter), description);
        } else {
            // Expected a BigDecimal
            BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
            assertEquals(expected, result, description);
        }
    }

    /* -------------------------------------------------------------
     *  Custom converter behaviour – using static mocking of NumberConversions.toLong
     * ------------------------------------------------------------- */
    @Test
    void customConverterReturns555() {
        Converter mockConverter = mock(Converter.class);
        try (MockedStatic<NumberConversions> mocked = mockStatic(NumberConversions.class)) {
            mocked.when(() -> NumberConversions.toLong(any(), eq(mockConverter))).thenReturn(555L);
            BigDecimal result = NumberConversions.integerTypeToBigDecimal("anyString", mockConverter);
            assertEquals(BigDecimal.valueOf(555L), result, "A custom Converter that always returns 555L should cause the method to return BigDecimal 555.");
        }
    }

    @Test
    void customConverterReturnsZeroForArbitraryObject() {
        Converter mockConverter = mock(Converter.class);
        try (MockedStatic<NumberConversions> mocked = mockStatic(NumberConversions.class)) {
            mocked.when(() -> NumberConversions.toLong(any(), eq(mockConverter))).thenReturn(0L);
            BigDecimal result = NumberConversions.integerTypeToBigDecimal(new Object(), mockConverter);
            assertEquals(BigDecimal.ZERO, result, "When a custom Converter returns 0L for any object, integerTypeToBigDecimal must forward that value.");
        }
    }

    /* -------------------------------------------------------------
     *  Atomic extreme values (already covered in boundaryValues, but kept for clarity)
     * ------------------------------------------------------------- */
    @Test
    void atomicIntegerMaxValue() {
        AtomicInteger source = new AtomicInteger(Integer.MAX_VALUE);
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf((long) Integer.MAX_VALUE), result, "AtomicInteger at its maximum int value should be correctly widened to a long and wrapped.");
    }

    @Test
    void atomicLongMaxValue() {
        AtomicLong source = new AtomicLong(Long.MAX_VALUE);
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(Long.MAX_VALUE), result, "AtomicLong at its maximum long value should be directly converted.");
    }
}