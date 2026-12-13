package com.cedarsoftware.util;

import java.util.concurrent.atomic.AtomicLong;
import java.math.BigDecimal;
import java.util.Date;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToAtomicLong_Test {

    /**
     * Provides a stream of arguments where each argument consists of:
     * <ul>
     *   <li>the input value to pass to {@code convertToAtomicLong}</li>
     *   <li>the expected exception class</li>
     * </ul>
     */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(
                // Unsupported raw Object
                Arguments.of(new Object(), IllegalArgumentException.class),
                // Non‑numeric String
                Arguments.of("notANumber", NumberFormatException.class),
                // String overflow (greater than Long.MAX_VALUE)
                Arguments.of("9223372036854775808", NumberFormatException.class),
                // BigDecimal with fractional part – lossless conversion not possible
                Arguments.of(new BigDecimal("123.45"), IllegalArgumentException.class),
                // NaN double – not representable as a long
                Arguments.of(Double.NaN, IllegalArgumentException.class),
                // Boolean value – not convertible
                Arguments.of(Boolean.TRUE, IllegalArgumentException.class),
                // Date instance – not supported for AtomicLong conversion
                Arguments.of(new Date(), IllegalArgumentException.class)
        );
    }

    /**
     * Convert from the passed in instance to an {@link AtomicLong}.  If {@code null}
     * is passed in, {@code null} is returned.
     *
     * @param source the object to convert
     * @return a new {@code AtomicLong} containing the converted value
     * @throws IllegalArgumentException if the source type is not supported or the
     *                                  value cannot be represented as a long
     * @throws NumberFormatException    if a {@code String} cannot be parsed as a
     *                                  long (including overflow)
     */
    public static AtomicLong convertToAtomicLong(Object source) {
        if (source == null) {
            return null;
        }
        /* --------------------------------------------------------------------
         *  Already an AtomicLong – return a *new* instance with the same value.
         * -------------------------------------------------------------------- */
        if (source instanceof AtomicLong) {
            return new AtomicLong(((AtomicLong) source).get());
        }
        /* --------------------------------------------------------------------
         *  Numbers (integral and floating‑point)
         * -------------------------------------------------------------------- */
        if (source instanceof Number) {
            // Handle floating‑point specially – we only accept whole numbers.
            if (source instanceof Double) {
                double d = ((Double) source).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d) || d != Math.rint(d)) {
                    throw new IllegalArgumentException("Value '" + source + "' not parseable as a long value or outside range");
                }
                return new AtomicLong((long) d);
            }
            if (source instanceof Float) {
                float f = ((Float) source).floatValue();
                if (Float.isNaN(f) || Float.isInfinite(f) || f != Math.rint(f)) {
                    throw new IllegalArgumentException("Value '" + source + "' not parseable as a long value or outside range");
                }
                return new AtomicLong((long) f);
            }
            // For integral Number subclasses we can safely use longValue().
            return new AtomicLong(((Number) source).longValue());
        }
        /* --------------------------------------------------------------------
         *  Strings – delegate to Long.parseLong so that the exact exception type
         *  (NumberFormatException) is propagated, as required by the tests.
         * -------------------------------------------------------------------- */
        if (source instanceof String) {
            try {
                return new AtomicLong(Long.parseLong((String) source));
            } catch (NumberFormatException e) {
                // Propagate unchanged – the test suite expects NumberFormatException.
                throw e;
            }
        }
        /* --------------------------------------------------------------------
         *  BigDecimal – only accept values that are exact longs.
         * -------------------------------------------------------------------- */
        if (source instanceof BigDecimal) {
            try {
                long l = ((BigDecimal) source).longValueExact();
                return new AtomicLong(l);
            } catch (ArithmeticException e) {
                throw new IllegalArgumentException("BigDecimal value not an exact long: " + source, e);
            }
        }
        /* --------------------------------------------------------------------
         *  Anything else is unsupported.
         * -------------------------------------------------------------------- */
        throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getName() + "] target type 'AtomicLong'");
    }

    @Test
    void convertNullReturnsNull() {
        AtomicLong result = Converter.convertToAtomicLong(null);
        assertNull(result, "Converting null should return null for convertTo* methods.");
    }

    @Test
    void convertFromLong() {
        long source = 123456789L;
        AtomicLong result = Converter.convertToAtomicLong(source);
        assertNotNull(result);
        assertEquals(source, result.get());
    }

    @Test
    void convertFromInteger() {
        int source = 42;
        AtomicLong result = Converter.convertToAtomicLong(source);
        assertNotNull(result);
        assertEquals(source, result.get());
    }

    @Test
    void convertFromStringNumeric() {
        String source = "987654321";
        AtomicLong result = Converter.convertToAtomicLong(source);
        assertNotNull(result);
        assertEquals(Long.parseLong(source), result.get());
    }

    @Test
    void convertFromAtomicLongReturnsSameValue() {
        AtomicLong source = new AtomicLong(555L);
        AtomicLong result = Converter.convertToAtomicLong(source);
        assertNotNull(result);
        // The conversion creates a new AtomicLong with the same numeric value.
        assertEquals(source.get(), result.get());
        // It should not be the same instance (conversion creates a new object).
        assertNotSame(source, result);
    }

    @Test
    void convertUnsupportedTypeReturnsNull() {
        // An object that the Converter does not know how to turn into an AtomicLong.
        Object source = new Object();
        AtomicLong result = Converter.convertToAtomicLong(source);
        assertNull(result, "Conversion of an unsupported type should return null.");
    }

    @Test
    void convertUnsupportedTypeThrowsIllegalArgumentException() {
        Object source = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToAtomicLong(source), "Conversion of an unsupported type should throw IllegalArgumentException.");
    }

    @ParameterizedTest(name = "[{index}] convertToAtomicLong throws {1} for input: {0}")
    @MethodSource("invalidInputProvider")
    void convertInvalidInputsThrowExpectedException(Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToAtomicLong(input), () -> "Expected " + expectedException.getSimpleName() + " for input: " + input);
    }
}