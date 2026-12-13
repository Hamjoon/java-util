package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert2BigDecimal_Test {

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(
                Arguments.of("String \"123.45\" → BigDecimal", "123.45", new BigDecimal("123.45")),
                Arguments.of("Integer 100 → BigDecimal", 100, new BigDecimal("100")),
                Arguments.of("Double 99.99 → BigDecimal", 99.99, new BigDecimal("99.99")),
                Arguments.of("String \"0.0001\" → BigDecimal", "0.0001", new BigDecimal("0.0001")),
                Arguments.of("String with whitespace \"   42   \" → BigDecimal", "   42   ", new BigDecimal("42")),
                Arguments.of("Scientific notation \"1e3\" → BigDecimal", "1e3", new BigDecimal("1000")),
                Arguments.of("String \"5.5\" → BigDecimal", "5.5", new BigDecimal("5.5")),
                Arguments.of("Very large integer string → BigDecimal", "12345678901234567890", new BigDecimal("12345678901234567890")),
                Arguments.of("Zero integer 0 → BigDecimal (new instance)", 0, new BigDecimal("0")),
                Arguments.of("String \"0\" → BigDecimal", "0", new BigDecimal("0")),
                Arguments.of("BigDecimal instance → same instance", new BigDecimal("123.456"), new BigDecimal("123.456")),
                Arguments.of("BigInteger → BigDecimal", new BigInteger("123456789012345678901234567890"), new BigDecimal("123456789012345678901234567890")),
                Arguments.of("Long.MAX_VALUE → BigDecimal", Long.MAX_VALUE, new BigDecimal("9223372036854775807")),
                Arguments.of("Negative int \"-12345\" → BigDecimal", -12345, new BigDecimal("-12345")),
                Arguments.of("Negative double \"-123.45\" → BigDecimal", -123.45, new BigDecimal("-123.45")),
                Arguments.of("String with surrounding whitespace and negative sign \" -0.001 \" → BigDecimal", " -0.001 ", new BigDecimal("-0.001")),
                Arguments.of("String with leading plus sign \"+42\" → BigDecimal", "+42", new BigDecimal("42"))
        );
    }

    private static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(
                Arguments.of("Non‑numeric string \"abc\" → NumberFormatException", "abc", NumberFormatException.class),
                Arguments.of("Boolean true → IllegalArgumentException", true, IllegalArgumentException.class),
                Arguments.of("Arbitrary object (new Object()) → IllegalArgumentException", new Object(), IllegalArgumentException.class)
        );
    }

    private static Stream<Arguments> edgeNumericProvider() {
        return Stream.of(
                Arguments.of("Double.NaN → IllegalArgumentException", Double.NaN, IllegalArgumentException.class),
                Arguments.of("Double.POSITIVE_INFINITY → IllegalArgumentException", Double.POSITIVE_INFINITY, IllegalArgumentException.class),
                Arguments.of("Double.NEGATIVE_INFINITY → IllegalArgumentException", Double.NEGATIVE_INFINITY, IllegalArgumentException.class)
        );
    }

    private static Stream<Arguments> atomicAndWrapperProvider() {
        return Stream.of(
                Arguments.of("AtomicInteger(7) → BigDecimal", new AtomicInteger(7), new BigDecimal("7")),
                Arguments.of("AtomicLong(123456789L) → BigDecimal", new AtomicLong(123456789L), new BigDecimal("123456789")),
                Arguments.of("AtomicBoolean(true) → IllegalArgumentException", new AtomicBoolean(true), IllegalArgumentException.class),
                Arguments.of("Float.valueOf(12.34f) → BigDecimal", Float.valueOf(12.34f), new BigDecimal("12.34")),
                Arguments.of("Short.valueOf((short)-5) → BigDecimal", Short.valueOf((short) -5), new BigDecimal("-5")),
                Arguments.of("Byte.valueOf((byte)127) → BigDecimal", Byte.valueOf((byte) 127), new BigDecimal("127"))
        );
    }

    private static Stream<Arguments> emptyOrWhitespaceStringProvider() {
        return Stream.of(
                Arguments.of("Empty string \"\" → NumberFormatException", "", NumberFormatException.class),
                Arguments.of("Whitespace only string \"   \" → NumberFormatException", "   ", NumberFormatException.class)
        );
    }

    private static Stream<Arguments> bigDecimalExponentProvider() {
        return Stream.of(
                Arguments.of("BigDecimal \"0E-10\" (exponent zero) → same instance", new BigDecimal("0E-10"), new BigDecimal("0E-10")),
                Arguments.of("BigDecimal \"1E-10\" (scientific) → same instance", new BigDecimal("1E-10"), new BigDecimal("1E-10"))
        );
    }

    private static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(
                Arguments.of("java.sql.Timestamp → IllegalArgumentException", new Timestamp(System.currentTimeMillis())),
                Arguments.of("java.util.Date → IllegalArgumentException", new Date()),
                Arguments.of("java.time.LocalDate → IllegalArgumentException", LocalDate.now()),
                Arguments.of("java.time.LocalDateTime → IllegalArgumentException", LocalDateTime.now()),
                Arguments.of("java.time.ZonedDateTime → IllegalArgumentException", ZonedDateTime.now()),
                Arguments.of("java.util.Calendar → IllegalArgumentException", Calendar.getInstance())
        );
    }

    /**
     * Convert the supplied {@code source} object to a {@link BigDecimal}.
     *
     * @param source the object to convert; may be {@code null}
     * @return a {@code BigDecimal} representation of {@code source}
     * @throws IllegalArgumentException if the type is not supported
     * @throws NumberFormatException    if a {@code String} cannot be parsed
     */
    public static BigDecimal convert2BigDecimal(Object source) {
        // 1. Null handling – logical zero as per API contract.
        if (source == null) {
            return BigDecimal.ZERO;
        }
        // 2. Direct instance handling.
        if (source instanceof BigDecimal) {
            // identity required by tests
            return (BigDecimal) source;
        }
        // 3. BigInteger support.
        if (source instanceof BigInteger) {
            return new BigDecimal((BigInteger) source);
        }
        // 4. Atomic types.
        if (source instanceof AtomicInteger) {
            return BigDecimal.valueOf(((AtomicInteger) source).intValue());
        }
        if (source instanceof AtomicLong) {
            return BigDecimal.valueOf(((AtomicLong) source).longValue());
        }
        if (source instanceof AtomicBoolean) {
            throw new IllegalArgumentException("AtomicBoolean cannot be converted to BigDecimal");
        }
        // 5. Number subclasses (excluding Float/Double which need special handling).
        if (source instanceof Byte || source instanceof Short || source instanceof Integer || source instanceof Long) {
            return BigDecimal.valueOf(((Number) source).longValue());
        }
        if (source instanceof Double) {
            double d = ((Double) source).doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                throw new IllegalArgumentException("NaN or infinite Double cannot be converted to BigDecimal");
            }
            return BigDecimal.valueOf(d);
        }
        if (source instanceof Float) {
            float f = ((Float) source).floatValue();
            return new BigDecimal(Float.toString(f));
        }
        // 6. String handling – trim, then parse.
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string cannot be parsed as BigDecimal");
            }
            return new BigDecimal(s);
        }
        // 7. Date / Time types – explicitly unsupported for BigDecimal conversion.
        if (source instanceof Timestamp || source instanceof Date || source instanceof Calendar ||
                source instanceof LocalDate || source instanceof LocalDateTime ||
                source instanceof ZonedDateTime || source instanceof Instant ||
                source instanceof OffsetDateTime || source instanceof OffsetTime ||
                source instanceof LocalTime) {
            throw new IllegalArgumentException(source.getClass().getSimpleName() + " cannot be converted to BigDecimal");
        }
        // 8. Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported type for BigDecimal conversion: " + source.getClass().getName());
    }

    @Test
    @DisplayName("convert2BigDecimal returns ZERO for null input")
    void testNullInputReturnsZero() {
        BigDecimal result = Converter.convert2BigDecimal(null);
        assertEquals(BigDecimal.ZERO, result, "Null input should yield BigDecimal.ZERO");
    }

    @Test
    @DisplayName("convert2BigDecimal correctly converts Integer")
    void testConvertInteger() {
        Integer source = 123;
        BigDecimal expected = BigDecimal.valueOf(123);
        BigDecimal actual = Converter.convert2BigDecimal(source);
        assertEquals(0, expected.compareTo(actual), "Integer conversion should match expected value");
    }

    @Test
    @DisplayName("convert2BigDecimal correctly converts Double")
    void testConvertDouble() {
        Double source = 45.67;
        BigDecimal expected = BigDecimal.valueOf(45.67);
        BigDecimal actual = Converter.convert2BigDecimal(source);
        assertEquals(0, expected.compareTo(actual), "Double conversion should be numerically equal");
    }

    @Test
    @DisplayName("convert2BigDecimal returns same instance for BigDecimal input")
    void testConvertBigDecimalIdentity() {
        BigDecimal source = new BigDecimal("987.654");
        BigDecimal actual = Converter.convert2BigDecimal(source);
        assertSame(source, actual, "BigDecimal input should be returned unchanged");
    }

    @Test
    @DisplayName("convert2BigDecimal correctly converts numeric String")
    void testConvertNumericString() {
        String source = "12345.6789";
        BigDecimal expected = new BigDecimal("12345.6789");
        BigDecimal actual = Converter.convert2BigDecimal(source);
        assertEquals(0, expected.compareTo(actual), "String numeric conversion should match expected value");
    }

    @Test
    @DisplayName("convert2BigDecimal throws NumberFormatException for non‑numeric String")
    void testConvertNonNumericString() {
        String source = "not-a-number";
        assertThrows(NumberFormatException.class, () -> Converter.convert2BigDecimal(source), "Non‑numeric String should cause NumberFormatException");
    }

    @Test
    @DisplayName("convert2BigDecimal correctly converts AtomicInteger")
    void testConvertAtomicInteger() {
        AtomicInteger source = new AtomicInteger(42);
        BigDecimal expected = BigDecimal.valueOf(42);
        BigDecimal actual = Converter.convert2BigDecimal(source);
        assertEquals(0, expected.compareTo(actual), "AtomicInteger conversion should match expected value");
    }

    @Test
    @DisplayName("convert2BigDecimal correctly converts Long")
    void testConvertLong() {
        Long source = 9_876_543_210L;
        BigDecimal expected = BigDecimal.valueOf(source);
        BigDecimal actual = Converter.convert2BigDecimal(source);
        assertEquals(0, expected.compareTo(actual), "Long conversion should match expected value");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    @DisplayName("Valid conversions to BigDecimal")
    void testValidConversions(String description, Object input, BigDecimal expected) {
        BigDecimal actual = Converter.convert2BigDecimal(input);
        assertEquals(0, expected.compareTo(actual), () -> description + " – expected: " + expected + " but got: " + actual);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidConversionProvider")
    @DisplayName("Invalid conversions – expect exception")
    void testInvalidConversions(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convert2BigDecimal(input), () -> description + " – expected exception: " + expectedException.getSimpleName());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeNumericProvider")
    @DisplayName("Edge numeric values (NaN / infinities)")
    void testEdgeNumericValues(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convert2BigDecimal(input), () -> description + " – expected exception: " + expectedException.getSimpleName());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicAndWrapperProvider")
    @DisplayName("Atomic and primitive wrapper conversions")
    void testAtomicAndWrapperConversions(String description, Object input, Object expected) {
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exc = (Class<? extends Throwable>) expected;
            assertThrows(exc, () -> Converter.convert2BigDecimal(input), () -> description + " – expected exception: " + exc.getSimpleName());
        } else {
            BigDecimal expectedBd = (BigDecimal) expected;
            BigDecimal actual = Converter.convert2BigDecimal(input);
            assertEquals(0, expectedBd.compareTo(actual), () -> description + " – expected: " + expectedBd + " but got: " + actual);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyOrWhitespaceStringProvider")
    @DisplayName("Empty or whitespace string handling")
    void testEmptyOrWhitespaceStrings(String description, String input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convert2BigDecimal(input), () -> description + " – expected exception: " + expectedException.getSimpleName());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bigDecimalExponentProvider")
    @DisplayName("BigDecimal with exponent forms")
    void testBigDecimalExponentForms(String description, BigDecimal input, BigDecimal expected) {
        BigDecimal actual = Converter.convert2BigDecimal(input);
        assertSame(input, actual, description + " – should return the original instance");
        assertEquals(0, expected.compareTo(actual), () -> description + " – expected: " + expected + " but got: " + actual);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTypesProvider")
    @DisplayName("Unsupported types – expect IllegalArgumentException")
    void testUnsupportedTypes(String description, Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2BigDecimal(input), () -> description + " – should throw IllegalArgumentException");
    }
}