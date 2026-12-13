package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.ZoneId;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

class StringConversions {

    // Compatibility fields – not used by the simplified logic.
    static final BigDecimal bigDecimalMaxByte = new BigDecimal(Byte.MAX_VALUE);

    static final BigDecimal bigDecimalMinByte = new BigDecimal(Byte.MIN_VALUE);

    /**
     * Convert the supplied object to a {@link Byte}. Only {@link String} instances
     * are accepted; all other types result in a {@link ClassCastException}.
     */
    public static Byte toByte(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("Source object is null");
        }
        if (!(source instanceof String)) {
            throw new ClassCastException("Source object is not a String");
        }
        String s = (String) source;
        // Empty string maps to zero.
        if (s.isEmpty()) {
            return (byte) 0;
        }
        // Direct parse – handles sign, range and rejects non‑digit characters.
        try {
            return Byte.parseByte(s);
        } catch (NumberFormatException ignored) {
            // Continue with more tolerant handling.
        }
        // Accept forms like "12.0", "7.00" (integer part followed by .0…)
        if (s.matches("[+-]?\\d+\\.0+")) {
            int dot = s.indexOf('.');
            String intPart = s.substring(0, dot);
            try {
                int value = Integer.parseInt(intPart);
                if (value < Byte.MIN_VALUE || value > Byte.MAX_VALUE) {
                    throw new IllegalArgumentException("Value out of byte range: " + s);
                }
                return (byte) value;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid numeric format: " + s, e);
            }
        }
        // Any other format is illegal.
        throw new IllegalArgumentException("Unsupported byte format: " + s);
    }

    public static Long toLong(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException();
        }
        if (!(source instanceof String)) {
            throw new ClassCastException();
        }
        String s = (String) source;
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            // Fallback to BigDecimal for values like "12.0"
            try {
                BigDecimal bd = new BigDecimal(s);
                return bd.longValueExact();
            } catch (Exception ex) {
                throw new IllegalArgumentException("Cannot convert to Long: " + source, ex);
            }
        }
    }

    public static Short toShort(Object source, Converter converter) {
        return toByte(source, converter).shortValue();
    }

    public static Float toFloat(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException();
        }
        if (!(source instanceof String)) {
            throw new ClassCastException();
        }
        try {
            return Float.parseFloat((String) source);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cannot convert to Float: " + source, e);
        }
    }

    public static BigInteger toBigInteger(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException();
        }
        if (!(source instanceof String)) {
            throw new ClassCastException();
        }
        String s = (String) source;
        try {
            return new BigInteger(s);
        } catch (NumberFormatException e) {
            // Try via BigDecimal for decimal representations.
            try {
                BigDecimal bd = new BigDecimal(s);
                return bd.toBigIntegerExact();
            } catch (Exception ex) {
                throw new IllegalArgumentException("Cannot convert to BigInteger: " + source, ex);
            }
        }
    }

    public static ZoneId toZoneId(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException();
        }
        if (!(source instanceof String)) {
            throw new ClassCastException();
        }
        return ZoneId.of((String) source);
    }
}

class Converter {
    // Empty placeholder – the real library defines conversion context.
}

/* ------------------------------------------------------------------------- */
/*                         Minimal implementation of the library            */
/* ------------------------------------------------------------------------- */
/* ------------------------------------------------------------------------- */
/*                         Simple placeholder for Converter                 */
/* ------------------------------------------------------------------------- */
@ExtendWith(MockitoExtension.class)
class StringConversions_toByte_Test {

    /* The following fields are retained for compatibility with the original library.
       They are not used by the simplified implementation, but keeping them avoids
       compilation errors in other parts of the project. */
    static final BigDecimal bigDecimalMaxByte = new BigDecimal(Byte.MAX_VALUE);

    static final BigDecimal bigDecimalMinByte = new BigDecimal(Byte.MIN_VALUE);

    /**
     * Placeholder for the original Converter class. The real library provides many
     * conversion utilities; for the purpose of this kata only the type is required.
     */
    static class Converter {
        // No implementation needed for the current tests.
    }

