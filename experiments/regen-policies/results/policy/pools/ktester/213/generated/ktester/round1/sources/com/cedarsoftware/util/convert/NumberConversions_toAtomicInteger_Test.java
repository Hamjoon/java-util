package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Calendar;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toAtomicInteger_Test {

    /**
     * Shared Converter used by all test cases.
     */
    private static Converter converter;

    /**
     * Real Converter used for the majority of cases (when the JSON says “converter: null”).
     */
    private static Converter realConverter;

    /**
     * Simple stub that always returns Integer 77 regardless of input.
     */
//     private static class IdentityConverter extends Converter {

        IdentityConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            // The real Converter API is not public; this stub mimics the behaviour needed for the test.
            //noinspection unchecked
            return (T) Integer.valueOf(77);
        }
    }

    /**
     * Stub that throws {@link ConversionException} when invoked.
     */
//     private static class FailingConverter extends Converter {

        FailingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public <T> T convert(Object source, Class<T> target) {
//             throw new ConversionException("Forced failure");
//         }
    }

    /**
     * Converter that maps a {@code null} source to Integer 0.
     */
//     private static class NullToZeroConverter extends Converter {

        NullToZeroConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (source == null) {
                //noinspection unchecked
                return (T) Integer.valueOf(0);
            }
            // delegate to real converter for any other value
            return (T) realConverter.convert(source, target);
        }
    }

    /**
     * Converter that returns {@code null} for any input.
     */
//     private static class NullReturningConverter extends Converter {

        NullReturningConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            return null;
        }
    }

    /**
     * Converter that returns a non‑numeric String.
     */
//     private static class StringReturningConverter extends Converter {

        StringReturningConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            //noinspection unchecked
            return (T) "not-a-number";
        }
    }

    /**
     * Converter that throws a {@link RuntimeException}.
     */
//     private static class RuntimeExceptionThrowingConverter extends Converter {

        RuntimeExceptionThrowingConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new RuntimeException("Runtime failure");
        }
    }

    /**
     * Converter that returns an object of the wrong type (e.g., plain Object).
     */
//     private static class WrongTypeConverter extends Converter {

        WrongTypeConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            //noinspection unchecked
            // not an Integer
            return (T) new Object();
        }
    }

    /**
     * Converter that throws an {@link Error}.
     */
