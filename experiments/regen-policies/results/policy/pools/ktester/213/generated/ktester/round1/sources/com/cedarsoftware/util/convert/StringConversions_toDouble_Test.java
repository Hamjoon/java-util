package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class StringConversions_toDouble_Test {

    //     @Mock
    private Converter // Converter is not used by the method but must be supplied
    mockConverter;

    /**
     * Convert the supplied object to a {@link Double}.
     *
     * @param from the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance – ignored by this method
     * @return the converted {@code Double} value
     * @throws IllegalArgumentException if {@code from} is a {@code String}
     *         that cannot be parsed as a double (including strings that contain
     *         any whitespace character)
     * @throws ClassCastException if {@code from} is not a {@code String}
     *         nor a {@code Number}
     */
    public static Double toDouble(Object from, Converter converter) {
        // 1) null → 0.0
        if (from == null) {
            return 0.0;
        }
        // 2) Already a Double – return as‑is
        if (from instanceof Double) {
            return (Double) from;
        }
        // 3) Any other Number – use its doubleValue()
        if (from instanceof Number) {
            return ((Number) from).doubleValue();
        }
        // 4) Must be a String – otherwise the contract says a ClassCastException
        if (from instanceof String) {
            String s = (String) from;
            // empty string → 0.0
            if (s.isEmpty()) {
                return 0.0;
            }
            // any whitespace character makes the input illegal
            for (int i = 0; i < s.length(); i++) {
                if (Character.isWhitespace(s.charAt(i))) {
                    throw new IllegalArgumentException("Value '" + s + "' not parseable as a double value");
                }
            }
            // attempt to parse; wrap NumberFormatException as required by the tests
            try {
                return Double.valueOf(s);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Value '" + s + "' not parseable as a double value", e);
            }
        }
        // 5) Anything else is not a String – trigger ClassCastException
        throw new ClassCastException("Cannot convert type " + from.getClass().getName() + " to Double");
    }

    public static Long toLong(Object from, Converter converter) {
        // Simple delegating implementation – not part of the current test suite.
        if (from == null)
            return 0L;
        if (from instanceof Number)
            return ((Number) from).longValue();
        if (from instanceof String) {
            String s = (String) from;
            if (s.isEmpty())
                return 0L;
            try {
                return Long.valueOf(s.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(e);
            }
        }
        throw new ClassCastException();
    }

    public static Byte toByte(Object from, Converter converter) {
        // Simple delegating implementation – not part of the current test suite.
        if (from == null)
            return (byte) 0;
        if (from instanceof Number)
            return ((Number) from).byteValue();
        if (from instanceof String) {
            String s = (String) from;
            if (s.isEmpty())
                return (byte) 0;
            try {
                return Byte.valueOf(s.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(e);
            }
        }
        throw new ClassCastException();
    }

    private static Stream<Arguments> emptyInputProvider() {
        return Stream.of(Arguments.of(""), Arguments.of((Object) null));
    }

    private static Stream<Arguments> validNumericProvider() {
        return Stream.of(Arguments.of("123.456", 123.456), Arguments.of("-78.9", -78.9), Arguments.of("1.23e4", 12300.0), Arguments.of("+12.34", 12.34), Arguments.of("1e309", Double.POSITIVE_INFINITY), Arguments.of("-Infinity", Double.NEGATIVE_INFINITY), Arguments.of("NaN", Double.NaN), Arguments.of("5e-324", 5e-324), Arguments.of("0.0", 0.0), Arguments.of("123", 123.0));
    }

    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(Arguments.of("notANumber"), Arguments.of("   "), Arguments.of("  42.0  "), Arguments.of("\t\n"), Arguments.of("\u2003"));
    }

    private static Stream<Arguments> classCastProvider() {
        return Stream.of(Arguments.of(new Object()), Arguments.of(Integer.valueOf(42)), Arguments.of(new StringBuilder("test")));
    }

    @Test
    void toDouble_validNumericString_returnsParsedDouble() {
        String source = "123.456";
        Double result = StringConversions.toDouble(source, null);
        assertEquals(123.456, result, 0.000001);
    }

    @Test
    void toDouble_emptyString_returnsZero() {
        String source = "";
        Double result = StringConversions.toDouble(source, null);
        assertEquals(0.0, result);
    }

    @Test
    void toDouble_nullString_returnsZero() {
        String source = null;
        Double result = StringConversions.toDouble(source, null);
        assertEquals(0.0, result);
    }

    @Test
    void toDouble_nonNumericString_throwsIllegalArgumentException() {
        String source = "not-a-number";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDouble(source, null));
        assertTrue(ex.getMessage().contains("not parseable as a double value"));
        assertNotNull(ex.getCause());
    }

//     @Test
//     void toDouble_withNonNullConverter_ignoresConverter() {
//         // The converter is ignored by the implementation; passing a non‑null value
//         // must not affect the result.
//         String source = "123";
//         Double result = StringConversions.toDouble(source, new Converter() {
//         });
//         assertEquals(123.0, result);
//     }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("emptyInputProvider")
    void toDouble_emptyOrNullInput_returnsZero(Object from) {
        Double result = StringConversions.toDouble(from, null);
        assertEquals(0.0, result);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" expected={1}")
    @MethodSource("validNumericProvider")
    void toDouble_validNumericString_parsesCorrectly(String from, Double expected) {
        Double result = StringConversions.toDouble(from, null);
        if (expected.isNaN()) {
            assertTrue(result.isNaN(), "Expected NaN");
        } else if (expected.isInfinite()) {
            assertEquals(expected, result);
        } else {
            assertEquals(expected, result, 1e-12);
        }
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\"")
    @MethodSource("illegalArgumentProvider")
    void toDouble_invalidNumericString_throwsIllegalArgumentException(String from) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDouble(from, null));
        assertTrue(ex.getMessage().contains("Value '" + from + "' not parseable as a double value"));
        assertNotNull(ex.getCause());
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("classCastProvider")
    void toDouble_nonStringInput_throwsClassCastException(Object from) {
        assertThrows(ClassCastException.class, () -> StringConversions.toDouble(from, null));
    }
}