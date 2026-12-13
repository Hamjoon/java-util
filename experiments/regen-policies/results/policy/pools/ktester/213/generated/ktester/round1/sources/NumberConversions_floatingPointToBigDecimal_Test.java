package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link NumberConversions#floatingPointToBigDecimal(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class NumberConversions_floatingPointToBigDecimal_Test {

    /**
     * The Converter instance used for all tests.
     */
    private static Converter converter;

    /**
     * The default {@link Converter} used for cases that do not need a custom one.
     */
    private static Converter defaultConverter;

    /**
     * Simple user‑defined number class used by a few test scenarios.
     */
    private static final class CustomNumber {

        // may be null to simulate a bad conversion
        private final Double value;

        CustomNumber(Double value) {
            this.value = value;
        }

        Double getValue() {
            return value;
        }
    }

    /**
     * Helper holder for a single test case.
     */
    private static final class TestCase {

        final Object from;
        final Converter converter;
        // either a BigDecimal result or a Class<? extends Throwable>
        final Object expected;
        final String description;

        TestCase(Object from, Converter converter, Object expected, String description) {
            this.from = from;
            this.converter = converter;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter with default options works for the built‑in numeric types.
//         defaultConverter = new Converter();
        // Use the default for the simple tests that do not provide a custom converter.
        converter = defaultConverter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references.
        converter = null;
        defaultConverter = null;
    }

    private static Stream<Arguments> allTestCases() {
        return Stream.of(
                /* ---------- Valid conversions ---------- */
                args(new TestCase(123.45d, null, BigDecimal.valueOf(123.45), "Direct conversion when the source object is a Double.")),
                args(new TestCase(12.3f, null, BigDecimal.valueOf(12.3), "Source is a Float – should be converted via toDouble.")),
                args(new TestCase("45.67", stringToDoubleConverter(), BigDecimal.valueOf(45.67), "String representation parsed by a supplied converter.")),
                args(new TestCase(new BigDecimal("89.01"), null, BigDecimal.valueOf(89.01), "BigDecimal source – conversion uses doubleValue().")),
                args(new TestCase(new AtomicInteger(7), null, BigDecimal.valueOf(7.0), "AtomicInteger wrapper conversion.")),
                args(new TestCase(new CustomNumber(5.5), customNumberToDoubleConverter(5.5), BigDecimal.valueOf(5.5), "CustomNumber with a dedicated converter.")),
                /* ---------- Null handling ---------- */
                args(new TestCase(null, null, NullPointerException.class, "Both arguments null – should throw NPE.")),
                args(new TestCase("123.45", null, IllegalArgumentException.class, "String without a converter – illegal argument.")),
                /* ---------- Special floating‑point values ---------- */
                args(new TestCase(Double.NaN, null, IllegalArgumentException.class, "NaN cannot be wrapped in a BigDecimal.")),
                args(new TestCase(Double.POSITIVE_INFINITY, null, IllegalArgumentException.class, "Positive infinity is illegal for BigDecimal.valueOf.")),
                args(new TestCase(Double.NEGATIVE_INFINITY, null, IllegalArgumentException.class, "Negative infinity is illegal for BigDecimal.valueOf.")),
                /* ---------- Zero and signed zero ---------- */
                args(new TestCase(0d, null, BigDecimal.valueOf(0), "Simple zero as Double.")),
                args(new TestCase(-0d, null, BigDecimal.valueOf(0), "Negative zero normalised to zero.")),
                args(new TestCase("-0.0", stringToDoubleConverter(), BigDecimal.valueOf(0), "String \"-0.0\" parsed by converter yields zero.")),
                /* ---------- Large magnitude numbers ---------- */
                args(new TestCase(Double.MAX_VALUE, null, BigDecimal.valueOf(Double.MAX_VALUE), "Maximum finite double value.")),
                args(new TestCase("1.23e+30", stringToDoubleConverter(), BigDecimal.valueOf(1.23e30), "Scientific notation parsed by converter.")),
                /* ---------- BigDecimal with scale / trailing zeros ---------- */
                args(new TestCase(new BigDecimal("123.4500"), null, BigDecimal.valueOf(123.45), "Trailing zeros are lost after double conversion.")),
                args(new TestCase(new BigDecimal("0.0000"), null, BigDecimal.valueOf(0), "Zero with non‑zero scale still results in zero.")),
                /* ---------- Other atomic numeric wrappers ---------- */
                args(new TestCase(new AtomicLong(123456789L), null, BigDecimal.valueOf(123456789L), "AtomicLong conversion.")),
                args(new TestCase(new AtomicInteger(-42), null, BigDecimal.valueOf(-42), "Negative AtomicInteger conversion.")),
                /* ---------- Custom converter usage ---------- */
                args(new TestCase(new CustomNumber(7.89), customNumberToDoubleConverter(7.89), BigDecimal.valueOf(7.89), "CustomNumber with custom converter returning 7.89.")),
                args(new TestCase(new CustomNumber(null), customNumberToDoubleConverterReturningNull(), NullPointerException.class, "Converter returns null → NPE from toDouble.")),
                /* ---------- Unsupported source type without converter ---------- */
                args(new TestCase(new Object(), null, IllegalArgumentException.class, "Unsupported raw Object without converter.")),
                /* ---------- Overflow to double ---------- */
                args(new TestCase(new BigDecimal("1e400"), null, IllegalArgumentException.class, "BigDecimal overflow to double → Infinity → IllegalArgumentException.")),
                args(new TestCase(new BigInteger("9".repeat(400)), null, IllegalArgumentException.class, "Huge BigInteger overflows to double → IllegalArgumentException.")),
                /* ---------- Unsupported source type without converter (additional) ---------- */
                args(new TestCase(Boolean.TRUE, null, IllegalArgumentException.class, "Boolean is not a numeric source and no converter supplied.")),
                /* ---------- Converter throws runtime exception ---------- */
                args(new TestCase(new CustomNumber(5.5), throwingConverter(), IllegalStateException.class, "Converter deliberately throws IllegalStateException.")),
                /* ---------- String source with converter yielding special floating‑point values ---------- */
                args(new TestCase("NaN", stringToDoubleConverter(), IllegalArgumentException.class, "String \"NaN\" parsed to Double.NaN → IllegalArgumentException.")),
                args(new TestCase("Infinity", stringToDoubleConverter(), IllegalArgumentException.class, "String \"Infinity\" parsed to POSITIVE_INFINITY → IllegalArgumentException.")),
                args(new TestCase("-Infinity", stringToDoubleConverter(), IllegalArgumentException.class, "String \"-Infinity\" parsed to NEGATIVE_INFINITY → IllegalArgumentException."))
        );
    }

    /**
     * Helper to wrap a {@link TestCase} into an {@link Arguments} instance.
     */
    private static Arguments args(TestCase tc) {
        return Arguments.of(tc);
    }

    /**
     * Converter that parses a {@code String} to {@code Double} using {@link Double#parseDouble}.
     */
    private static Converter stringToDoubleConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(anyString(), eq(Double.class))).thenAnswer(invocation -> {
            String s = invocation.getArgument(0);
            return Double.valueOf(Double.parseDouble(s));
        });
        return mock;
    }

    /**
     * Converter that extracts the {@code Double} value from a {@code CustomNumber}.
     */
    private static Converter customNumberToDoubleConverter(double result) {
        Converter mock = mock(Converter.class);
        when(mock.convert(isA(CustomNumber.class), eq(Double.class))).thenReturn(result);
        return mock;
    }

    /**
     * Converter that returns {@code null} for a {@code CustomNumber} – used to trigger NPE.
     */
    private static Converter customNumberToDoubleConverterReturningNull() {
        Converter mock = mock(Converter.class);
        when(mock.convert(isA(CustomNumber.class), eq(Double.class))).thenReturn(null);
        return mock;
    }

    /**
     * Converter that always throws an {@link IllegalStateException}.
     */
    private static Converter throwingConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), any())).thenThrow(new IllegalStateException("Deliberate failure"));
        return mock;
    }

    @Test
    @DisplayName("Convert a Double value to BigDecimal")
    void testDoubleInput() {
        Double source = 123.456;
        BigDecimal expected = BigDecimal.valueOf(source);
        BigDecimal actual = NumberConversions.floatingPointToBigDecimal(source, converter);
        assertEquals(0, expected.compareTo(actual), () -> "Expected " + expected + " but got " + actual);
    }

    @Test
    @DisplayName("Convert a numeric String to BigDecimal")
    void testStringInput() {
        String source = "78.90";
        double asDouble = Double.parseDouble(source);
        BigDecimal expected = BigDecimal.valueOf(asDouble);
        BigDecimal actual = NumberConversions.floatingPointToBigDecimal(source, converter);
        assertEquals(0, expected.compareTo(actual), () -> "Expected " + expected + " but got " + actual);
    }

    @Test
    @DisplayName("Convert an Integer value to BigDecimal")
    void testIntegerInput() {
        Integer source = 42;
        BigDecimal expected = BigDecimal.valueOf(source.doubleValue());
        BigDecimal actual = NumberConversions.floatingPointToBigDecimal(source, converter);
        assertEquals(0, expected.compareTo(actual), () -> "Expected " + expected + " but got " + actual);
    }

    @Test
    @DisplayName("Convert a null source to BigDecimal (should be zero)")
    void testNullInput() {
        Object source = null;
        BigDecimal expected = BigDecimal.valueOf(0.0);
        BigDecimal actual = NumberConversions.floatingPointToBigDecimal(source, converter);
        assertEquals(0, expected.compareTo(actual), () -> "Expected " + expected + " but got " + actual);
    }

    @Test
    @DisplayName("Convert a BigDecimal source to BigDecimal (via double conversion)")
    void testBigDecimalInput() {
        BigDecimal source = new BigDecimal("99.99");
        double asDouble = source.doubleValue();
        BigDecimal expected = BigDecimal.valueOf(asDouble);
        BigDecimal actual = NumberConversions.floatingPointToBigDecimal(source, converter);
        assertEquals(0, expected.compareTo(actual), () -> "Expected " + expected + " but got " + actual);
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("allTestCases")
//     void floatingPointToBigDecimal_cases(TestCase tc) {
//         if (tc.expected instanceof Class<?> exceptionClass) {
//             // Expect an exception – the exact type must match.
//             assertThrows(exceptionClass,
//                     () -> NumberConversions.floatingPointToBigDecimal(tc.from, tc.converter),
//                     (Supplier<String>) () -> "Expected exception " + exceptionClass.getSimpleName() + " for: " + tc.description);
//         } else {
//             // Normal successful conversion.
//             BigDecimal actual = NumberConversions.floatingPointToBigDecimal(tc.from, tc.converter);
//             BigDecimal expected = (BigDecimal) tc.expected;
//             assertEquals(0, expected.compareTo(actual), () -> "Failed conversion: " + tc.description + ". Expected " + expected + " but got " + actual);
//         }
//     }
}