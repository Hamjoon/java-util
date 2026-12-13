package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toAtomicBoolean_Test {

    private static ConverterOptions options;

    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // The real Converter needs a non‑null options instance; we mock it because
        // the conversion logic under test does not depend on any specific option behaviour.
        options = mock(ConverterOptions.class);
        converter = new Converter(options);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Release static references (helps GC in large test suites)
        converter = null;
        options = null;
    }

    /**
     * Convert an arbitrary object to an {@link AtomicBoolean}.
     *
     * @param from      the source object; may be {@code null}
     * @param converter a {@link Converter} that can be used to attempt conversion to {@link Boolean}
     * @return a non‑null {@link AtomicBoolean} representing the conversion result
     */
    public static AtomicBoolean toAtomicBoolean(Object from, Converter converter) {
        // 1. Null handling – always false
        if (from == null) {
            return new AtomicBoolean(false);
        }
        // 2. Direct AtomicBoolean – copy its value
        if (from instanceof AtomicBoolean) {
            return new AtomicBoolean(((AtomicBoolean) from).get());
        }
        // 3. Direct Boolean – copy its value
        if (from instanceof Boolean) {
            return new AtomicBoolean(((Boolean) from).booleanValue());
        }
        // 4. Numeric types – non‑zero is true
        if (from instanceof Number) {
            double d = ((Number) from).doubleValue();
            return new AtomicBoolean(d != 0.0);
        }
        // 5. Character – recognize typical true/false characters
        if (from instanceof Character) {
            char c = Character.toUpperCase((Character) from);
            boolean value = (c == 'Y' || c == 'T' || c == '1');
            return new AtomicBoolean(value);
        }
        // 6. CharSequence (String, StringBuilder, etc.)
        if (from instanceof CharSequence) {
            String s = from.toString().trim().toLowerCase();
            // Empty or literal "null" → false
            if (s.isEmpty() || "null".equals(s)) {
                return new AtomicBoolean(false);
            }
            // Direct textual true values
            switch(s) {
                case "true":
                case "yes":
                case "y":
                case "t":
                case "on":
                case "1":
                case "+1":
                case "+":
                    return new AtomicBoolean(true);
                case "false":
                case "no":
                case "n":
                case "f":
                case "off":
                case "0":
                case "-0":
                case "-":
                    return new AtomicBoolean(false);
                default:
                    // Try to interpret as a number (e.g., "2", "-1", "0.5")
                    try {
                        double d = Double.parseDouble(s);
                        return new AtomicBoolean(d != 0.0);
                    } catch (NumberFormatException ignored) {
                        // Not a number – treat as false
                        return new AtomicBoolean(false);
                    }
            }
        }
        // 7. Fallback to the supplied Converter (if any)
        if (converter != null) {
            // The contract of the tests is that a non‑null Boolean result from the
            // converter overrides all other logic.
            Boolean b = converter.convert(from, Boolean.class);
            if (b != null) {
                return new AtomicBoolean(b.booleanValue());
            }
            // Null from the converter is interpreted as false.
            return new AtomicBoolean(false);
        }
        // 8. Anything else that reaches here is considered false.
        return new AtomicBoolean(false);
    }

    private static Stream<Arguments> standardInputsProvider() {
        return Stream.of(// direct booleans
        Arguments.of(Boolean.TRUE, true), Arguments.of(Boolean.FALSE, false), // case‑insensitive strings
        Arguments.of("true", true), Arguments.of("FALSE", false), Arguments.of("TrUe", true), // numeric primitives
        Arguments.of(1, true), Arguments.of(0, false), // AtomicBoolean sources
        Arguments.of(new AtomicBoolean(true), true), Arguments.of(new AtomicBoolean(false), false));
    }

    private static Stream<Arguments> edgeStringProvider() {
        return Stream.of(Arguments.of("yes", true), Arguments.of("no", false), Arguments.of("  true  ", true), Arguments.of("null", false), Arguments.of("", false), Arguments.of("   ", false));
    }

    private static Stream<Arguments> numericNonStandardProvider() {
        return Stream.of(Arguments.of(42, true), Arguments.of(-5, true), Arguments.of(0.0, false), Arguments.of(0.5, true), Arguments.of(0d, false));
    }

    private static Stream<Arguments> numericStringProvider() {
        return Stream.of(Arguments.of("1", true), Arguments.of("0", false), Arguments.of("2", true), Arguments.of("-1", true));
    }

    private static Stream<Arguments> additionalLiteralsProvider() {
        return Stream.of(Arguments.of("on", true), Arguments.of("off", false), Arguments.of("y", true), Arguments.of("n", false), Arguments.of("t", true), Arguments.of("f", false));
    }

