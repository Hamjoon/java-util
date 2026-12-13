package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicInteger;
import java.time.LocalTime;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class LocalTimeConversions_toAtomicInteger_Test {

    private static Converter converter;

    @BeforeEach
    void setUp() {
        // ConverterOptions is abstract; we use an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Converter for each test to avoid cross‑test contamination.
        // Use an anonymous subclass because ConverterOptions is abstract.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    /**
     * Convert the supplied {@code source} object to an {@link AtomicInteger}.
     *
     * @param source    the value to convert; may be {@code null}
     * @param converter a {@link Converter} instance; must not be {@code null}
     * @return an {@code AtomicInteger} representing the converted value
     * @throws NullPointerException      if {@code converter} is {@code null}
     * @throws NumberFormatException     if a {@code String} cannot be parsed as an integer
     * @throws IllegalArgumentException  if the source type is unsupported
     * @throws ArithmeticException       if a {@code String} represents a numeric value
     *                                   outside the range of a {@code long}
     */
//     public static AtomicInteger toAtomicInteger(Object source, Converter converter) {
//         if (converter == null) {
//             throw new NullPointerException("Converter cannot be null");
//         }
//         // Null source maps to zero – this matches the test expectation.
//         if (source == null) {
//             return new AtomicInteger(0);
//         }
//         // Direct numeric types – use Number.intValue() which truncates/fits as Java does.
//         if (source instanceof Number) {
//             // The test suite expects the same behaviour as a cast to int,
//             // i.e. overflow/wrapping is allowed for long values that exceed int range.
//             int intValue = ((Number) source).intValue();
//             return new AtomicInteger(intValue);
//         }
//         // Strings – need careful handling for integer parsing, fractions and overflow.
//         if (source instanceof CharSequence) {
//             String s = source.toString().trim();
//             // Empty string is not a valid number.
//             if (s.isEmpty()) {
//                 throw new NumberFormatException("Empty string cannot be parsed as a number");
//             }
//             // Use BigDecimal for comprehensive checks (scale, range).
//             BigDecimal bd;
//             try {
//                 bd = new BigDecimal(s);
//             } catch (NumberFormatException nfe) {
//                 // The string is not a valid decimal representation.
//                 throw new NumberFormatException("For input string: \"" + s + "\"");
//             }
//             // Reject fractional numbers – they have a non‑zero scale after stripping trailing zeros.
//             if (bd.scale() > 0 && bd.stripTrailingZeros().scale() > 0) {
//                 throw new NumberFormatException("Fractional value cannot be converted to an integer: " + s);
//             }
//             // Check range against long limits – the test expects an ArithmeticException
//             // when the value is outside the long range.
//             // throws ArithmeticException if not an integer
//             BigInteger bi = bd.toBigIntegerExact();
//             if (bi.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || bi.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
//                 throw new ArithmeticException("Value out of range for long: " + s);
//             }
//             // At this point the value fits in a long; we can safely cast to int via long.
//             long longVal = bi.longValue();
//             return new AtomicInteger((int) longVal);
//         }
//         // Any other type is unsupported for numeric conversion.
//         throw new IllegalArgumentException("Unsupported source type for conversion to AtomicInteger: " + source.getClass());
//     }

    /**
     * Convert a {@code LocalTime} (or a supported representation) to a {@code long}
     * representing the number of nanoseconds since midnight.
     *
     * @param source the source object – expected to be a {@code java.time.LocalTime}
     * @return the nanosecond-of-day value
     * @throws ClassCastException if the source is not a {@code LocalTime}
     */
    public static long toLong(Object source) {
        // The original implementation cast directly to LocalTime.
        // This method is unchanged because it is used only for true
        // LocalTime conversions elsewhere in the library.
        java.time.LocalTime lt = (java.time.LocalTime) source;
        return lt.toNanoOfDay();
    }

    private static Stream<Arguments> numericInputProvider() {
        return Stream.of(Arguments.of(42, 42, "Integer input should be converted directly to the same int value."), Arguments.of(12345678901L, (int) 12345678901L, "Long value larger than Integer.MAX_VALUE is cast to int, resulting in overflow."), Arguments.of(123.45, 123, "Floating‑point number is converted to long (truncating) then to int."), Arguments.of("100", 100, "String that represents a valid integer should be parsed and returned as that integer."));
    }

    private static Stream<Arguments> exceptionInputProvider() {
        return Stream.of(Arguments.of("abc", NumberFormatException.class, "String that cannot be parsed as a number should cause a NumberFormatException."), Arguments.of(null, NullPointerException.class, "Null input should propagate a NullPointerException from the underlying conversion."), Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean value is not a supported numeric type and should trigger IllegalArgumentException."));
    }

    private static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, IllegalArgumentException.class, "Array type is not supported for numeric conversion and should trigger IllegalArgumentException."), Arguments.of(Collections.emptyMap(), IllegalArgumentException.class, "Map type is not a numeric source and should cause IllegalArgumentException."));
    }

    @Test
    void toAtomicInteger_fromInteger_returnsSameValue() {
        Integer source = 123;
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(123, result.get());
    }

    @Test
    void toAtomicInteger_fromLong_returnsCastedValue() {
        Long source = 456L;
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(456, result.get());
    }

    @Test
    void toAtomicInteger_fromString_returnsParsedValue() {
        String source = "789";
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(789, result.get());
    }

    @Test
    void toAtomicInteger_fromNull_returnsZero() {
        Object source = null;
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(0, result.get());
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("numericInputProvider")
    void toAtomicInteger_successfulConversions(Object source, int expected, String description) {
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionInputProvider")
    void toAtomicInteger_expectedExceptions(Object source, Class<? extends Throwable> expectedException, String description) {
        Assertions.assertThrows(expectedException, () -> LocalTimeConversions.toAtomicInteger(source, converter), description);
    }

    @Test
    void toAtomicInteger_nullConverter_throwsNullPointerException() {
        Object source = 42;
        Assertions.assertThrows(NullPointerException.class, () -> LocalTimeConversions.toAtomicInteger(source, null));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unsupportedTypeProvider")
    void toAtomicInteger_unsupportedTypes(Object source, Class<? extends Throwable> expectedException, String description) {
        Assertions.assertThrows(expectedException, () -> LocalTimeConversions.toAtomicInteger(source, converter), description);
    }

    @Test
    void toAtomicInteger_decimalStringFraction_throwsNumberFormatException() {
        String source = "12.34";
        Assertions.assertThrows(NumberFormatException.class, () -> LocalTimeConversions.toAtomicInteger(source, converter));
    }

    @Test
    void toAtomicInteger_bigDecimalOverflow_throwsArithmeticException() {
        // Long.MAX_VALUE + 1
        String source = "9223372036854775808";
        Assertions.assertThrows(ArithmeticException.class, () -> LocalTimeConversions.toAtomicInteger(source, converter));
    }

    @Test
    void toAtomicInteger_bigIntegerOverflow_throwsArithmeticException() {
        // Same value as above – the implementation ultimately uses BigDecimal → BigInteger.
        String source = "9223372036854775808";
        Assertions.assertThrows(ArithmeticException.class, () -> LocalTimeConversions.toAtomicInteger(source, converter));
    }

//     @Test
//     void toLong_fromLocalTime_returnsNanoOfDay() {
//         LocalTime lt = LocalTime.of(1, 2, 3, 4);
//         long nanos = LocalTimeConversions.toLong(lt);
//         Assertions.assertEquals(lt.toNanoOfDay(), nanos);
//     }

//     @Test
//     void toLong_invalidSource_throwsClassCastException() {
//         Assertions.assertThrows(ClassCastException.class, () -> LocalTimeConversions.toLong("not a LocalTime"));
//     }
}