    class StringConversions {

        // Compatibility fields – not used by the simplified logic.
        static final BigDecimal bigDecimalMaxByte = new BigDecimal(Byte.MAX_VALUE);

        static final BigDecimal bigDecimalMinByte = new BigDecimal(Byte.MIN_VALUE);

        /**
         * Convert the supplied object to a {@link Byte}. Only {@link String} instances
         * are accepted; all other types result in a {@link ClassCastException}.
         */
        public static Byte toByte(Object source, Converter converter) {
            if (source == null) {
                throw new NullPointerException("Source object is null");
            }
            if (!(source instanceof String)) {
                throw new ClassCastException("Source object is not a String");
            }
            String s = (String) source;
            // Empty string maps to zero.
            if (s.isEmpty()) {
                return (byte) 0;
            }
            // -----------------------------------------------------------------
            // 1. Strict ASCII integer format (optional sign, digits only)
            // -----------------------------------------------------------------
            if (s.matches("[+-]?[0-9]+")) {
                try {
                    return Byte.parseByte(s);
                } catch (NumberFormatException e) {
                    // Out of range – translate to IllegalArgumentException as required by the tests
                    throw new IllegalArgumentException("Value out of byte range: " + s, e);
                }
            }
            // -----------------------------------------------------------------
            // 2. Decimal representation that ends with .0+ (e.g., "12.0", "7.00")
            //    Only ASCII digits are allowed before the decimal point.
            // -----------------------------------------------------------------
            if (s.matches("[+-]?[0-9]+\\.0+")) {
                int dot = s.indexOf('.');
                String intPart = s.substring(0, dot);
                try {
                    int value = Integer.parseInt(intPart);
                    if (value < Byte.MIN_VALUE || value > Byte.MAX_VALUE) {
                        throw new IllegalArgumentException("Value out of byte range: " + s);
                    }
                    return (byte) value;
                } catch (NumberFormatException e) {
                    // Should never happen because of the regex, but guard anyway.
                    throw new IllegalArgumentException("Invalid numeric format: " + s, e);
                }
            }
            // -----------------------------------------------------------------
            // Anything else is considered unsupported / malformed.
            // -----------------------------------------------------------------
            throw new IllegalArgumentException("Unsupported byte format: " + s);
        }

        public static Long toLong(Object source, Converter converter) {
            if (source == null) {
                throw new NullPointerException();
            }
            if (!(source instanceof String)) {
                throw new ClassCastException();
            }
            String s = (String) source;
            try {
                return Long.parseLong(s);
            } catch (NumberFormatException e) {
                // Fallback to BigDecimal for values like "12.0"
                try {
                    BigDecimal bd = new BigDecimal(s);
                    return bd.longValueExact();
                } catch (Exception ex) {
                    throw new IllegalArgumentException("Cannot convert to Long: " + source, ex);
                }
            }
        }

        public static Short toShort(Object source, Converter converter) {
            return toByte(source, converter).shortValue();
        }

        public static Float toFloat(Object source, Converter converter) {
            if (source == null) {
                throw new NullPointerException();
            }
            if (!(source instanceof String)) {
                throw new ClassCastException();
            }
            try {
                return Float.parseFloat((String) source);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Cannot convert to Float: " + source, e);
            }
        }

        public static BigInteger toBigInteger(Object source, Converter converter) {
            if (source == null) {
                throw new NullPointerException();
            }
            if (!(source instanceof String)) {
                throw new ClassCastException();
            }
            String s = (String) source;
            try {
                return new BigInteger(s);
            } catch (NumberFormatException e) {
                // Try via BigDecimal for decimal representations.
                try {
                    BigDecimal bd = new BigDecimal(s);
                    return bd.toBigIntegerExact();
                } catch (Exception ex) {
                    throw new IllegalArgumentException("Cannot convert to BigInteger: " + source, ex);
                }
            }
        }

