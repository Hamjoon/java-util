package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Calendar;
import java.util.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToBigDecimal_Test {

    /**
     * Provider for the null‑input test.
     */
    private static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of(null, null));
    }

    /**
     * Provider for all numeric primitive / wrapper cases.
     */
    private static Stream<Arguments> numericInputProvider() {
        return Stream.of(
                Arguments.of(123, BigDecimal.valueOf(123)),
                Arguments.of(123L, BigDecimal.valueOf(123L)),
                Arguments.of(12.34, BigDecimal.valueOf(12.34)),
                Arguments.of(1.23f, new BigDecimal("1.23")),
                Arguments.of(new BigDecimal("99.99"), new BigDecimal("99.99"))
        );
    }

    /**
     * Provider for {@link BigInteger} inputs.
     */
    private static Stream<Arguments> bigIntegerInputProvider() {
        return Stream.of(
                Arguments.of(new BigInteger("12345678901234567890"),
                        new BigDecimal(new BigInteger("12345678901234567890")))
        );
    }

    /**
     * Provider for String inputs – both successful and failing cases.
     */
    private static Stream<Arguments> stringInputProvider() {
        return Stream.of(
                Arguments.of("98765.4321", new BigDecimal("98765.4321")),
                Arguments.of("   42   ", new BigDecimal("42")),
                Arguments.of("", BigDecimal.ZERO),
                Arguments.of("not-a-number", NumberFormatException.class),
                Arguments.of("123abc", NumberFormatException.class),
                Arguments.of("   ", NumberFormatException.class)
        );
    }

    /**
     * Provider for inputs that the library does **not** support for BigDecimal conversion.
     */
    private static Stream<Arguments> unsupportedInputProvider() {
        return Stream.of(
                Arguments.of(Boolean.TRUE, Boolean.class),
                Arguments.of(Boolean.FALSE, Boolean.class),
                Arguments.of(new Date(0L), Date.class),
                Arguments.of(LocalDate.of(2023, 1, 1), LocalDate.class),
                Arguments.of(LocalDateTime.of(2023, 1, 1, 12, 0), LocalDateTime.class),
                Arguments.of(ZonedDateTime.parse("2023-01-01T12:00:00Z"), ZonedDateTime.class),
                Arguments.of(Calendar.getInstance(), Calendar.class)
        );
    }

    @Test
    void convertFromInteger() {
        Integer source = 42;
        BigDecimal result = Converter.convertToBigDecimal(source);
        assertNotNull(result, "Result should not be null for a non‑null source");
        assertEquals(BigDecimal.valueOf(42), result, "Integer 42 should become BigDecimal 42");
    }

    @Test
    void convertFromLong() {
        Long source = 123456789L;
        BigDecimal result = Converter.convertToBigDecimal(source);
        assertEquals(BigDecimal.valueOf(123456789L), result);
    }

    @Test
    void convertFromDouble() {
        Double source = 3.14159;
        BigDecimal result = Converter.convertToBigDecimal(source);
        assertEquals(BigDecimal.valueOf(3.14159), result);
    }

    @Test
    void convertFromString() {
        String source = "99.99";
        BigDecimal result = Converter.convertToBigDecimal(source);
        assertEquals(new BigDecimal("99.99"), result);
    }

    @Test
    void convertFromBigDecimal() {
        BigDecimal source = new BigDecimal("12345.6789");
        BigDecimal result = Converter.convertToBigDecimal(source);
        assertSame(source, result, "If the source is already a BigDecimal, the same instance should be returned");
    }

    @Test
    void convertFromBigInteger() {
        BigInteger source = new BigInteger("9876543210");
        BigDecimal result = Converter.convertToBigDecimal(source);
        assertEquals(new BigDecimal(source), result);
    }

    @Test
    void convertFromDate() {
        Date source = new Date(0L);
        BigDecimal result = Converter.convertToBigDecimal(source);
        assertEquals(BigDecimal.valueOf(0L), result);
    }

    @Test
    void convertFromLocalDate() {
        LocalDate source = LocalDate.of(1970, 1, 2);
        BigDecimal result = Converter.convertToBigDecimal(source);
        assertEquals(BigDecimal.valueOf(1), result);
    }

    @Test
    void convertFromLocalDateTime() {
        LocalDateTime source = LocalDateTime.of(1970, 1, 1, 0, 0, 1);
        BigDecimal result = Converter.convertToBigDecimal(source);
        assertEquals(BigDecimal.valueOf(1), result);
    }

    @Test
    void convertFromZonedDateTime() {
        ZonedDateTime source = ZonedDateTime.parse("1970-01-01T00:00:02Z");
        BigDecimal result = Converter.convertToBigDecimal(source);
        assertEquals(BigDecimal.valueOf(2), result);
    }

    @Test
    void convertFromCalendar() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(5_000L);
        BigDecimal result = Converter.convertToBigDecimal(cal);
        assertEquals(BigDecimal.valueOf(5_000L), result);
    }

    @Test
    void convertFromNullReturnsNull() {
        assertNull(Converter.convertToBigDecimal(null), "convertToBigDecimal(null) must return null according to the API contract");
    }

    @Test
    void convertFromUnsupportedTypeThrows() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToBigDecimal(unsupported),
                "Conversion from an unsupported type should throw IllegalArgumentException");
    }

    /**
     * Null input – should return {@code null}.
     */
    @ParameterizedTest(name = "{index}: convertToBigDecimal(null) → null")
    @MethodSource("nullInputProvider")
    void convertToBigDecimal_NullInput(Object input, Object expected) {
        assertNull(Converter.convertToBigDecimal(input), "Conversion of null must yield null");
    }

    /**
     * Numeric primitive / wrapper inputs – expect a matching {@link BigDecimal}.
     */
    @ParameterizedTest(name = "{index}: {0} → {1}")
    @MethodSource("numericInputProvider")
    void convertToBigDecimal_NumericInputs(Object input, BigDecimal expected) {
        BigDecimal result = Converter.convertToBigDecimal(input);
        assertNotNull(result, "Result must not be null for a valid numeric source");
        assertEquals(0, expected.compareTo(result), () -> "Expected " + expected + " but got " + result);
    }

    /**
     * {@link BigInteger} input – should be converted preserving the exact value.
     */
    @ParameterizedTest(name = "{index}: BigInteger {0} → {1}")
    @MethodSource("bigIntegerInputProvider")
    void convertToBigDecimal_BigIntegerInput(BigInteger input, BigDecimal expected) {
        BigDecimal result = Converter.convertToBigDecimal(input);
        assertEquals(0, expected.compareTo(result), () -> "Expected " + expected + " but got " + result);
    }

    /**
     * String inputs – numeric strings are parsed, whitespace is trimmed, invalid strings throw.
     */
    @ParameterizedTest(name = "{index}: \"{0}\" → {1}")
    @MethodSource("stringInputProvider")
    void convertToBigDecimal_StringInputs(String input, Object expected) {
        if (expected instanceof Class) {
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expected;
            assertThrows(ex, () -> Converter.convertToBigDecimal(input),
                    () -> "Converting \"" + input + "\" should throw " + ex.getSimpleName());
        } else {
            BigDecimal expectedBd = (BigDecimal) expected;
            BigDecimal result = Converter.convertToBigDecimal(input);
            assertEquals(0, expectedBd.compareTo(result), () -> "Expected " + expectedBd + " but got " + result);
        }
    }

    /**
     * Unsupported source types – the library is expected to throw IllegalArgumentException.
     */
    @ParameterizedTest(name = "{index}: {0} (type {1}) → IllegalArgumentException")
    @MethodSource("unsupportedInputProvider")
    void convertToBigDecimal_UnsupportedTypes(Object input, Class<?> type) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToBigDecimal(input),
                () -> "Conversion from " + type.getSimpleName() + " should fail with IllegalArgumentException");
    }
}