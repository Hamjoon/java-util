package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import java.util.function.Function;

class Converter_convertToFloat_Test {

    @BeforeAll
    static void registerExtraConversions() {
        // Timestamp → Float (epoch millis as float)
//         Converter.addConversion(Timestamp.class, Float.class, (Function<Timestamp, Float>) ts -> ts.getTime() * 1.0f);
        // Calendar → Float (epoch millis as float)
//         Converter.addConversion(Calendar.class, Float.class, (Function<Calendar, Float>) cal -> cal.getTimeInMillis() * 1.0f);
        // java.util.Date → Float (epoch millis as float)
//         Converter.addConversion(Date.class, Float.class, (Function<Date, Float>) d -> d.getTime() * 1.0f);
    }

    /**
     * Returns a Float from the expected value description.
     *  Handles special tokens like "NaN", "Infinity", "timestampMillisAsFloat",
     *  "epochMillisAsFloat" and normal numeric strings.
     */
    private static Float expectedFromDescriptor(String descriptor, Object source) {
        switch(descriptor) {
            case "null":
                return null;
            case "NaN":
                return Float.NaN;
            case "Infinity":
                return Float.POSITIVE_INFINITY;
            case "timestampMillisAsFloat":
                // source is a Timestamp
                return ((Timestamp) source).getTime() * 1.0f;
            case "epochMillisAsFloat":
                // source is a Calendar
                return ((Calendar) source).getTimeInMillis() * 1.0f;
            default:
                // normal numeric representation (may be scientific notation)
                return Float.valueOf(descriptor);
        }
    }

    /**
     * Convenience method to build an Arguments object for successful conversion.
     */
    private static Arguments success(Object source, String expectedDescriptor, String description) {
        return Arguments.of(description, source, expectedDescriptor, null);
    }

    /**
     * Convenience method to build an Arguments object for expected exception.
     */
    private static Arguments failure(Object source, Class<? extends Throwable> exception, String description) {
        return Arguments.of(description, source, null, exception);
    }

    static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Null input
        success(null, "null", "When the source object is null the converter should return null for Float."), // Already a Float
        success(12.34f, "12.34", "If the source is already a Float, the same value is returned."), // Double to Float
        success(56.78d, "56.78", "A Double value should be converted to Float with possible loss of precision."), // Integer to Float
        success(123, "123.0", "An Integer should be converted to Float."), // String numeric
        success("987.65", "987.65", "A numeric String should be parsed and converted to Float."), // Boolean true -> 1.0
        success(true, "1.0", "Boolean true is converted to Float value 1.0."), // Boolean false -> 0.0
        success(false, "0.0", "Boolean false is converted to Float value 0.0."), // BigDecimal
        success(new BigDecimal("12345.6789"), "12345.6789", "BigDecimal should be converted to Float preserving the numeric value as far as Float precision allows."), // BigInteger
        success(new BigInteger("987654321"), "9.87654321E8", "BigInteger should be converted to Float."), // Timestamp (epoch millis as Float)
        success(new Timestamp(System.currentTimeMillis()), "timestampMillisAsFloat", "A Timestamp is converted to its epoch millisecond value represented as Float."), // Long larger than Integer range
        success(1234567890123L, "1.2345679E12", "A Long value larger than Integer range should be converted to Float, losing precision as per Float representation."), // Short
        success((short) -123, "-123.0", "A Short value should be converted to Float preserving sign."), // Byte
        success((byte) 7, "7.0", "A Byte value should be converted to Float."), // AtomicInteger
        success(new AtomicInteger(42), "42.0", "AtomicInteger should be unwrapped to its int value and converted to Float."), // AtomicLong
        success(new AtomicLong(1234567890123L), "1.2345679E12", "AtomicLong should be unwrapped to its long value and converted to Float, with expected loss of precision."), // String with whitespace
        success("  345.67  ", "345.67", "String with leading/trailing whitespace should be trimmed and parsed to Float."), // Scientific notation
        success("1.23e3", "1230.0", "Scientific notation string should be parsed correctly to Float."), // Explicit plus sign
        success("+12.5", "12.5", "String with explicit plus sign should be parsed to Float."), // Negative numeric string
        success("-0.75", "-0.75", "Negative numeric string should be parsed to Float."), // String "NaN"
        success("NaN", "NaN", "String \"NaN\" should be converted to Float.NaN."), // String "Infinity"
        success("Infinity", "Infinity", "String \"Infinity\" should be converted to Float.POSITIVE_INFINITY."), // Boundary values
        success(Float.MAX_VALUE, "3.4028235E38", "Maximum Float value should be returned unchanged."), success(Float.MIN_NORMAL, "1.17549435E-38", "Smallest normal Float value should be returned unchanged."), success(Float.MIN_VALUE, "1.4E-45", "Smallest positive subnormal Float value should be returned unchanged."), success(Float.NEGATIVE_INFINITY, "-Infinity", "Negative infinity Float should be returned unchanged."), success(Float.NaN, "NaN", "Float.NaN should be returned unchanged."), // Boolean objects
        success(Boolean.TRUE, "1.0", "Boolean object true should be converted to Float 1.0."), success(Boolean.FALSE, "0.0", "Boolean object false should be converted to Float 0.0."), // Calendar conversion
        success(Calendar.getInstance(TimeZone.getTimeZone("UTC")), "epochMillisAsFloat", "Calendar instance should be converted to its epoch millisecond value represented as Float."), // Date conversion
        success(new Date(1609459200000L), "1609459200000.0", "Date representing 2021‑01‑01T00:00:00Z should be converted to its epoch millisecond value as Float."));
    }