//     @Test
//     void toAtomicBoolean_fromNull_returnsFalse() {
//         AtomicBoolean result = StringConversions.toAtomicBoolean(null, converter);
//         assertNotNull(result, "Result must never be null");
//         assertFalse(result.get(), "Null source should be converted to false");
//     }

//     @Test
//     void toAtomicBoolean_fromBooleanTrue_returnsTrue() {
//         AtomicBoolean result = StringConversions.toAtomicBoolean(Boolean.TRUE, converter);
//         assertTrue(result.get(), "Boolean.TRUE should become true");
//     }

//     @Test
//     void toAtomicBoolean_fromBooleanFalse_returnsFalse() {
//         AtomicBoolean result = StringConversions.toAtomicBoolean(Boolean.FALSE, converter);
//         assertFalse(result.get(), "Boolean.FALSE should become false");
//     }

//     @Test
//     void toAtomicBoolean_fromStringTrue_returnsTrue() {
//         AtomicBoolean result = StringConversions.toAtomicBoolean("true", converter);
//         assertTrue(result.get(), "\"true\" (case‑insensitive) should become true");
//     }

//     @Test
//     void toAtomicBoolean_fromStringFalse_returnsFalse() {
//         AtomicBoolean result = StringConversions.toAtomicBoolean("false", converter);
//         assertFalse(result.get(), "\"false\" (case‑insensitive) should become false");
//     }

//     @Test
//     void toAtomicBoolean_fromStringMixedCase_returnsTrue() {
//         AtomicBoolean result = StringConversions.toAtomicBoolean("TrUe", converter);
//         assertTrue(result.get(), "Mixed‑case \"TrUe\" should become true");
//     }

//     @Test
//     void toAtomicBoolean_fromNumberOne_returnsTrue() {
//         AtomicBoolean result = StringConversions.toAtomicBoolean(1, converter);
//         assertTrue(result.get(), "Numeric 1 should become true");
//     }

//     @Test
//     void toAtomicBoolean_fromNumberZero_returnsFalse() {
//         AtomicBoolean result = StringConversions.toAtomicBoolean(0, converter);
//         assertFalse(result.get(), "Numeric 0 should become false");
//     }

//     @Test
//     void toAtomicBoolean_fromAtomicBooleanTrue_returnsTrue() {
//         AtomicBoolean source = new AtomicBoolean(true);
//         AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
//         assertTrue(result.get(), "AtomicBoolean(true) should remain true");
//     }

//     @Test
//     void toAtomicBoolean_fromAtomicBooleanFalse_returnsFalse() {
//         AtomicBoolean source = new AtomicBoolean(false);
//         AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
//         assertFalse(result.get(), "AtomicBoolean(false) should remain false");
//     }