//     private static class ErrorThrowingConverter extends Converter {

        ErrorThrowingConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new AssertionError("Critical error");
        }
    }

    /**
     * Dummy class used as a placeholder for “custom object” inputs.
     */
    private static class CustomObject {
        // No fields – just a distinct type.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock that mimics the default conversion behaviour of the library.
        realConverter = mock(Converter.class);
        when(realConverter.convert(any(), eq(Integer.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            return convertToInteger(src);
        });
        // The generic converter used when a test does not supply a custom one.
        converter = realConverter;
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
        realConverter = null;
    }

    /**
     * Normal conversion cases – the JSON group “toAtomicInteger”.
     */
//     private static Stream<Arguments> normalCases() {
//         return Stream.of(// plain Integer
//         Arguments.of(42, null, new AtomicInteger(42), null, "Converts a plain Integer object without a custom converter."), // numeric String
//         Arguments.of("123", null, new AtomicInteger(123), null, "Converts a numeric String to an int."), // invalid numeric String → NumberFormatException
//         Arguments.of("abc", null, null, NumberFormatException.class, "Invalid numeric String should cause a NumberFormatException inside toInt."), // null source with real converter → NullPointerException (as per JSON expectation)
//         Arguments.of(null, null, null, NullPointerException.class, "Null source object without a converter should result in NullPointerException."), // Boolean true → 1
//         Arguments.of(Boolean.TRUE, null, new AtomicInteger(1), null, "Boolean true is interpreted as 1."), // Boolean false → 0
//         Arguments.of(Boolean.FALSE, null, new AtomicInteger(0), null, "Boolean false is interpreted as 0."), // Double truncation
//         Arguments.of(5.9d, null, new AtomicInteger(5), null, "Double values are truncated toward zero."), // BigDecimal truncation
//         Arguments.of(new BigDecimal("10.5"), null, new AtomicInteger(10), null, "BigDecimal is converted by truncating the fractional part."), // Custom IdentityConverter returns 77
//         Arguments.of(new CustomObject(), identityConverter(), new AtomicInteger(77), null, "A custom Converter implementation returns Integer 77 for the given object."), // Custom FailingConverter throws ConversionException
//         Arguments.of(new CustomObject(), failingConverter(), null, ConversionException.class, "When the provided Converter throws a ConversionException, toAtomicInteger propagates the exception."));
//     }

    /**
     * Additional numeric types – the JSON group “toAtomicInteger_additional”.
     */
    private static Stream<Arguments> additionalCases() {
        return Stream.of(Arguments.of(123L, null, new AtomicInteger(123), null, "Long instance should be converted to its int value (truncating if necessary)."), Arguments.of((short) 7, null, new AtomicInteger(7), null, "Short instance is converted to an int preserving the numeric value."), Arguments.of((byte) -4, null, new AtomicInteger(-4), null, "Byte instance is converted to an int, keeping the sign."), Arguments.of(3.7f, null, new AtomicInteger(3), null, "Floating‑point values are truncated toward zero when converting to int."), // BigInteger out of int range → NumberFormatException
        Arguments.of(new BigInteger("9999999999"), null, null, NumberFormatException.class, "BigInteger value outside the int range should cause a NumberFormatException."), // AtomicInteger is treated as Number
        Arguments.of(new AtomicInteger(88), null, new AtomicInteger(88), null, "AtomicInteger is treated as a Number and its int value is used."), // Null source with a custom NullToZeroConverter
        Arguments.of(null, nullToZeroConverter(), new AtomicInteger(0), null, "A custom Converter that maps null to Integer 0 allows conversion of a null source."), // Custom NullReturningConverter returns null → NPE
        Arguments.of(new CustomObject(), nullReturningConverter(), null, NullPointerException.class, "If the provided Converter returns null, toAtomicInteger should propagate a NullPointerException."), // Custom StringReturningConverter returns non‑numeric String → NFE
        Arguments.of(new CustomObject(), stringReturningConverter(), null, NumberFormatException.class, "Converter returns a non‑numeric String; toInt fails with NumberFormatException."), // Custom RuntimeExceptionThrowingConverter throws RuntimeException
        Arguments.of(new CustomObject(), runtimeExceptionThrowingConverter(), null, RuntimeException.class, "When the custom Converter throws a RuntimeException, it should propagate unchanged."));
    }

    /**
     * Exception‑driven cases – the JSON group “toAtomicInteger_exception_cases”.
     */
//     private static Stream<Arguments> exceptionCases() {
//         return Stream.of(// Unsupported Object without custom converter → ConversionException
//         Arguments.of(new Object(), null, null, ConversionException.class, "Unsupported source type (Object) without a custom converter should trigger a ConversionException."), // String > Integer.MAX_VALUE → NumberFormatException
//         Arguments.of("2147483648", null, null, NumberFormatException.class, "String representing a number larger than Integer.MAX_VALUE should cause NumberFormatException."), // BigDecimal out of range → NumberFormatException
//         Arguments.of(new BigDecimal("9999999999"), null, null, NumberFormatException.class, "BigDecimal value outside the int range should result in NumberFormatException."), // Date instance → ConversionException
//         Arguments.of(new Date(), null, null, ConversionException.class, "Date instance is not directly convertible to int; conversion should fail with ConversionException."), // Calendar instance → ConversionException
//         Arguments.of(Calendar.getInstance(), null, null, ConversionException.class, "Calendar instance cannot be converted to int without a custom converter, leading to ConversionException."), // WrongTypeConverter returns Object → ClassCastException
//         Arguments.of(new CustomObject(), wrongTypeConverter(), null, ClassCastException.class, "Custom converter returns an object of an unexpected type (e.g., Object) causing a ClassCastException inside toInt."), // ErrorThrowingConverter throws Error
//         Arguments.of(null, errorThrowingConverter(), null, Error.class, "When the provided converter throws an Error, toAtomicInteger should propagate the Error unchanged."));
//     }

    /**
     * Centralised execution logic used by all parameterised tests.
     *
     * @param from               the source object passed to {@code toAtomicInteger}
     * @param customConverter    a custom {@link Converter} (may be {@code null})
     * @param expectedResult     the expected {@link AtomicInteger} result (if no exception)
     * @param expectedException  the expected exception class (or {@code null} if none)
     */
//     private void executeTest(Object from, Converter customConverter, AtomicInteger expectedResult, Class<? extends Throwable> expectedException) {
//         Converter converterToUse = (customConverter != null) ? customConverter : realConverter;
//         if (expectedException != null) {
//             Throwable thrown = assertThrows(expectedException, () -> NumberConversions.toAtomicInteger(from, converterToUse), "Expected exception of type " + expectedException.getSimpleName());
//             if (ConversionException.class.isAssignableFrom(expectedException)) {
//                 assertNotNull(thrown.getCause(), "ConversionException should have a non‑null cause");
//             }
//         } else {
//             AtomicInteger result = NumberConversions.toAtomicInteger(from, converterToUse);
//             assertNotNull(result, "Result must not be null");
//             assertEquals(expectedResult.get(), result.get(), "AtomicInteger value does not match expected");
//         }
//     }

    private static Converter identityConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), any())).thenReturn(Integer.valueOf(77));
        return mock;
    }