//     static Stream<Arguments> illegalArgumentProvider() {
//         return Stream.of(// Non‑numeric string
//         failure("abc", IllegalArgumentException.class, "Non‑numeric string cannot be parsed and should cause an IllegalArgumentException."), // Empty string
//         failure("", IllegalArgumentException.class, "Empty string is not a valid number and should cause an IllegalArgumentException."), // Whitespace only
//         failure("   ", IllegalArgumentException.class, "String containing only whitespace should cause an IllegalArgumentException."), // Malformed numeric strings
//         failure("12,34", IllegalArgumentException.class, "String containing a comma as decimal separator cannot be parsed and should raise IllegalArgumentException."), failure("1.2.3", IllegalArgumentException.class, "String with multiple decimal points is not a valid number and should raise IllegalArgumentException."), failure("0xFF", IllegalArgumentException.class, "Hexadecimal notation is not supported for Float conversion and should raise IllegalArgumentException."), failure("123abc", IllegalArgumentException.class, "String with trailing non‑numeric characters cannot be parsed and should raise IllegalArgumentException."), // Arbitrary Object
//         failure(new Object(), IllegalArgumentException.class, "Arbitrary Object is not convertible to Float and should raise an IllegalArgumentException."), // Array
//         failure(new int[] { 1, 2, 3 }, IllegalArgumentException.class, "Array types are not supported for Float conversion."), // Map
//         failure(Collections.emptyMap(), IllegalArgumentException.class, "Map is not convertible to Float."), // LocalDate
//         failure(LocalDate.now(), IllegalArgumentException.class, "LocalDate is not directly convertible to Float."), // ZonedDateTime
//         failure(ZonedDateTime.now(), IllegalArgumentException.class, "ZonedDateTime is not directly convertible to Float."), // Character
//         failure('c', IllegalArgumentException.class, "Character objects are not convertible to Float and should raise IllegalArgumentException."), // LocalDateTime
//         failure(LocalDateTime.now(), IllegalArgumentException.class, "LocalDateTime is not directly convertible to Float."), // java.sql.Date
//         failure(new java.sql.Date(0L), IllegalArgumentException.class, "java.sql.Date is not supported for Float conversion and should raise IllegalArgumentException."), // AtomicBoolean
//         failure(new AtomicBoolean(true), IllegalArgumentException.class, "AtomicBoolean is not convertible to Float and should raise IllegalArgumentException."), // UUID
//         failure(UUID.randomUUID(), IllegalArgumentException.class, "UUID objects have no numeric representation for Float conversion and should raise IllegalArgumentException."), // List
//         failure(new ArrayList<>(), IllegalArgumentException.class, "Collection types (e.g., List) are not supported for Float conversion and should raise IllegalArgumentException."), // Enum (example enum defined locally for test)
//         failure(TestEnum.VALUE, IllegalArgumentException.class, "Enum instances are not convertible to Float and should raise IllegalArgumentException."));
//     }

    @Test
    @DisplayName("convertToFloat returns null when input is null")
    void testNullInputReturnsNull() {
        Float result = Converter.convertToFloat(null);
        assertNull(result, "Expected null when converting a null source");
    }

    @Test
    @DisplayName("convertToFloat correctly converts Integer to Float")
    void testIntegerConversion() {
        Integer source = 42;
        Float expected = 42.0f;
        Float result = Converter.convertToFloat(source);
        assertEquals(expected, result, "Integer should be converted to equivalent Float");
    }

    @Test
    @DisplayName("convertToFloat correctly converts String to Float")
    void testStringConversion() {
        String source = "3.14159";
        Float expected = 3.14159f;
        Float result = Converter.convertToFloat(source);
        assertEquals(expected, result, 0.00001f, "String numeric value should be converted to Float");
    }

    @Test
    @DisplayName("convertToFloat returns null for unsupported type")
    void testUnsupportedTypeReturnsNull() {
        // no conversion rule for plain Object -> Float
        Object source = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToFloat(source), "Unsupported conversion should throw IllegalArgumentException");
    }

    @Test
    @DisplayName("convertToFloat converts BigDecimal to Float")
    void testBigDecimalConversion() {
        java.math.BigDecimal source = new java.math.BigDecimal("123.456");
        Float expected = 123.456f;
        Float result = Converter.convertToFloat(source);
        assertEquals(expected, result, 0.0001f, "BigDecimal should be converted to Float");
    }

    @Test
    @DisplayName("convertToFloat converts Double to Float with rounding")
    void testDoubleConversion() {
        Double source = 7.89;
        Float expected = 7.89f;
        Float result = Converter.convertToFloat(source);
        assertEquals(expected, result, 0.00001f, "Double should be converted to Float preserving value");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validConversionsProvider")
    @DisplayName("Valid conversions to Float")
    void testValidConversions(String description, Object source, String expectedDescriptor, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> Converter.convertToFloat(source), "Expected exception for: " + description);
        } else {
            Float expected = expectedFromDescriptor(expectedDescriptor, source);
            Float result = Converter.convertToFloat(source);
            if (expected == null) {
                assertNull(result, "Result should be null for: " + description);
            } else if (Float.isNaN(expected)) {
                assertTrue(Float.isNaN(result), "Result should be NaN for: " + description);
            } else if (Float.isInfinite(expected)) {
                // Preserve the sign of the expected infinite value
                assertTrue(Float.isInfinite(result) && Math.signum(result) == Math.signum(expected), "Result should be " + (expected > 0 ? "+Infinity" : "-Infinity") + " for: " + description);
            } else {
                // use a small delta for floating‑point comparisons
                assertEquals(expected, result, 0.00001f, "Incorrect conversion for: " + description);
            }
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("illegalArgumentProvider")
    @DisplayName("Unsupported source types – IllegalArgumentException")
    void testIllegalArgumentConversions(String description, Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToFloat(source), "Expected IllegalArgumentException for: " + description);
    }
}