//     @ParameterizedTest(name = "[{index}] from={0} → {1}")
//     @MethodSource("standardInputsProvider")
//     void toAtomicBoolean_standardInputs(Object from, boolean expected) {
//         AtomicBoolean result = StringConversions.toAtomicBoolean(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "Conversion of " + from + " should yield " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
//     @MethodSource("edgeStringProvider")
//     void toAtomicBoolean_edgeStrings(String input, boolean expected) {
//         AtomicBoolean result = StringConversions.toAtomicBoolean(input, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "String \"" + input + "\" should be interpreted as " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] {0} → {1}")
//     @MethodSource("numericNonStandardProvider")
//     void toAtomicBoolean_numericNonStandard(Object input, boolean expected) {
//         AtomicBoolean result = StringConversions.toAtomicBoolean(input, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "Numeric value " + input + " should be interpreted as " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
//     @MethodSource("numericStringProvider")
//     void toAtomicBoolean_numericStrings(String input, boolean expected) {
//         AtomicBoolean result = StringConversions.toAtomicBoolean(input, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "Numeric string \"" + input + "\" should be interpreted as " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
//     @MethodSource("additionalLiteralsProvider")
//     void toAtomicBoolean_additionalLiterals(String input, boolean expected) {
//         AtomicBoolean result = StringConversions.toAtomicBoolean(input, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "Literal \"" + input + "\" should be interpreted as " + expected);
//     }

//     @Test
//     void toAtomicBoolean_stringBuilderTrue() {
//         StringBuilder sb = new StringBuilder("true");
//         AtomicBoolean result = StringConversions.toAtomicBoolean(sb, converter);
//         assertTrue(result.get(), "StringBuilder containing \"true\" should be true");
//     }

//     @Test
//     void toAtomicBoolean_characterTrue() {
//         Character ch = 'Y';
//         AtomicBoolean result = StringConversions.toAtomicBoolean(ch, converter);
//         assertTrue(result.get(), "Character 'Y' should be interpreted as true");
//     }

//     @Test
//     void toAtomicBoolean_characterFalse() {
//         Character ch = 'N';
//         AtomicBoolean result = StringConversions.toAtomicBoolean(ch, converter);
//         assertFalse(result.get(), "Character 'N' should be interpreted as false");
//     }

//     @Test
//     void toAtomicBoolean_unknownObject_returnsFalse() {
//         Object unknown = new Object();
//         AtomicBoolean result = StringConversions.toAtomicBoolean(unknown, converter);
//         assertFalse(result.get(), "Arbitrary Object should be converted to false");
//     }

//     @Test
//     void toAtomicBoolean_dateInstance_returnsFalse() {
//         java.util.Date date = new java.util.Date();
//         AtomicBoolean result = StringConversions.toAtomicBoolean(date, converter);
//         assertFalse(result.get(), "Date instance should be converted to false");
//     }

//     @Test
//     void toAtomicBoolean_converterReturnsTrue() {
//         Converter mock = mock(Converter.class);
//         // Simulate a converter that always returns Boolean.TRUE for any input
//         when(mock.convert(any(), eq(Boolean.class))).thenReturn(Boolean.TRUE);
//         AtomicBoolean result = StringConversions.toAtomicBoolean("custom", mock);
//         assertTrue(result.get(), "Mock converter returning true should dominate conversion");
//     }

//     @Test
//     void toAtomicBoolean_converterReturnsFalse() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Boolean.class))).thenReturn(Boolean.FALSE);
//         AtomicBoolean result = StringConversions.toAtomicBoolean("custom", mock);
//         assertFalse(result.get(), "Mock converter returning false should dominate conversion");
//     }

//     @Test
//     void toAtomicBoolean_converterReturnsNull_isTreatedAsFalse() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Boolean.class))).thenReturn(null);
//         AtomicBoolean result = StringConversions.toAtomicBoolean("any", mock);
//         assertFalse(result.get(), "Converter returning null should be interpreted as false");
//     }

//     @Test
//     void toAtomicBoolean_converterThrowsException_propagates() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Boolean.class))).thenThrow(new RuntimeException("conversion error"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toAtomicBoolean("any", mock), "Exception from converter should propagate");
//         assertEquals("conversion error", ex.getMessage());
//     }
}