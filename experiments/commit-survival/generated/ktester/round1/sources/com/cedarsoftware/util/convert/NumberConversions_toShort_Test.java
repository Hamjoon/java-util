package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toShort_Test {

    @Mock
    private Converter // Converter is not used by toShort, but we need a non‑null instance
    converter;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito @Mock fields are initialised automatically by the extension,
        // but we also reset any previous interactions for safety.
        reset(converter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the method under test never touches the Converter instance.
        verifyNoInteractions(converter);
    }

    private static Stream<Arguments> conversionTestCases() {
        return Stream.of(// Short → same value
        arguments(Short.valueOf((short) 123), "123", "Converts a Short instance; should return the same short value."), // Integer within range
        arguments(Integer.valueOf(321), "321", "Converts an Integer within short range; shortValue() yields the same numeric value."), // Integer overflow
        arguments(Integer.valueOf(40000), "-25536", "Converts an Integer outside short range; shortValue() truncates to lower 16 bits (40000 -> -25536)."), // Long overflow
        arguments(Long.valueOf(123456789L), "-13035", "Converts a Long with a value larger than short max; verifies overflow behavior of shortValue()."), // BigDecimal with fraction
        arguments(new BigDecimal("123.9"), "123", "Converts a BigDecimal with fractional part; shortValue() truncates toward zero."), // Double negative fraction
        arguments(Double.valueOf(-45.67), "-45", "Converts a Double with negative fractional part; shortValue() truncates toward zero."), // BigInteger at max short
        arguments(new BigInteger("32767"), "32767", "Converts a BigInteger exactly at Short.MAX_VALUE; should return 32767."), // BigInteger just above max short (overflow)
        arguments(new BigInteger("32768"), "-32768", "Converts a BigInteger just above Short.MAX_VALUE; overflow to Short.MIN_VALUE."), // Null source → NPE
        arguments(null, "java.lang.NullPointerException", "Passing null as the source object should cause a NullPointerException when shortValue() is invoked."), // Non‑Number source → ClassCastException
        arguments("not a number", "java.lang.ClassCastException", "Passing a non‑Number object should trigger a ClassCastException at the cast to Number."), // AtomicInteger (implements Number)
        arguments(new AtomicInteger(200), "200", "AtomicInteger implements Number; conversion should return its short value."));
    }

    private static Stream<Arguments> additionalConversionTestCases() {
        return Stream.of(arguments(Byte.valueOf((byte) 42), "42", "Converts a Byte instance; should return the same numeric value as short."), arguments(Byte.valueOf((byte) -128), "-128", "Converts a negative Byte value; verifies sign preservation in short conversion."), arguments(Short.MAX_VALUE, "32767", "Boundary test: conversion of Short.MAX_VALUE should return 32767."), arguments(Short.MIN_VALUE, "-32768", "Boundary test: conversion of Short.MIN_VALUE should return -32768."), arguments(new AtomicLong(12345L), "12345", "AtomicLong implements Number; conversion should return its short value."), arguments(Float.valueOf(123.9f), "123", "Float with fractional part; shortValue() truncates toward zero."), arguments(Float.valueOf(-45.9f), "-45", "Negative Float with fractional part; verifies truncation toward zero."), arguments(Float.NaN, "0", "Float.NaN is cast to short as 0 according to Java's narrowing conversion rules."), arguments(Float.POSITIVE_INFINITY, "-1", "Positive infinity narrows to int max then to short, resulting in -1."), arguments(Float.NEGATIVE_INFINITY, "0", "Negative infinity narrows to int min then to short, resulting in 0."), arguments(Double.NaN, "0", "Double.NaN is cast to short as 0."), arguments(Double.POSITIVE_INFINITY, "-1", "Positive infinity for double follows same narrowing rules as Float, yielding -1."), arguments(Double.NEGATIVE_INFINITY, "0", "Negative infinity for double yields 0 after narrowing."), arguments(new BigDecimal("123456"), "-7616", "BigDecimal far beyond short range; overflow behavior matches shortValue() truncation."), arguments(new BigDecimal("-123456"), "7616", "Negative BigDecimal beyond short range; verifies two's complement overflow handling."), arguments(new BigInteger("-40000"), "25536", "Negative BigInteger outside short range; overflow yields positive short value."), arguments(new AtomicBoolean(true), "java.lang.ClassCastException", "AtomicBoolean does not implement Number; cast should fail with ClassCastException."), arguments(new Object(), "java.lang.ClassCastException", "Arbitrary non‑Number object should trigger a ClassCastException."), arguments(Short.valueOf((short) -123), "-123", "Pass a non‑null Converter instance; method ignores it and returns correct short value."));
    }

    private static Stream<Arguments> customNumberExceptionTestCases() {
        // Helper to create anonymous Number implementations
        Number npeNumber = new Number() {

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

            @Override
            public short shortValue() {
                throw new NullPointerException("shortValue NPE");
            }
        };
        Number iaeNumber = new Number() {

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

            @Override
            public short shortValue() {
                throw new IllegalArgumentException("illegal");
            }
        };
        Number rteNumber = new Number() {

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

            @Override
            public short shortValue() {
                throw new RuntimeException("runtime");
            }
        };
        return Stream.of(arguments(npeNumber, "java.lang.NullPointerException", "Custom Number implementation throws NullPointerException from shortValue(); method should propagate the exception."), arguments(iaeNumber, "java.lang.IllegalArgumentException", "Custom Number implementation throws IllegalArgumentException from shortValue(); method should propagate the exception."), arguments(rteNumber, "java.lang.RuntimeException", "Custom Number implementation throws a generic RuntimeException from shortValue(); method should propagate the exception."));
    }

    @Test
    void toShort_fromInteger_returnsSameValue() {
        Integer source = 12_345;
        short result = NumberConversions.toShort(source, converter);
        assertEquals((short) 12_345, result);
    }

    @Test
    void toShort_fromLongTruncatesToShort() {
        // exceeds Short.MAX_VALUE (32767)
        Long source = 40_000L;
        short result = NumberConversions.toShort(source, converter);
        // Expected short value is the low‑order 16 bits of 40000 -> -25536
        assertEquals((short) 40_000L, result);
    }

    @Test
    void toShort_fromDoubleTruncatesDecimalPart() {
        Double source = 12.34;
        short result = NumberConversions.toShort(source, converter);
        assertEquals((short) 12, result);
    }

    @Test
    void toShort_fromBigDecimalTruncatesDecimalPart() {
        BigDecimal source = new BigDecimal("123.99");
        short result = NumberConversions.toShort(source, converter);
        assertEquals((short) 123, result);
    }

    @Test
    void toShort_fromBytePromotesToShort() {
        Byte source = (byte) 7;
        short result = NumberConversions.toShort(source, converter);
        assertEquals((short) 7, result);
    }

    @Test
    void toShort_fromShortReturnsIdentity() {
        Short source = (short) -5;
        short result = NumberConversions.toShort(source, converter);
        assertEquals((short) -5, result);
    }

    @Test
    void toShort_fromNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toShort(null, converter));
    }

    /* -------------------------------------------------------------
     *  Group 1 – “NumberConversions.toShort conversion tests”
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("conversionTestCases")
    void toShort_conversionTests(Object from, String expected, String description) throws Exception {
        if (expected.startsWith("java.lang.")) {
            // Expected an exception – resolve the class and assert it is thrown
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) Class.forName(expected);
            assertThrows(exClass, () -> NumberConversions.toShort(from, converter), description);
        } else {
            short expectedValue = Short.parseShort(expected);
            short result = NumberConversions.toShort(from, converter);
            assertEquals(expectedValue, result, description);
        }
    }

    /* -------------------------------------------------------------
     *  Group 2 – “NumberConversions.toShort additional conversion tests”
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalConversionTestCases")
    void toShort_additionalConversionTests(Object from, String expected, String description) throws Exception {
        if (expected.startsWith("java.lang.")) {
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) Class.forName(expected);
            assertThrows(exClass, () -> NumberConversions.toShort(from, converter), description);
        } else {
            short expectedValue = Short.parseShort(expected);
            short result = NumberConversions.toShort(from, converter);
            assertEquals(expectedValue, result, description);
        }
    }

    /* -------------------------------------------------------------
     *  Group 3 – “NumberConversions.toShort custom Number exception tests”
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("customNumberExceptionTestCases")
    void toShort_customNumberExceptionTests(Number from, String expectedException, String description) throws Exception {
        Class<? extends Throwable> exClass = (Class<? extends Throwable>) Class.forName(expectedException);
        assertThrows(exClass, () -> NumberConversions.toShort(from, converter), description);
    }
}