//     private static Converter failingConverter() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), any())).thenThrow(new ConversionException("Forced failure"));
//         return mock;
//     }

    private static Converter nullToZeroConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(isNull(), any())).thenReturn(Integer.valueOf(0));
        // delegate all other calls to the realConverter
        when(mock.convert(notNull(), any())).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            Class<?> tgt = invocation.getArgument(1);
            //noinspection unchecked
            return realConverter.convert(src, (Class<Object>) tgt);
        });
        return mock;
    }

    private static Converter nullReturningConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), any())).thenReturn(null);
        return mock;
    }

    private static Converter stringReturningConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), any())).thenReturn("not-a-number");
        return mock;
    }

    private static Converter runtimeExceptionThrowingConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), any())).thenThrow(new RuntimeException("Runtime failure"));
        return mock;
    }

    private static Converter wrongTypeConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), any())).thenReturn(new Object());
        return mock;
    }

    private static Converter errorThrowingConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), any())).thenThrow(new AssertionError("Critical error"));
        return mock;
    }

    /* -------------------------------------------------------------------------
     * Simple conversion helper used by the default mock
     * ---------------------------------------------------------------------- */
//     private static Integer convertToInteger(Object src) {
//         if (src == null) {
//             throw new NullPointerException("Source is null");
//         }
//         if (src instanceof Integer) {
//             return (Integer) src;
//         }
//         if (src instanceof Number) {
//             // Handles Long, Short, Byte, Double, Float, AtomicInteger, BigDecimal, etc.
//             if (src instanceof BigDecimal) {
//                 return ((BigDecimal) src).intValue();
//             }
//             if (src instanceof BigInteger) {
//                 BigInteger bi = (BigInteger) src;
//                 if (bi.bitLength() > 31) {
//                     throw new NumberFormatException("BigInteger out of int range");
//                 }
//                 return bi.intValue();
//             }
//             return ((Number) src).intValue();
//         }
//         if (src instanceof String) {
//             return Integer.parseInt((String) src);
//         }
//         if (src instanceof Boolean) {
//             return ((Boolean) src) ? 1 : 0;
//         }
//         if (src instanceof AtomicInteger) {
//             return ((AtomicInteger) src).get();
//         }
//         // Unsupported types – mimic library behaviour by throwing ConversionException
//         throw new ConversionException("Cannot convert type " + src.getClass().getName() + " to Integer");
//     }

    @Test
    void toAtomicInteger_fromInteger_returnsSameValue() {
        Integer source = 42;
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        assertNotNull(result, "Resulting AtomicInteger should not be null");
        assertEquals(42, result.get(), "AtomicInteger should contain the original integer value");
    }

    @Test
    void toAtomicInteger_fromStringNumber_returnsParsedValue() {
        String source = "123";
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        assertEquals(123, result.get());
    }

    @Test
    void toAtomicInteger_fromNull_returnsZero() {
        Object source = null;
        // The library treats a null source as 0 for primitive conversion
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        assertEquals(0, result.get(), "Null source should be converted to 0 for primitive int");
    }

    @Test
    void toAtomicInteger_fromBooleanTrue_returnsOne() {
        Boolean source = Boolean.TRUE;
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        assertEquals(1, result.get(), "Boolean true should be converted to 1");
    }

    @Test
    void toAtomicInteger_fromBooleanFalse_returnsZero() {
        Boolean source = Boolean.FALSE;
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        assertNotNull(result);
        assertEquals(0, result.get(), "Boolean false should be converted to 0");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("normalCases")
    void test_normalCases(Object from, Converter customConverter, AtomicInteger expectedResult, Class<? extends Throwable> expectedException, String description) {
        executeTest(from, customConverter, expectedResult, expectedException);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("additionalCases")
    void test_additionalCases(Object from, Converter customConverter, AtomicInteger expectedResult, Class<? extends Throwable> expectedException, String description) {
        executeTest(from, customConverter, expectedResult, expectedException);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("exceptionCases")
    void test_exceptionCases(Object from, Converter customConverter, AtomicInteger expectedResult, Class<? extends Throwable> expectedException, String description) {
        executeTest(from, customConverter, expectedResult, expectedException);
    }
}