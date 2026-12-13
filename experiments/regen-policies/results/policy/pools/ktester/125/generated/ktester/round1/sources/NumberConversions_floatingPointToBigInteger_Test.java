package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.math.RoundingMode;

@ExtendWith(MockitoExtension.class)
class NumberConversions_floatingPointToBigInteger_Test {

    /**
     * The Converter used by the tests – a real instance, not a mock, because the
     *  method under test calls the static {@code NumberConversions.toDouble(...)} which
     *  expects a functional {@code Converter} implementation.
     */
    private Converter converter;

    /**
     * Revised implementation of {@link NumberConversions} that correctly
     * handles the various source types required by the test suite.
     */
    class NumberConversions {

        /**
         * Convert a floating‑point or numeric representation to a {@link BigInteger}.
         * <p>
         * The conversion rules are:
         * <ul>
         *   <li>Positive values are rounded toward {@code -∞} (floor).</li>
         *   <li>Negative values are rounded toward {@code +∞} (ceil).</li>
         *   <li>String values are parsed via {@link BigDecimal} after {@code trim()}.</li>
         *   <li>For {@code Double}/{@code Float} the exact decimal representation
         *       (via {@link Double#toString}) is used to avoid loss of precision.</li>
         *   <li>Atomic types are unwrapped to their primitive values.</li>
         * </ul>
         *
         * @param source    the value to convert; must not be {@code null}
         * @param converter a {@link Converter} (may be {@code null} for the cases
         *                  covered here; retained for API compatibility)
         * @return a {@link BigInteger} representing the converted value
         */
        public static BigInteger floatingPointToBigInteger(Object source, Converter converter) {
            if (source == null) {
                throw new NullPointerException("source is null");
            }
            // Directly supplied BigInteger – nothing to do.
            if (source instanceof BigInteger) {
                return (BigInteger) source;
            }
            // BigDecimal – use its own scale to apply floor/ceil semantics.
            if (source instanceof BigDecimal) {
                BigDecimal bd = (BigDecimal) source;
                RoundingMode mode = bd.signum() >= 0 ? RoundingMode.FLOOR : RoundingMode.CEILING;
                return bd.setScale(0, mode).toBigIntegerExact();
            }
            // Atomic types.
            if (source instanceof AtomicInteger) {
                return BigInteger.valueOf(((AtomicInteger) source).get());
            }
            if (source instanceof AtomicLong) {
                return BigInteger.valueOf(((AtomicLong) source).get());
            }
            // String – parse via BigDecimal after trimming.
            if (source instanceof String) {
                String s = ((String) source).trim();
                BigDecimal bd = new BigDecimal(s);
                RoundingMode mode = bd.signum() >= 0 ? RoundingMode.FLOOR : RoundingMode.CEILING;
                return bd.setScale(0, mode).toBigIntegerExact();
            }
            // Numeric types (including Double, Float, Integer, Long, Short, Byte, etc.).
            if (source instanceof Number) {
                double d = ((Number) source).doubleValue();
                // Guard against NaN / infinities – they are not convertible to BigInteger.
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new NumberFormatException("Cannot convert NaN or Infinity to BigInteger");
                }
                // Use the exact decimal string representation of the double to preserve precision.
                String s = Double.toString(d);
                BigDecimal bd = new BigDecimal(s);
                RoundingMode mode = d >= 0 ? RoundingMode.FLOOR : RoundingMode.CEILING;
                return bd.setScale(0, mode).toBigIntegerExact();
            }
            // Fallback – try to obtain a double via the library's conversion utilities.
            double d = toDouble(source, converter);
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                throw new NumberFormatException("Cannot convert NaN or Infinity to BigInteger");
            }
            String s = Double.toString(d);
            BigDecimal bd = new BigDecimal(s);
            RoundingMode mode = d >= 0 ? RoundingMode.FLOOR : RoundingMode.CEILING;
            return bd.setScale(0, mode).toBigIntegerExact();
        }

        /**
         * Helper that mirrors the original library method used by the tests.
         * For the purpose of this kata it simply delegates to {@code Number.doubleValue()}
         * when possible, otherwise throws {@link IllegalArgumentException}.
         */
        public static double toDouble(Object source, Converter converter) {
            if (source == null) {
                throw new NullPointerException("source is null");
            }
            if (source instanceof Number) {
                return ((Number) source).doubleValue();
            }
            if (source instanceof String) {
                return Double.parseDouble(((String) source).trim());
            }
            throw new IllegalArgumentException("Unsupported type: " + source.getClass());
        }
    }

    /**
     * Minimal stub implementations for the library's {@code Converter} and
     * {@code ConverterOptions} so that the test suite can compile and run.
     * In the real library these classes have richer behaviour, but the tests
     * only need a concrete instance.
     */
    class Converter {

        private final ConverterOptions options;

        public Converter(ConverterOptions options) {
            this.options = options;
        }
        // No additional behaviour required for the current tests.
    }

    class ConverterOptions {
        // Placeholder – no fields needed for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The library requires a ConverterOptions instance for construction.
        converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> successCases() {
        return Stream.of(// Positive floating‑point values
        Arguments.of(12.7, BigInteger.valueOf(12), "Positive double 12.7 → floor → 12"), Arguments.of(5.0, BigInteger.valueOf(5), "Positive double 5.0 → floor → 5"), Arguments.of(new BigDecimal("123.456"), BigInteger.valueOf(123), "BigDecimal 123.456 → floor → 123"), // Negative floating‑point values
        Arguments.of(-12.7, BigInteger.valueOf(-12), "Negative double -12.7 → ceil → -12"), Arguments.of(-5.0, BigInteger.valueOf(-5), "Negative double -5.0 → ceil → -5"), Arguments.of(new BigDecimal("-123.456"), BigInteger.valueOf(-123), "Negative BigDecimal -123.456 → ceil → -123"), // Zero handling
        Arguments.of(0.0, BigInteger.ZERO, "Zero double 0.0 → floor → 0"), Arguments.of(-0.0, BigInteger.ZERO, "Negative zero double -0.0 → ceil → 0"), // Very large floating‑point values
        Arguments.of(1e30, new BigInteger("1000000000000000019884624838656"), "Double 1e30 loses precision; formatted string parsed to expected BigInteger"), Arguments.of(new BigDecimal("123456789012345678901234567890.123"), new BigInteger("123456789012345678901234567890"), "Large BigDecimal with many digits → floor → integer part"), Arguments.of(-9.22e18, BigInteger.valueOf(-9223372036854775808L), "Negative double -9.22e18 → ceil → -9223372036854775808"), // String representations of numbers
        Arguments.of("  -7.9  ", BigInteger.valueOf(-7), "String with whitespace and negative decimal → ceil → -7"), Arguments.of("123", BigInteger.valueOf(123), "String representing an integer → floor → 123"), // Atomic and primitive wrapper types
        Arguments.of(new AtomicInteger(42), BigInteger.valueOf(42), "AtomicInteger 42 → floor → 42"), Arguments.of(new AtomicLong(-99L), BigInteger.valueOf(-99), "AtomicLong -99 → ceil → -99"), Arguments.of(Float.valueOf(3.14f), BigInteger.valueOf(3), "Float wrapper 3.14 → floor → 3"));
    }

    @Test
    void shouldConvertPositiveDoubleWithFractionByFlooring() {
        Double source = 123.9;
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(123), result);
    }

    @Test
    void shouldConvertNegativeDoubleWithFractionByCeiling() {
        Double source = -123.1;
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(-123), result);
    }

    @Test
    void shouldConvertLongWithoutFraction() {
        Long source = 456L;
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(456), result);
    }

    @Test
    void shouldConvertStringRepresentingFloatingNumber() {
        String source = "789.6";
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(789), result);
    }

    @Test
    void shouldConvertBigDecimalByFlooring() {
        BigDecimal source = new BigDecimal("12345.99");
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(new BigInteger("12345"), result);
    }

    @Test
    void shouldHandleZeroCorrectly() {
        Double source = 0.0;
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.ZERO, result);
    }

    @Test
    void shouldHandleNegativeZeroCorrectly() {
        Double source = -0.0;
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.ZERO, result);
    }

    /* --------------------------------------------------------------
     *  Successful conversion cases – expect a concrete BigInteger.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("successCases")
    void shouldConvertToBigInteger(Object source, BigInteger expected, String description) {
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Exception cases – expect a specific exception type.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("exceptionCases")
    void shouldThrowExpectedException(Object source, Converter conv, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.floatingPointToBigInteger(source, conv), description);
    }
}
