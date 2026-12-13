package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OffsetTimeConversions_toAtomicLong_Test {

    private Converter converter;

    /**
     * Simple test type used for custom‑converter scenarios.
     */
    static class Foo {

        private final String value;

        Foo(String v) {
            this.value = v;
        }

        String getValue() {
            return value;
        }
    }

    /**
     * Another test type that the custom converter cannot handle.
     */
    static class Bar {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use default options – the Converter works out‑of‑the‑box for the
        // primitive and time conversions we need in the tests.
        // ConverterOptions is abstract, so we create an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /* -------------------------------------------------------------
     *  Numeric primitive and wrapper types
     * ------------------------------------------------------------- */
    static Stream<Arguments> numericPrimitiveProvider() {
        return Stream.of(
                Arguments.of(123, 123L),
                Arguments.of(123L, 123L),
                Arguments.of(123.45, 123L),
                Arguments.of(new BigDecimal("9876543210.99"), 9876543210L),
                Arguments.of(new BigInteger("9223372036854775806"), 9223372036854775806L)
        );
    }

    /* -------------------------------------------------------------
     *  String representations of numbers
     * ------------------------------------------------------------- */
    static Stream<Arguments> stringNumberProvider() {
        return Stream.of(
                Arguments.of("456", 456L),
                Arguments.of("   789   ", 789L),
                Arguments.of("-321", -321L),
                Arguments.of("12.34", 12L)
        );
    }

    /* -------------------------------------------------------------
     *  OffsetTime conversion
     * ------------------------------------------------------------- */
    static Stream<Arguments> offsetTimeProvider() {
        return Stream.of(
                Arguments.of(OffsetTime.parse("13:45:30+02:00"),
                        13L * 3600 + 45L * 60 + 30L),
                Arguments.of(OffsetTime.parse("00:00:00Z"), 0L)
        );
    }

    /* -------------------------------------------------------------
     *  Boundary numeric values
     * ------------------------------------------------------------- */
    static Stream<Arguments> boundaryLongProvider() {
        return Stream.of(
                Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE),
                Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE)
        );
    }

    @Test
    void toAtomicLong_fromOffsetTime_returnsCorrectAtomicLong() {
        // Given: an OffsetTime instance (13:45:30.123456789+02:00)
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHours(2));
        // When: converting via the method under test
        AtomicLong result = OffsetTimeConversions.toAtomicLong(offsetTime, converter);
        // Then: the value should match what the Converter would produce for a Long
        long expected = converter.convert(offsetTime, Long.class);
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(expected, result.get(), "AtomicLong value should equal the long conversion of the OffsetTime");
    }

    @Test
    void toAtomicLong_fromLong_returnsSameValue() {
        // Given
        Long source = 9_876_543_210L;
        // When
        AtomicLong result = OffsetTimeConversions.toAtomicLong(source, converter);
        // Then
        assertEquals(source.longValue(), result.get(), "AtomicLong should contain the same long value as the source");
    }

    @Test
    void toAtomicLong_fromStringNumber_returnsParsedLong() {
        // Given
        String source = "123456";
        // When
        AtomicLong result = OffsetTimeConversions.toAtomicLong(source, converter);
        // Then
        assertEquals(123_456L, result.get(), "AtomicLong should contain the numeric value parsed from the string");
    }

    @Test
    void toAtomicLong_fromNull_returnsZeroAtomicLong() {
        // Given
        Object source = null;
        // When
        AtomicLong result = OffsetTimeConversions.toAtomicLong(source, converter);
        // Then
        assertEquals(0L, result.get(), "Null input should be converted to an AtomicLong holding 0");
    }

    @Test
    void toAtomicLong_fromMapWithValueKey_returnsParsedLong() {
        // Given: a map that the Converter recognises for numeric conversion
        var map = Map.of("_v", "777");
        // When
        AtomicLong result = OffsetTimeConversions.toAtomicLong(map, converter);
        // Then
        assertEquals(777L, result.get(), "AtomicLong should contain the numeric value extracted from the map");
    }

    @ParameterizedTest(name = "numeric primitive conversion: {0} → {1}")
    @MethodSource("numericPrimitiveProvider")
    void toAtomicLong_numericPrimitives(Object input, long expected) {
        AtomicLong result = OffsetTimeConversions.toAtomicLong(input, converter);
        assertEquals(expected, result.get(), "AtomicLong value should match the expected long conversion");
    }

    @ParameterizedTest(name = "string number conversion: \"{0}\" → {1}")
    @MethodSource("stringNumberProvider")
    void toAtomicLong_stringNumbers(String input, long expected) {
        AtomicLong result = OffsetTimeConversions.toAtomicLong(input, converter);
        assertEquals(expected, result.get(), "AtomicLong should contain the numeric value parsed from the string");
    }

    @Test
    void toAtomicLong_stringNonNumeric_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong("notANumber", converter),
                "Non‑numeric strings must cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "OffsetTime conversion: {0} → {1}")
    @MethodSource("offsetTimeProvider")
    void toAtomicLong_offsetTime(OffsetTime input, long expected) {
        AtomicLong result = OffsetTimeConversions.toAtomicLong(input, converter);
        assertEquals(expected, result.get(), "AtomicLong should represent seconds since midnight, ignoring the offset");
    }

    /* -------------------------------------------------------------
     *  Null and unsupported types
     * ------------------------------------------------------------- */
    @Test
    void toAtomicLong_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> OffsetTimeConversions.toAtomicLong(null, converter),
                "Null input should raise NullPointerException");
    }

    @Test
    void toAtomicLong_unsupportedObject_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(new Object(), converter),
                "Unsupported object types must cause IllegalArgumentException");
    }

    @Test
    void toAtomicLong_customConverter_success() {
        Foo foo = new Foo("12345");
        Converter custom = mock(Converter.class);
        when(custom.convert(eq(foo), eq(Long.class))).thenReturn(Long.valueOf(foo.getValue()));
        AtomicLong result = OffsetTimeConversions.toAtomicLong(foo, custom);
        assertEquals(12345L, result.get(), "Custom converter should be used to obtain the long value");
    }

    @Test
    void toAtomicLong_customConverter_failure() {
        Bar bar = new Bar();
        Converter custom = mock(Converter.class);
        when(custom.convert(eq(bar), eq(Long.class))).thenThrow(new IllegalArgumentException("cannot convert"));
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(bar, custom),
                "If the custom converter cannot produce a Long, IllegalArgumentException must be thrown");
    }

    @ParameterizedTest(name = "boundary long value: {0}")
    @MethodSource("boundaryLongProvider")
    void toAtomicLong_boundaryLong(Long input, long expected) {
        AtomicLong result = OffsetTimeConversions.toAtomicLong(input, converter);
        assertEquals(expected, result.get(), "Maximum and minimum long values must be wrapped unchanged");
    }

    @Test
    void toAtomicLong_bigIntegerOverflow_throwsIllegalArgumentException() {
        // Long.MAX_VALUE + 1
        BigInteger tooBig = new BigInteger("9223372036854775808");
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(tooBig, converter),
                "BigInteger larger than Long.MAX_VALUE must cause IllegalArgumentException");
    }

    @Test
    void toAtomicLong_bigIntegerUnderflow_throwsIllegalArgumentException() {
        // Long.MIN_VALUE - 1
        BigInteger tooSmall = new BigInteger("-9223372036854775809");
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(tooSmall, converter),
                "BigInteger smaller than Long.MIN_VALUE must cause IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  String numeric overflow / underflow
     * ------------------------------------------------------------- */
    @Test
    void toAtomicLong_stringOverflow_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong("9223372036854775808", converter),
                "String representing a number > Long.MAX_VALUE must cause IllegalArgumentException");
    }

    @Test
    void toAtomicLong_stringUnderflow_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong("-9223372036854775809", converter),
                "String representing a number < Long.MIN_VALUE must cause IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  Floating point special values
     * ------------------------------------------------------------- */
    @Test
    void toAtomicLong_doubleNaN_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(Double.NaN, converter),
                "NaN cannot be converted to a long");
    }

    @Test
    void toAtomicLong_doublePosInfinity_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(Double.POSITIVE_INFINITY, converter),
                "Positive infinity cannot be converted to a long");
    }

    @Test
    void toAtomicLong_floatNegInfinity_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(Float.NEGATIVE_INFINITY, converter),
                "Negative infinity cannot be converted to a long");
    }

    /* -------------------------------------------------------------
     *  BigDecimal overflow / underflow
     * ------------------------------------------------------------- */
    @Test
    void toAtomicLong_bigDecimalOverflow_throwsIllegalArgumentException() {
        // > Long.MAX_VALUE
        BigDecimal tooBig = new BigDecimal("9223372036854775808");
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(tooBig, converter),
                "BigDecimal exceeding Long.MAX_VALUE must cause IllegalArgumentException");
    }

    @Test
    void toAtomicLong_bigDecimalUnderflow_throwsIllegalArgumentException() {
        // < Long.MIN_VALUE
        BigDecimal tooSmall = new BigDecimal("-9223372036854775809");
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(tooSmall, converter),
                "BigDecimal below Long.MIN_VALUE must cause IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  Unsupported temporal types
     * ------------------------------------------------------------- */
    @Test
    void toAtomicLong_instantUnsupported_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(Instant.now(), converter),
                "Instant is not a supported source type");
    }

    @Test
    void toAtomicLong_localDateUnsupported_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(LocalDate.now(), converter),
                "LocalDate is not a supported source type");
    }

    @Test
    void toAtomicLong_dateUnsupported_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(new java.util.Date(), converter),
                "java.util.Date is not a supported source type");
    }

    /* -------------------------------------------------------------
     *  Converter exception propagation
     * ------------------------------------------------------------- */
    @Test
    void toAtomicLong_converterThrowsRuntimeException_propagates() {
        Foo foo = new Foo("bad");
        Converter badConverter = mock(Converter.class);
        when(badConverter.convert(eq(foo), eq(Long.class))).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> OffsetTimeConversions.toAtomicLong(foo, badConverter),
                "RuntimeException from the supplied Converter must propagate unchanged");
        assertEquals("boom", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  Unsupported CharSequence type
     * ------------------------------------------------------------- */
    @Test
    void toAtomicLong_stringBuilderUnsupported_throwsIllegalArgumentException() {
        StringBuilder sb = new StringBuilder("12345");
        assertThrows(IllegalArgumentException.class,
                () -> OffsetTimeConversions.toAtomicLong(sb, converter),
                "StringBuilder (CharSequence) is not explicitly supported");
    }
}