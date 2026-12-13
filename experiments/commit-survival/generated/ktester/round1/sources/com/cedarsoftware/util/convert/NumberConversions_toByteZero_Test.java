package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toByteZero_Test {

    /**
     * Supplies the exhaustive list of test cases described in the JSON payload.
     */
    private static Stream<Arguments> provideToByteZeroCases() {
        // ---- converters -------------------------------------------------
        Converter nullConverter = null;
        Converter mockConverter = mock(Converter.class);
        // no stubbing – we only verify that it is never called
        Converter throwingConverter = mock(Converter.class);
        // any call to the mock should throw – this proves the method never calls it
        doThrow(new RuntimeException("Converter must not be invoked")).when(throwingConverter).convert(any(), any());
        Converter recordingConverter = mock(Converter.class);
        // again, we only verify no interaction
        // ---- argument values --------------------------------------------
        Object someString = "someString";
        Object integer123 = Integer.valueOf(123);
        Object double45_67 = Double.valueOf(45.67);
        Object boolTrue = Boolean.TRUE;
        Object charA = Character.valueOf('A');
        Object byte7 = Byte.valueOf((byte) 7);
        Object short12 = Short.valueOf((short) 12);
        Object longValue = Long.valueOf(1234567890123L);
        Object bigDecimal = new BigDecimal("12345.678");
        Object bigInteger = new BigInteger("987654321");
        Object atomicInt = new AtomicInteger(42);
        Object atomicLong = new AtomicLong(99L);
        Object date = new Date();
        Object calendar = Calendar.getInstance();
        Object genericObject = new Object();
        return Stream.of(// group: NumberConversions.toByteZero
        Arguments.of(null, nullConverter, "Both parameters null – should return zero"), Arguments.of(someString, nullConverter, "Non‑null 'from' (String) with null converter"), Arguments.of(null, mockConverter, "Null 'from' with a mock Converter"), Arguments.of(integer123, mockConverter, "Integer 'from' with a mock Converter"), Arguments.of(double45_67, mockConverter, "Floating‑point 'from' with a mock Converter"), // group: NumberConversions.toByteZero_additional
        Arguments.of(boolTrue, nullConverter, "Boolean 'from' with null converter"), Arguments.of(charA, nullConverter, "Character 'from' with null converter"), Arguments.of(byte7, nullConverter, "Byte object as 'from' with null converter"), Arguments.of(short12, nullConverter, "Short object as 'from' with null converter"), Arguments.of(longValue, nullConverter, "Long value as 'from' with null converter"), Arguments.of(bigDecimal, nullConverter, "BigDecimal instance as 'from' with null converter"), Arguments.of(bigInteger, nullConverter, "BigInteger instance as 'from' with null converter"), Arguments.of(atomicInt, nullConverter, "AtomicInteger as 'from' with null converter"), Arguments.of(atomicLong, nullConverter, "AtomicLong as 'from' with null converter"), Arguments.of(date, nullConverter, "java.util.Date instance as 'from' with null converter"), Arguments.of(calendar, nullConverter, "java.util.Calendar instance as 'from' with null converter"), Arguments.of(null, throwingConverter, "Null 'from' with a Converter that throws on any call"), Arguments.of(genericObject, recordingConverter, "Arbitrary object with a mock Converter that records calls"), Arguments.of(null, nullConverter, "Both parameters explicitly null – identity test (repeated calls)"));
    }

    @Test
    void toByteZeroReturnsZeroWhenFromIsNull() {
        // given
        Object from = null;
        Converter converter = mock(Converter.class);
        // when
        Byte result = NumberConversions.toByteZero(from, converter);
        // then
        assertEquals(Byte.valueOf((byte) 0), result, "toByteZero should return Byte zero even when the source object is null");
    }

    @Test
    void toByteZeroReturnsZeroWhenFromIsNonNull() {
        // given
        Object from = "any non‑null value";
        Converter converter = mock(Converter.class);
        // when
        Byte result = NumberConversions.toByteZero(from, converter);
        // then
        assertEquals(Byte.valueOf((byte) 0), result, "toByteZero should always return Byte zero regardless of the source value");
    }

    @Test
    void toByteZeroIgnoresConverterBehaviour() {
        // given
        Object from = 12345;
        Converter converter = mock(Converter.class);
        // Even if the mock is programmed to return something else, the method under test
        // does not use the converter, it always returns the constant zero.
        when(converter.convert(any(), any())).thenReturn((byte) 99);
        // when
        Byte result = NumberConversions.toByteZero(from, converter);
        // then
        assertEquals(Byte.valueOf((byte) 0), result, "toByteZero must ignore any converter logic and always return zero");
    }

    /* -------------------------------------------------------------
     * Parameterised test covering all combinations from the JSON.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToByteZeroCases")
    void toByteZeroAlwaysReturnsZero(Object from, Converter converter, String description) {
        // when
        Byte result = NumberConversions.toByteZero(from, converter);
        // then
        assertEquals(Byte.valueOf((byte) 0), result, "toByteZero must always return a Byte representing zero");
        // The method must never interact with the converter (if one is supplied)
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }

    /* -------------------------------------------------------------
     * Additional test verifying that the same constant instance is
     * returned on repeated invocations (identity test).
     * ------------------------------------------------------------- */
    @Test
    void toByteZeroReturnsSameInstanceOnRepeatedCalls() {
        // given
        Converter mockConverter = mock(Converter.class);
        Object firstFrom = "first call";
        Object secondFrom = null;
        // when
        Byte first = NumberConversions.toByteZero(firstFrom, mockConverter);
        Byte second = NumberConversions.toByteZero(secondFrom, mockConverter);
        // then
        assertSame(first, second, "toByteZero must return the same Byte constant instance on every call");
        verifyNoInteractions(mockConverter);
    }
}