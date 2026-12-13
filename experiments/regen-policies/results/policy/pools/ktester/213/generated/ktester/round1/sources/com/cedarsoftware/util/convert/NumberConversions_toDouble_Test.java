package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
/* Additional imports */
import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toDouble_Test {

    /**
     * The {@link Converter} instance used by the static method.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        converter = null;
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// Integer
        Arguments.of(5, 5.0, "Convert an Integer to double; expects exact double representation."), // Double
        Arguments.of(3.14, 3.14, "Convert a Double to double; should return the same value."), // BigDecimal
        Arguments.of(new BigDecimal("123.456"), 123.456, "Convert a BigDecimal to double; decimal part preserved."), // Float NaN
        Arguments.of(Float.NaN, Double.NaN, "Convert Float.NaN; result should be Double.NaN."), // Float +Infinity
        Arguments.of(Float.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, "Convert Float.POSITIVE_INFINITY; result should be Double.POSITIVE_INFINITY."), // Long.MAX_VALUE
        Arguments.of(Long.MAX_VALUE, 9.223372036854776E18, "Convert Long.MAX_VALUE to double; checks large integer handling."), // Byte (minimum)
        Arguments.of(Byte.valueOf((byte) -128), -128.0, "Convert a Byte (minimum value) to double; verifies sign and magnitude."), // Short (maximum)
        Arguments.of(Short.valueOf((short) 32767), 32767.0, "Convert a Short (maximum positive) to double; ensures proper widening."), // Regular Float values
        Arguments.of(Float.valueOf(1.23f), 1.23, "Convert a regular Float to double; typical conversion."), Arguments.of(Float.valueOf(-2.5f), -2.5, "Convert a negative Float to double; validates sign handling."), // Float -Infinity
        Arguments.of(Float.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, "Convert Float.NEGATIVE_INFINITY; result should be Double.NEGATIVE_INFINITY."), // Double -Infinity
        Arguments.of(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, "Convert Double.NEGATIVE_INFINITY directly; same sentinel value."), // Double +Infinity
        Arguments.of(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, "Convert Double.POSITIVE_INFINITY; expects Double.POSITIVE_INFINITY."), // Double.MIN_VALUE (smallest positive non‑zero double)
        Arguments.of(Double.MIN_VALUE, 5e-324, "Convert Double.MIN_VALUE; confirms preservation of tiny magnitude."), // Large BigInteger
        Arguments.of(new BigInteger("123456789012345678901234567890"), 1.2345678901234568E29, "Convert a large BigInteger to double; approximated according to double precision."), // Small‑scale BigDecimal in scientific notation
        Arguments.of(new BigDecimal("1E-10"), 1e-10, "Convert a small‑scale BigDecimal expressed in scientific notation to double."));
    }

    private static Stream<Arguments> provideErrorScenarios() {
        // Custom Number that throws IllegalStateException from doubleValue()
        Number badNumber = new Number() {

            @Override
            public int intValue() {
                return 0;
            }

            @Override
            public long longValue() {
                return 0L;
            }

            @Override
            public float floatValue() {
                return 0f;
            }

            @Override
            public double doubleValue() {
                throw new IllegalStateException("bad");
            }
        };
        return Stream.of(// Null source – results in NullPointerException when doubleValue() is invoked
        Arguments.of(null, NullPointerException.class, "Pass null as the source object; should throw NullPointerException."), // Non‑Number (String)
        Arguments.of("123", ClassCastException.class, "Pass a String that is not a Number; method should throw ClassCastException."), // AtomicInteger (does not extend Number)
        Arguments.of(new AtomicInteger(5), ClassCastException.class, "Pass an AtomicInteger (does not extend Number); expect ClassCastException."), // AtomicLong (does not extend Number)
        Arguments.of(new AtomicLong(10L), ClassCastException.class, "Pass an AtomicLong (does not extend Number); expect ClassCastException."), // Generic Object
        Arguments.of(new Object(), ClassCastException.class, "Pass an object that does not implement Number; casting fails."), // Custom Number that throws IllegalStateException
        Arguments.of(badNumber, IllegalStateException.class, "Custom Number whose doubleValue() throws IllegalStateException; should propagate."));
    }

    @Test
    void toDouble_WithInteger_ReturnsCorrectValue() {
        Integer source = 42;
        double result = NumberConversions.toDouble(source, converter);
        assertEquals(42.0, result, 0.000001);
    }

    @Test
    void toDouble_WithLong_ReturnsCorrectValue() {
        Long source = 1234567890123L;
        double result = NumberConversions.toDouble(source, converter);
        assertEquals(1234567890123.0, result, 0.000001);
    }

    @Test
    void toDouble_WithFloat_ReturnsCorrectValue() {
        Float source = 3.14f;
        double result = NumberConversions.toDouble(source, converter);
        assertEquals(3.14, result, 0.000001);
    }

    @Test
    void toDouble_WithDouble_ReturnsCorrectValue() {
        Double source = -0.00123;
        double result = NumberConversions.toDouble(source, converter);
        assertEquals(-0.00123, result, 0.0000001);
    }

    @Test
    void toDouble_WithBigDecimal_ReturnsCorrectValue() {
        BigDecimal source = new BigDecimal("12345.6789");
        double result = NumberConversions.toDouble(source, converter);
        assertEquals(12345.6789, result, 0.000001);
    }

    @Test
    void toDouble_WithBigInteger_ReturnsCorrectValue() {
        BigInteger source = new BigInteger("98765432109876543210");
        double result = NumberConversions.toDouble(source, converter);
        // double cannot represent the full integer precisely; we verify the conversion matches Double.valueOf
        assertEquals(source.doubleValue(), result, 0.0);
    }

    @Test
    void toDouble_WithNull_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toDouble(null, converter));
    }

    @Test
    void toDouble_WithNonNumber_ThrowsClassCastException() {
        String notANumber = "not a number";
        assertThrows(ClassCastException.class, () -> NumberConversions.toDouble(notANumber, converter));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideSuccessfulConversions")
    void toDouble_SuccessfulConversions(Object from, Double expected, String description) {
        double actual = NumberConversions.toDouble(from, converter);
        // Use precise comparison for regular numbers; special handling for NaN / infinities.
        if (expected.isNaN()) {
            assertTrue(Double.isNaN(actual), description);
        } else if (expected.isInfinite()) {
            assertTrue(Double.isInfinite(actual) && Math.signum(actual) == Math.signum(expected), description);
        } else {
            assertEquals(expected, actual, 0.0000001, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideErrorScenarios")
    void toDouble_ErrorScenarios(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toDouble(from, converter), description);
    }
}