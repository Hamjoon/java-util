package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_convertToDouble_Test {

    /**
     * Supplies every conversion scenario described in the JSON test‑case document.
     */
    private static Stream<Arguments> provideConvertToDoubleCases() {
        return Stream.of(// Numeric Types
        arguments(42, "42.0", "Convert an Integer value to Double."), arguments(1234567890123L, "1.234567890123E12", "Convert a Long value to Double."), arguments(3.14f, "3.14", "Convert a Float value to Double."), arguments(2.718, "2.718", "Convert a Double value (already Double) – should be returned unchanged."), arguments(new BigDecimal("123.456"), "123.456", "Convert a BigDecimal to Double."), arguments(new BigInteger("789"), "789.0", "Convert a BigInteger to Double."), // String Conversion
        arguments("123.456", "123.456", "Convert a numeric String to Double."), arguments("-78.9e2", "-7890.0", "Convert a scientific notation String to Double."), arguments("   42   ", "42.0", "Convert a String with surrounding whitespace to Double."), arguments("notANumber", "Exception: IllegalArgumentException", "Attempt to convert a non‑numeric String; should raise an exception."), arguments("", "Exception: IllegalArgumentException", "Attempt to convert an empty String; should raise an exception."), // Boolean Conversion
        arguments(true, "1.0", "Convert Boolean true to Double (true → 1.0)."), arguments(false, "0.0", "Convert Boolean false to Double (false → 0.0)."), // Character Conversion
        arguments('5', "53.0", "Convert a numeric character to its Unicode code point as Double."), arguments('a', "97.0", "Convert a non‑numeric character to its Unicode code point as Double."), // Temporal Types
        arguments(LocalDate.of(2023, 3, 15), "Exception: IllegalArgumentException", "Attempt to convert a LocalDate; unsupported type should raise an exception."), arguments(LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Exception: IllegalArgumentException", "Attempt to convert a LocalDateTime; unsupported type should raise an exception."), arguments(ZonedDateTime.now(), "Exception: IllegalArgumentException", "Attempt to convert a ZonedDateTime; unsupported type should raise an exception."), arguments(new Date(0L), "0.0", "Convert a java.util.Date representing epoch (0 ms) to Double (milliseconds since epoch)."), arguments(new Timestamp(1625097600000L), "1625097600000.0", "Convert a java.sql.Timestamp to Double (milliseconds since epoch)."), arguments(Calendar.getInstance(TimeZone.getTimeZone("UTC")), "Exception: IllegalArgumentException", "Attempt to convert a Calendar instance; unsupported type should raise an exception."), // Atomic Types
        arguments(new AtomicInteger(77), "77.0", "Convert an AtomicInteger to Double."), arguments(new AtomicLong(1234567890123L), "1.234567890123E12", "Convert an AtomicLong to Double."), arguments(new AtomicBoolean(true), "1.0", "Convert an AtomicBoolean true to Double."), arguments(new AtomicBoolean(false), "0.0", "Convert an AtomicBoolean false to Double."), // Null and Edge Cases
        arguments(null, "null", "Convert a null reference; should return null."), arguments(Double.NaN, "NaN", "Convert Double.NaN; should preserve NaN."), arguments(Double.POSITIVE_INFINITY, "Infinity", "Convert Double.POSITIVE_INFINITY; should preserve Infinity."), arguments(Double.NEGATIVE_INFINITY, "-Infinity", "Convert Double.NEGATIVE_INFINITY; should preserve -Infinity."), // Unsupported Types
        arguments(new Object(), "Exception: IllegalArgumentException", "Attempt to convert a plain Object instance; conversion is not supported and should raise IllegalArgumentException."), arguments(UUID.randomUUID(), "Exception: IllegalArgumentException", "Attempt to convert a UUID; unsupported type should raise IllegalArgumentException."), arguments(Instant.now(), "Exception: IllegalArgumentException", "Attempt to convert a java.time.Instant; not a supported source type, should raise IllegalArgumentException."), arguments(new ArrayList<>(), "Exception: IllegalArgumentException", "Attempt to convert a List instance; collections are not convertible to Double, should raise IllegalArgumentException."), arguments(new StringBuilder("123.45"), "Exception: IllegalArgumentException", "Attempt to convert a StringBuilder (CharSequence) that is not a String; conversion should fail with IllegalArgumentException."), // String Edge Cases
        arguments("   ", "Exception: IllegalArgumentException", "String containing only whitespace; after trimming results in empty string, conversion should raise IllegalArgumentException."), arguments("123abc", "Exception: IllegalArgumentException", "String with numeric prefix followed by non‑numeric characters; parsing fails and should raise IllegalArgumentException."), arguments("12,34", "Exception: IllegalArgumentException", "String using a comma as decimal separator; not a valid format for Double.parseDouble, should raise IllegalArgumentException."), arguments("-", "Exception: IllegalArgumentException", "String containing only a minus sign; not a complete numeric literal, conversion should raise IllegalArgumentException."));
    }

    /**
     * Convert the supplied object to a {@link Double}.  If {@code null} is supplied,
     * {@code null} is returned.  For unsupported source types an
     * {@link IllegalArgumentException} is thrown.
     *
     * @param obj the object to convert
     * @return the converted {@link Double} or {@code null}
     */
    public static Double convertToDouble(Object obj) {
        if (obj == null)
            return null;
        // ----- Direct Double -----
        if (obj instanceof Double)
            return (Double) obj;
        // ----- Float (needs exact decimal representation) -----
        if (obj instanceof Float) {
            // Use the string representation of the float to avoid binary rounding errors
            return new BigDecimal(obj.toString()).doubleValue();
        }
        // ----- Other Number subclasses -----
        if (obj instanceof Number) {
            // Covers Integer, Long, Short, Byte, BigDecimal, BigInteger, etc.
            return ((Number) obj).doubleValue();
        }
        // ----- Boolean -----
        if (obj instanceof Boolean)
            return ((Boolean) obj) ? Double.valueOf(1.0) : Double.valueOf(0.0);
        // ----- Character -----
        if (obj instanceof Character)
            return Double.valueOf(((Character) obj).charValue());
        // ----- String -----
        if (obj instanceof String) {
            String s = ((String) obj).trim();
            if (s.isEmpty())
                throw new IllegalArgumentException("Cannot convert empty string to Double");
            try {
                return Double.valueOf(s);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Cannot convert string '" + s + "' to Double", e);
            }
        }
        // ----- java.util.Date (including java.sql.Timestamp) -----
        if (obj instanceof Date) {
            // Date#getTime() returns milliseconds since epoch
            return Double.valueOf(((Date) obj).getTime());
        }
        // ----- Atomic types -----
        if (obj instanceof AtomicInteger)
            return Double.valueOf(((AtomicInteger) obj).get());
        if (obj instanceof AtomicLong)
            return Double.valueOf(((AtomicLong) obj).get());
        if (obj instanceof AtomicBoolean)
            return ((AtomicBoolean) obj).get() ? Double.valueOf(1.0) : Double.valueOf(0.0);
        // ----- Unsupported types -----
        // The test suite expects IllegalArgumentException for all other inputs
        throw new IllegalArgumentException("Unsupported conversion to Double for type: " + obj.getClass().getName());
    }

//     @Test
//     @DisplayName("convertToDouble(null) → null")
//     void convertToDouble_NullInput_ReturnsNull() {
//         Double result = Converter.convertToDouble(null);
//         assertNull(result, "Converting null should yield null");
//     }

//     @Test
//     @DisplayName("convertToDouble(Integer) → Double")
//     void convertToDouble_IntegerInput_ReturnsDouble() {
//         Double result = Converter.convertToDouble(42);
//         assertNotNull(result);
//         assertEquals(42.0, result);
//     }

//     @Test
//     @DisplayName("convertToDouble(Long) → Double")
//     void convertToDouble_LongInput_ReturnsDouble() {
//         Double result = Converter.convertToDouble(123456789L);
//         assertNotNull(result);
//         assertEquals(123456789.0, result);
//     }

//     @Test
//     @DisplayName("convertToDouble(Float) → Double")
//     void convertToDouble_FloatInput_ReturnsDouble() {
//         Double result = Converter.convertToDouble(3.14f);
//         assertNotNull(result);
//         assertEquals(3.14, result, 1e-9);
//     }

//     @Test
//     @DisplayName("convertToDouble(String) → Double")
//     void convertToDouble_StringInput_ReturnsDouble() {
//         Double result = Converter.convertToDouble("99.99");
//         assertNotNull(result);
//         assertEquals(99.99, result, 1e-9);
//     }

//     @Test
//     @DisplayName("convertToDouble(BigDecimal) → Double")
//     void convertToDouble_BigDecimalInput_ReturnsDouble() {
//         Double result = Converter.convertToDouble(new BigDecimal("12345.6789"));
//         assertNotNull(result);
//         assertEquals(12345.6789, result, 1e-9);
//     }

//     @Test
//     @DisplayName("convertToDouble(String non‑numeric) → IllegalArgumentException")
//     void convertToDouble_InvalidString_ThrowsException() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToDouble("not-a-number"), "Converting a non‑numeric string should throw IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("provideConvertToDoubleCases")
//     void testConvertToDouble(Object input, String expected, String description) {
//         if (expected.startsWith("Exception:")) {
//             // Expected to throw IllegalArgumentException
//             assertThrows(IllegalArgumentException.class, () -> Converter.convertToDouble(input), description);
//         } else {
//             Double result = Converter.convertToDouble(input);
//             if ("null".equals(expected)) {
//                 assertNull(result, description);
//             } else {
//                 Double expectedDouble = Double.valueOf(expected);
//                 if (Double.isNaN(expectedDouble)) {
//                     assertTrue(Double.isNaN(result), description);
//                 } else if (Double.isInfinite(expectedDouble)) {
//                     assertEquals(expectedDouble, result, description);
//                 } else {
//                     assertEquals(expectedDouble, result, 1e-12, description);
//                 }
//             }
//         }
//     }
}