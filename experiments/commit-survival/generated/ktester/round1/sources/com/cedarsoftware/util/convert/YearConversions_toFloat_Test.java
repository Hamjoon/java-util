package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Year;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class YearConversions_toFloat_Test {

    /**
     * The Converter used for all tests.
     */
    private Converter converter;

    /**
     * A mock of {@link ConverterOptions} used to construct the real {@link Converter}.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * Doubles any numeric input before returning it.
     */
//     static class DoublingConverter extends Converter {

        DoublingConverter(ConverterOptions opts) {
            super(opts);
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (source instanceof Number) {
                int doubled = ((Number) source).intValue() * 2;
                return target.cast(doubled);
            }
            return super.convert(source, target);
        }
    }

    /**
     * Always returns {@code null}.
     */
//     static class NullReturningConverter extends Converter {

        NullReturningConverter(ConverterOptions opts) {
            super(opts);
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            return null;
        }
    }

    /**
     * Throws a {@link RuntimeException} on every conversion attempt.
     */
//     static class ExceptionThrowingConverter extends Converter {

        ExceptionThrowingConverter(ConverterOptions opts) {
            super(opts);
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new RuntimeException("converter exception");
        }
    }

    /**
     * Returns an object of an unsupported type.
     */
//     static class UnsupportedReturnConverter extends Converter {

        UnsupportedReturnConverter(ConverterOptions opts) {
            super(opts);
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            // not a Number – should cause IllegalArgumentException
            return (T) new Object();
        }
    }

    /**
     * Returns a numeric value that does not fit into an {@code int}.
     */
