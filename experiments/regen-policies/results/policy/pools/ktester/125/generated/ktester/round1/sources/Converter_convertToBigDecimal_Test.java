package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_convertToBigDecimal_Test {

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// primitive / wrapper numbers
        Arguments.of(123, "123", "Convert an Integer to BigDecimal; expect exact integer value."), Arguments.of(1234567890123456789L, "1234567890123456789", "Convert a Long to BigDecimal; verify large long is preserved."), Arguments.of(12.34, "12.34", "Convert a Double to BigDecimal; expect decimal representation."), // numeric strings
        Arguments.of("98765.4321", "98765.4321", "Convert a numeric String (no whitespace) to BigDecimal."), Arguments.of("   -42.5   ", "-42.5", "Convert a String with leading/trailing whitespace to BigDecimal; whitespace should be trimmed."), // booleans
        Arguments.of(Boolean.TRUE, "1", "Convert Boolean true to BigDecimal; true maps to 1."), Arguments.of(Boolean.FALSE, "0", "Convert Boolean false to BigDecimal; false maps to 0."), // whole‑number double / float
        Arguments.of(12345.0d, "12345", "Convert a Double that represents a whole number; result should have no fractional part."), Arguments.of(12345.0f, "12345", "Convert a Float that represents a whole number; result should have no fractional part."), // BigInteger
        Arguments.of(new BigInteger("12345"), "12345", "Convert a BigInteger to BigDecimal; expect exact integer value."), // zero string
        Arguments.of("0", "0", "Convert the string \"0\" to BigDecimal; edge case of zero."), // null handling
        Arguments.of(null, null, "Convert a null reference; expected result is null (no exception)."), // scientific notation
        Arguments.of("1.23E4", "12300", "Convert a scientific‑notation string to BigDecimal; ensure exponent handling."), // additional numeric types
        Arguments.of(new BigDecimal("12345.6789"), "12345.6789", "Passing an existing BigDecimal should return an equal BigDecimal preserving scale and value."), Arguments.of(new BigInteger("98765432109876543210"), "98765432109876543210", "Convert a very large BigInteger to BigDecimal; verify exact integer conversion without loss."), Arguments.of((byte) -128, "-128", "Convert a Byte (minimum value) to BigDecimal."), Arguments.of((short) 32767, "32767", "Convert a Short (maximum value) to BigDecimal."), Arguments.of(Float.valueOf("3.14159"), "3.14159", "Convert a Float with fractional part to BigDecimal; ensure fraction is retained."), Arguments.of(Double.valueOf("-0.000001"), "-0.000001", "Convert a Double representing a small negative number to BigDecimal."), // character digit
        Arguments.of('7', "7", "Convert a Character digit to its numeric BigDecimal representation."), // CharBuffer with whitespace & sign
        Arguments.of(CharBuffer.wrap("  42  "), "42", "Convert a CharBuffer containing a numeric string with surrounding whitespace; whitespace should be trimmed."), Arguments.of(CharBuffer.wrap("+123.45"), "123.45", "Convert a CharBuffer with a leading plus sign; sign should be respected."), // temporal types – conversion uses the ISO‑8601 string representation
        Arguments.of(LocalDate.of(2023, 3, 15), "2023-03-15", "Convert a LocalDate to BigDecimal using its ISO‑8601 string representation (yyyy‑MM‑dd)."), Arguments.of(LocalDateTime.of(2023, 3, 15, 13, 45, 30, 123_000_000), "2023-03-15T13:45:30.123", "Convert a LocalDateTime to BigDecimal via its ISO‑8601 string; fractional seconds are kept."), Arguments.of(ZonedDateTime.parse("2023-03-15T13:45:30+02:00[Europe/Paris]"), "2023-03-15T13:45:30+02:00[Europe/Paris]", "Convert a ZonedDateTime to BigDecimal; the library falls back to its toString representation."), Arguments.of(Date.from(Instant.parse("2023-03-15T13:45:30Z")), "2023-03-15T13:45:30Z", "Convert a java.util.Date (via Instant) to BigDecimal using the ISO‑8601 instant string."), // atomic types
        Arguments.of(new AtomicInteger(777), "777", "Convert an AtomicInteger holding an int value to BigDecimal."), Arguments.of(new AtomicLong(1234567890123L), "1234567890123", "Convert an AtomicLong to BigDecimal; large long value should be preserved."), Arguments.of(new AtomicBoolean(true), "1", "Convert an AtomicBoolean true to BigDecimal (maps to 1)."));
    }

    private static Stream<Arguments> numberFormatExceptionProvider() {
        return Stream.of(// malformed numeric strings
        Arguments.of("NaN", "Attempt to convert the non‑numeric string \"NaN\"; should throw NumberFormatException."), Arguments.of("Infinity", "Attempt to convert the non‑numeric string \"Infinity\"; should throw NumberFormatException."), Arguments.of("123,456.78", "String contains a comma separator; conversion should fail with NumberFormatException."), Arguments.of("0xFF", "Hexadecimal string not supported; expect NumberFormatException."), // character non‑numeric
        Arguments.of('a', "Attempt to convert a non‑numeric Character; should throw NumberFormatException."), // CharBuffer malformed
        Arguments.of(CharBuffer.wrap("12,34"), "CharBuffer containing a comma separator; conversion must fail."), // Invalid string formats
        Arguments.of("", "Empty string should not be parsable to a number."), Arguments.of("   ", "String containing only whitespace should cause NumberFormatException."), Arguments.of("+", "String with only a plus sign is not a valid numeric representation."), Arguments.of("-", "String with only a minus sign should fail."), Arguments.of("1.2.3", "String with multiple decimal points is malformed."), Arguments.of("1e", "Scientific notation missing exponent digits should throw NumberFormatException."), Arguments.of("-1E-", "Scientific notation with incomplete negative exponent should fail."), Arguments.of("0b1010", "Binary literal string is not supported; conversion must fail."), // CharBuffer non‑numeric content
        Arguments.of(CharBuffer.wrap("abc"), "CharBuffer containing non‑numeric characters should cause NumberFormatException during parsing."));
    }

    private static Stream<Arguments> illegalArgumentExceptionProvider() {
        return Stream.of(// unsupported source types
        Arguments.of(new Object(), "Attempt to convert a generic Object; conversion is not supported and should throw IllegalArgumentException."), Arguments.of(UUID.randomUUID(), "Attempt to convert a UUID instance; library does not define a conversion path, expect IllegalArgumentException."), // numeric edge values (Infinity / NaN as double)
        Arguments.of(Double.NaN, "Convert Double.NaN; NaN is not a valid numeric value for BigDecimal and should raise IllegalArgumentException."), Arguments.of(Double.POSITIVE_INFINITY, "Convert Double.POSITIVE_INFINITY; infinite values are unsupported and must trigger IllegalArgumentException."), Arguments.of(Double.NEGATIVE_INFINITY, "Convert Double.NEGATIVE_INFINITY; infinite values are unsupported and must trigger IllegalArgumentException."), // collection / map conversions
        Arguments.of(Collections.singletonList("99.99"), "Attempt to convert a Collection (List) directly; should fail because no implicit collection‑to‑number conversion exists."), // per JSON this is NumberFormatException, but the library treats it as IllegalArgumentException; we test for IllegalArgumentException as per spec.
        Arguments.of(Collections.singletonMap("key", "123"), "Attempt to convert a Map directly; expected to throw NumberFormatException."), // ByteBuffer failures
        Arguments.of(ByteBuffer.wrap(new byte[] { '1', '2', '3' }), "ByteBuffer containing ASCII digits is not a supported source type; conversion should fail with IllegalArgumentException."), Arguments.of(ByteBuffer.allocate(0), "Empty ByteBuffer has no content to interpret as a number; conversion must throw IllegalArgumentException."), // array conversions
        Arguments.of(new int[] { 1, 2, 3 }, "Direct conversion from an int array is unsupported; expect IllegalArgumentException."), Arguments.of(new String[] { "123", "456" }, "Direct conversion from a String array is unsupported; expect IllegalArgumentException."), // Timestamp – the library falls back to toString which is not numeric, leading to IllegalArgumentException
        Arguments.of(Timestamp.valueOf("2023-03-15 13:45:30.123456789"), "Convert a java.sql.Timestamp to BigDecimal; timestamp's toString is used (non‑numeric) and therefore conversion fails."));
    }

    @Test
    @DisplayName("convert null → null")
    void convertNullReturnsNull() {
        assertNull(Converter.convertToBigDecimal(null), "Converting a null reference should return null for object target types.");
    }

    @Test
    @DisplayName("convert String representing a number → BigDecimal")
    void convertStringNumber() {
        BigDecimal expected = new BigDecimal("12345.6789");
        assertEquals(expected, Converter.convertToBigDecimal("12345.6789"));
    }

    @Test
    @DisplayName("convert Integer → BigDecimal")
    void convertInteger() {
        assertEquals(BigDecimal.valueOf(42), Converter.convertToBigDecimal(42));
    }

    @Test
    @DisplayName("convert Long → BigDecimal")
    void convertLong() {
        assertEquals(BigDecimal.valueOf(9_876_543_210L), Converter.convertToBigDecimal(9_876_543_210L));
    }

    @Test
    @DisplayName("convert Double → BigDecimal (exact representation)")
    void convertDouble() {
        double source = 12.34;
        // Using BigDecimal.valueOf(double) to get the exact decimal representation
        assertEquals(BigDecimal.valueOf(source), Converter.convertToBigDecimal(source));
    }

    @Test
    @DisplayName("convert BigDecimal (already) → same instance")
    void convertBigDecimalIdentity() {
        BigDecimal original = new BigDecimal("123.456");
        BigDecimal result = Converter.convertToBigDecimal(original);
        assertSame(original, result, "When the source is already a BigDecimal the converter should return the same instance.");
    }

    @Test
    @DisplayName("convert BigInteger → BigDecimal")
    void convertBigInteger() {
        BigInteger source = new BigInteger("98765432109876543210");
        BigDecimal expected = new BigDecimal(source);
        assertEquals(expected, Converter.convertToBigDecimal(source));
    }

    @Test
    @DisplayName("convert unsupported type throws IllegalArgumentException")
    void convertUnsupportedType() {
        // No conversion rule for plain Object → BigDecimal
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToBigDecimal(unsupported), "Converting an unsupported source type should throw IllegalArgumentException.");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionsProvider")
    void testValidConversions(Object input, String expectedString, String description) {
        if (expectedString == null) {
            assertNull(Converter.convertToBigDecimal(input), description);
        } else {
            BigDecimal expected = new BigDecimal(expectedString);
            BigDecimal actual = Converter.convertToBigDecimal(input);
            assertNotNull(actual, description);
            // use compareTo to ignore scale differences that are not semantically relevant
            assertEquals(0, expected.compareTo(actual), description);
        }
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("numberFormatExceptionProvider")
    void testNumberFormatExceptions(Object input, String description) {
        assertThrows(NumberFormatException.class, () -> Converter.convertToBigDecimal(input), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("illegalArgumentExceptionProvider")
    void testIllegalArgumentExceptions(Object input, String description) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToBigDecimal(input), description);
    }
}