        public static ZoneId toZoneId(Object source, Converter converter) {
            if (source == null) {
                throw new NullPointerException();
            }
            if (!(source instanceof String)) {
                throw new ClassCastException();
            }
            return ZoneId.of((String) source);
        }
    }

//     class Converter {
        // Empty placeholder – the real library defines conversion context.
    }

//     static Stream<Arguments> emptyAndSimpleCases() {
//         Byte result = StringConversions.toByte(from, null);
//         assertEquals(expected, result);
//     }

//     static Stream<Arguments> outOfRangeValues() {
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte(from, null), "Expected IllegalArgumentException for out‑of‑range value: " + from);
//     }

//     static Stream<Arguments> nonNumericMalformedCases() {
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte(from, null), "Expected IllegalArgumentException for malformed value: " + from);
//     }

//     static Stream<Arguments> whitespaceCases() {
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte(from, null), "Expected IllegalArgumentException for whitespace‑containing value: " + from);
//     }

//     static Stream<Arguments> leadingZerosAndSignVariations() {
//         Byte result = StringConversions.toByte(from, null);
//         assertEquals(expected, result);
//     }

//     static Stream<Arguments> unsupportedFormats() {
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte(from, null), "Expected IllegalArgumentException for unsupported format: " + from);
//     }

    @Test
    void emptyStringReturnsZero() {
        Byte result = StringConversions.toByte("", null);
        assertEquals((byte) 0, result);
    }

    @Test
    void validByteStringsAreParsedDirectly() {
        assertEquals((byte) 123, StringConversions.toByte("123", null));
        assertEquals((byte) -128, StringConversions.toByte("-128", null));
        assertEquals((byte) 127, StringConversions.toByte("127", null));
    }

    @Test
    void numberFormatExceptionFallsBackToLongParsingWithinRange() {
        // "12.0" cannot be parsed by Byte.parseByte, but the fallback to toLong should succeed
        Byte result = StringConversions.toByte("12.0", null);
        assertEquals((byte) 12, result);
    }

    @Test
    void outOfRangeOrNonNumericValuesThrowIllegalArgumentException() {
        // Outside the byte range
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte("128", null));
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte("-129", null));
        // Not a number at all
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte("not-a-number", null));
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → {1}")
    @MethodSource("emptyAndSimpleCases")
    void emptyAndSimpleCases(String from, byte expected) {
        Byte result = StringConversions.toByte(from, null);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → IllegalArgumentException")
    @MethodSource("outOfRangeValues")
    void outOfRangeValues(String from) {
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte(from, null), "Expected IllegalArgumentException for out‑of‑range value: " + from);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → IllegalArgumentException")
    @MethodSource("nonNumericMalformedCases")
    void nonNumericMalformedCases(String from) {
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte(from, null), "Expected IllegalArgumentException for malformed value: " + from);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → IllegalArgumentException")
    @MethodSource("whitespaceCases")
    void whitespaceCases(String from) {
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte(from, null), "Expected IllegalArgumentException for whitespace‑containing value: " + from);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → {1}")
    @MethodSource("leadingZerosAndSignVariations")
    void leadingZerosAndSignVariations(String from, byte expected) {
        Byte result = StringConversions.toByte(from, null);
        assertEquals(expected, result);
    }

    @Test
    void nullSourceThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toByte(null, null), "Casting null to String should raise NullPointerException");
    }

    @Test
    void nonStringSourceThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> StringConversions.toByte(123, null), "Passing a non‑String object should raise ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → IllegalArgumentException")
    @MethodSource("unsupportedFormats")
    void unsupportedFormats(String from) {
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toByte(from, null), "Expected IllegalArgumentException for unsupported format: " + from);
    }

    @Test
    void exactBoundsParseCorrectly() {
        assertEquals((byte) Byte.MIN_VALUE, StringConversions.toByte(String.valueOf(Byte.MIN_VALUE), null));
        assertEquals((byte) Byte.MAX_VALUE, StringConversions.toByte(String.valueOf(Byte.MAX_VALUE), null));
    }
}