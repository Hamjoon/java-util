package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

class NumberConversions_integerTypeToBigInteger_Test {

    private Converter converter;

    /**
     * Placeholder exception types used by the library.
     * In a real project these would be imported from the library's package.
     */
    class ConversionException extends RuntimeException {

        public ConversionException(String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract in this test environment; create an anonymous concrete subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> validIntegerAndNumericProvider() {
        return Stream.of(// plain Integer
        Arguments.of(42, BigInteger.valueOf(42L)), // Long
        Arguments.of(1234567890123L, BigInteger.valueOf(1234567890123L)), // numeric String
        Arguments.of("9876543210", new BigInteger("9876543210")), // BigDecimal (fractional part discarded)
        Arguments.of(new BigDecimal("12345"), BigInteger.valueOf(12345L)), // Double (truncates toward zero)
        Arguments.of(3.14d, BigInteger.valueOf(3L)), // AtomicInteger
        Arguments.of(new AtomicInteger(7), BigInteger.valueOf(7L)), // java.util.Date (epoch milliseconds)
        Arguments.of(new Date(0L), BigInteger.valueOf(0L)));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// null source – library throws NPE according to the JSON spec
        Arguments.of(null, NullPointerException.class, "null source"), // Boolean not supported
        Arguments.of(true, ConversionException.class, "boolean source"), // Non‑numeric string
        Arguments.of("not-a-number", NumberFormatException.class, "non‑numeric string"));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> additionalIntegerProvider() {
        return Stream.of(Arguments.of(Short.valueOf((short) -123), BigInteger.valueOf(-123L)), Arguments.of(Byte.valueOf((byte) 127), BigInteger.valueOf(127L)), Arguments.of(new AtomicLong(-999L), BigInteger.valueOf(-999L)), // BigInteger that fits into long
        Arguments.of(new BigInteger("1234567890123"), BigInteger.valueOf(1234567890123L)), // Float (truncates)
        Arguments.of(Float.valueOf(-12.99f), BigInteger.valueOf(-12L)));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(Arguments.of(Long.MAX_VALUE, BigInteger.valueOf(Long.MAX_VALUE)), Arguments.of(Long.MIN_VALUE, BigInteger.valueOf(Long.MIN_VALUE)), Arguments.of(new BigDecimal("12345.6789"), BigInteger.valueOf(12345L)));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> stringParsingProvider() {
        return Stream.of(Arguments.of("   42  ", BigInteger.valueOf(42L)), Arguments.of("+99", BigInteger.valueOf(99L)), Arguments.of("0xFF", NumberFormatException.class));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> temporalConversionProvider() {
        Timestamp ts = new Timestamp(1625097600000L);
        Instant instant = Instant.ofEpochMilli(123456789L);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(555555555L);
        return Stream.of(Arguments.of(ts, BigInteger.valueOf(1625097600000L)), Arguments.of(instant, BigInteger.valueOf(123456789L)), Arguments.of(cal, BigInteger.valueOf(555555555L)));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> specialFloatingProvider() {
        return Stream.of(Arguments.of(Double.NaN, ConversionException.class), Arguments.of(Double.POSITIVE_INFINITY, ConversionException.class), Arguments.of(Float.NEGATIVE_INFINITY, ConversionException.class));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> unsupportedTemporalProvider() {
        return Stream.of(Arguments.of(LocalDate.of(2020, 1, 1), ConversionException.class), Arguments.of(LocalDateTime.of(2020, 1, 1, 12, 30, 45), ConversionException.class), Arguments.of(Year.of(2020), ConversionException.class), Arguments.of(ZonedDateTime.now(), ConversionException.class), Arguments.of(OffsetDateTime.now(), ConversionException.class), Arguments.of(Duration.ofHours(5), ConversionException.class));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> stringEdgeCasesProvider() {
        return Stream.of(Arguments.of("", NumberFormatException.class), Arguments.of("   ", NumberFormatException.class), Arguments.of("1e3", NumberFormatException.class), Arguments.of("123abc", NumberFormatException.class));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(Arguments.of("9223372036854775808", NumberFormatException.class), Arguments.of(new BigDecimal("9.223372036854775807E18"), ConversionException.class), Arguments.of(new BigInteger("9223372036854775808"), ConversionException.class));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> unsupportedObjectsProvider() {
        return Stream.of(Arguments.of(new Object(), ConversionException.class), Arguments.of(new int[] { 1, 2, 3 }, ConversionException.class), Arguments.of(new AtomicBoolean(true), ConversionException.class));
    }

    @Test
    void integerFromInteger() {
        Integer source = 42;
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(42L), result);
    }

    @Test
    void integerFromLong() {
        Long source = 1234567890123L;
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(1234567890123L), result);
    }

    @Test
    void integerFromShort() {
        Short source = 7;
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(7L), result);
    }

    @Test
    void integerFromByte() {
        Byte source = 9;
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(9L), result);
    }

    @Test
    void integerFromAtomicInteger() {
        AtomicInteger source = new AtomicInteger(15);
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(15L), result);
    }

    @Test
    void integerFromAtomicLong() {
        AtomicLong source = new AtomicLong(27L);
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(27L), result);
    }

    @Test
    void integerFromString() {
        String source = "99";
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(99L), result);
    }