//     static class LargeNumberReturningConverter extends Converter {

        LargeNumberReturningConverter(ConverterOptions opts) {
            super(opts);
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            // overflow when cast to int
            return (T) Long.valueOf(Long.MAX_VALUE);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The real Converter expects a non‑null ConverterOptions instance.
        // Stub the method that the Converter constructor calls.
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        // Construct the Converter with the mocked options.
        converter = new Converter(mockOptions);
    }

    static Stream<Arguments> normalCases() {
        return Stream.of(Arguments.of(42, null, 42.0f, null, "Integer input should be converted unchanged"), Arguments.of(123L, null, 123.0f, null, "Long input truncates to int then to float"), Arguments.of(3.14f, null, 3.0f, null, "Float input is cast to int (fraction dropped)"), Arguments.of(Year.of(2025), null, 2025.0f, null, "Year instance yields its numeric year"), Arguments.of("2022", null, 2022.0f, null, "Numeric String is parsed as int"), Arguments.of(null, null, 0.0f, null, "Null input yields zero"), Arguments.of(Byte.valueOf((byte) 7), null, 7.0f, null, "Byte input is converted via toInt"), Arguments.of((short) -3, null, -3.0f, null, "Negative short is handled correctly"), Arguments.of(9.99d, null, 9.0f, null, "Double input is truncated to int"), Arguments.of(new BigDecimal("12345.67"), null, 12345.0f, null, "BigDecimal is truncated to int"), Arguments.of(new BigInteger("123456789"), null, 123456789.0f, null, "BigInteger within int range"), Arguments.of(new AtomicInteger(10), null, 10.0f, null, "AtomicInteger unwraps to its int value"), Arguments.of("-0", null, -0.0f, null, "String \"-0\" parses to int 0 → -0.0f"));
    }

    static Stream<Arguments> errorCases() {
        return Stream.of(Arguments.of("not-a-number", NumberFormatException.class, "Non‑numeric String should throw NFE"), Arguments.of("   ", NumberFormatException.class, "Whitespace‑only String should throw NFE"), Arguments.of("", NumberFormatException.class, "Empty String should throw NFE"), Arguments.of(true, IllegalArgumentException.class, "Boolean is unsupported"), Arguments.of(new int[] { 1, 2 }, IllegalArgumentException.class, "Array is unsupported"), Arguments.of(new BigDecimal("2147483648"), ArithmeticException.class, "BigDecimal overflow beyond int"), Arguments.of(new BigInteger("2147483648"), ArithmeticException.class, "BigInteger overflow beyond int"), Arguments.of(Double.NaN, IllegalArgumentException.class, "NaN cannot be converted to int"), Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class, "Infinity cannot be converted to int"), Arguments.of(new Object(), IllegalArgumentException.class, "Generic Object is unsupported"));
    }

    static Stream<Arguments> customConverterCases() {
        return Stream.of(Arguments.of(42, "doubling", 84.0f, null, "Custom converter doubles the integer"), Arguments.of(42, "nullReturning", 0.0f, null, "Custom converter returns null → treated as zero"), Arguments.of(42, "exceptionThrowing", null, RuntimeException.class, "Custom converter throws RuntimeException"), Arguments.of(42, "unsupportedReturn", null, IllegalArgumentException.class, "Custom converter returns unsupported type"), Arguments.of(42, "largeNumberReturning", null, ArithmeticException.class, "Custom converter returns overflow number"));
    }

    @Test
    void toFloat_givenYear_returnsYearAsFloat() {
        Year year = Year.of(2023);
        float result = YearConversions.toFloat(year, converter);
        assertEquals(2023f, result, 0.0001f, "Year should be converted to its numeric value as a float");
    }

    @Test
    void toFloat_givenInteger_returnsIntegerAsFloat() {
        Integer value = 42;
        float result = YearConversions.toFloat(value, converter);
        assertEquals(42f, result, 0.0001f, "Integer should be converted to the same numeric value as a float");
    }

    @Test
    void toFloat_givenStringNumber_returnsParsedFloat() {
        String value = "1999";
        float result = YearConversions.toFloat(value, converter);
        assertEquals(1999f, result, 0.0001f, "String containing a numeric year should be parsed and returned as a float");
    }

    @Test
    void toFloat_givenNull_returnsZero() {
        Object nullValue = null;
        float result = YearConversions.toFloat(nullValue, converter);
        assertEquals(0f, result, 0.0001f, "Null input should be converted to zero for primitive numeric targets");
    }

    @Test
    void toFloat_givenUnsupportedType_throwsException() {
        Map<String, String> unsupported = Map.of("foo", "bar");
        assertThrows(RuntimeException.class, () -> YearConversions.toFloat(unsupported, converter), "Unsupported source types should cause a conversion exception");
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("normalCases")
    void toFloat_normal_cases(Object from, Converter customConverter, float expected, Class<? extends Throwable> expectedException, String description) {
        Converter used = customConverter != null ? customConverter : converter;
        if (expectedException != null) {
            assertThrows(expectedException, () -> YearConversions.toFloat(from, used), description);
        } else {
            float result = YearConversions.toFloat(from, used);
            assertEquals(expected, result, 0.0001f, description);
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("errorCases")
    void toFloat_error_cases(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> YearConversions.toFloat(from, converter), description);
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("customConverterCases")
    void toFloat_custom_converter_cases(Object from, String converterType, Float expected, Class<? extends Throwable> expectedException, String description) {
        // Create a mock Converter that mimics the required behaviour for each test case.
        Converter custom = mock(Converter.class);
        switch(converterType) {
            case "doubling":
                when(custom.convert(any(), any())).thenAnswer(invocation -> {
                    Object src = invocation.getArgument(0);
                    if (src instanceof Number) {
                        return ((Number) src).intValue() * 2;
                    }
                    return null;
                });
                break;
            case "nullReturning":
                when(custom.convert(any(), any())).thenReturn(null);
                break;
            case "exceptionThrowing":
                when(custom.convert(any(), any())).thenThrow(new RuntimeException("converter exception"));
                break;
            case "unsupportedReturn":
                when(custom.convert(any(), any())).thenReturn(new Object());
                break;
            case "largeNumberReturning":
                when(custom.convert(any(), any())).thenReturn(Long.MAX_VALUE);
                break;
            default:
                throw new IllegalArgumentException("Unknown custom converter type: " + converterType);
        }
        if (expectedException != null) {
            assertThrows(expectedException, () -> YearConversions.toFloat(from, custom), description);
        } else {
            float result = YearConversions.toFloat(from, custom);
            assertEquals(expected.floatValue(), result, 0.0001f, description);
        }
    }
}