    @Test
    void integerFromNull() {
        BigInteger result = NumberConversions.integerTypeToBigInteger(null, converter);
        // Converter returns 0 for null numeric conversion, so we expect BigInteger.ZERO
        assertEquals(BigInteger.ZERO, result);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("validIntegerAndNumericProvider")
    void validIntegerAndNumericConversions(Object from, BigInteger expected) {
        BigInteger result = NumberConversions.integerTypeToBigInteger(from, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0} expects {2}")
    @MethodSource("edgeCasesProvider")
    void edgeCasesAndErrorHandling(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.integerTypeToBigInteger(from, converter), "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("additionalIntegerProvider")
    void additionalIntegerAndPrimitiveTypes(Object from, BigInteger expected) {
        BigInteger result = NumberConversions.integerTypeToBigInteger(from, converter);
        assertEquals(expected, result);
    }

    @Test
    void bigIntegerOutOfRangeThrowsConversionException() {
        // Value exceeds Long.MAX_VALUE – toLong cannot represent it.
        // Long.MAX_VALUE + 1
        BigInteger tooBig = new BigInteger("9223372036854775808");
        assertThrows(ConversionException.class, () -> NumberConversions.integerTypeToBigInteger(tooBig, converter));
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("boundaryValuesProvider")
    void boundaryNumericValues(Object from, BigInteger expected) {
        BigInteger result = NumberConversions.integerTypeToBigInteger(from, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\"")
    @MethodSource("stringParsingProvider")
    void stringParsingVariations(String from, Object expectedOrException) {
        if (expectedOrException instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expectedOrException;
            assertThrows(ex, () -> NumberConversions.integerTypeToBigInteger(from, converter));
        } else {
            BigInteger expected = (BigInteger) expectedOrException;
            BigInteger result = NumberConversions.integerTypeToBigInteger(from, converter);
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("temporalConversionProvider")
    void temporalTypesConversion(Object from, BigInteger expected) {
        BigInteger result = NumberConversions.integerTypeToBigInteger(from, converter);
        assertEquals(expected, result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void nullConverterThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.integerTypeToBigInteger(42, null));
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("specialFloatingProvider")
    void specialFloatingPointValues(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.integerTypeToBigInteger(from, converter));
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("unsupportedTemporalProvider")
    void unsupportedTemporalTypes(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.integerTypeToBigInteger(from, converter));
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\"")
    @MethodSource("stringEdgeCasesProvider")
    void stringEdgeCases(String from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.integerTypeToBigInteger(from, converter));
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("outOfRangeProvider")
    void outOfRangeNumericValues(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.integerTypeToBigInteger(from, converter));
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("unsupportedObjectsProvider")
    void unsupportedObjectTypes(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.integerTypeToBigInteger(from, converter));
    }
}
