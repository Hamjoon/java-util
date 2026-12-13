package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.HashMap;
import java.util.stream.Stream;
import static org.mockito.Mockito.reset;

@ExtendWith(MockitoExtension.class)
class StringConversions_toBoolean_Test {

    /**
     * The {@link Converter} instance required by the method signature.
     *  It is not used by {@code toBoolean}, but we provide a mock to satisfy the contract.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Dummy implementation of {@link Converter} used in parameterised tests.
     * The real {@code Converter} class is a concrete class, not an interface,
     * so we extend it rather than implement it.
     */
//     private static class DummyConverter extends Converter {
        // No additional behaviour is required for the current tests.
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        // (MockitoExtension already resets mocks, but we do it explicitly for clarity.)
        reset(mockConverter);
    }

    private static Stream<Arguments> trueValuesProvider() {
        return Stream.of(// exact literals
        Arguments.of("true", null), Arguments.of("TRUE", null), // single‑letter shortcuts
        Arguments.of("t", null), Arguments.of("T", null), // numeric true
        Arguments.of("1", null), // yes‑letter
        Arguments.of("y", null), Arguments.of("Y", null), // quoted true (case‑insensitive)
        Arguments.of("\"true\"", null), Arguments.of("\"TRUE\"", null), // mixed‑case true (covers equalsIgnoreCase)
        Arguments.of("TrUe", null), // same values but with a non‑null converter to prove it is ignored
        Arguments.of("t", realConverter()));
    }

    private static Stream<Arguments> falseValuesProvider() {
        return Stream.of(// explicit false literals
        Arguments.of("false", null), Arguments.of("FALSE", null), Arguments.of("False", null), // other characters / strings
        Arguments.of("no", null), Arguments.of("n", null), Arguments.of("0", null), Arguments.of("", null), // single space
        Arguments.of(" ", null), // leading whitespace
        Arguments.of(" true", null), // trailing whitespace
        Arguments.of("true ", null), // quoted true with trailing space
        Arguments.of("\"true\" ", null), // full word “yes” is not recognised
        Arguments.of("yes", null), // lone “f” is not a true token
        Arguments.of("f", null), // null source – should return false (no NPE)
        Arguments.of(null, null));
    }

    private static Stream<Arguments> classCastExceptionProvider() {
        return Stream.of(// primitive wrapper (not a String)
        Arguments.of(5, null), // Boolean object
        Arguments.of(Boolean.TRUE, null), // StringBuilder (implements CharSequence but not String)
        Arguments.of(new StringBuilder("true"), null), // StringBuffer
        Arguments.of(new StringBuffer("true"), null), // int array
        Arguments.of(new int[] { 1, 2, 3 }, null), // java.util.Date
        Arguments.of(new Date(), null), // generic Object
        Arguments.of(new Object(), null), // HashMap
        Arguments.of(new HashMap<>(), null), // StringBuilder with non‑null converter (still should throw)
        Arguments.of(new StringBuilder("true"), realConverter()));
    }

    /**
     * Helper that creates a real {@link Converter} instance.
     * The {@link Converter} class is {@code final} and requires a {@link ConverterOptions}
     * argument, so we cannot subclass it.  Instead we instantiate a genuine instance
     * with default options for the few test cases that need a non‑null converter.
     */
    private static Converter realConverter() {
        return new Converter(new ConverterOptions() {
        });
    }

    @Test
    void toBoolean_trueLiteral() {
        assertTrue(StringConversions.toBoolean("true", mockConverter));
    }

    @Test
    void toBoolean_trueLiteralCaseInsensitive() {
        assertTrue(StringConversions.toBoolean("TRUE", mockConverter));
    }

    @Test
    void toBoolean_singleLetterT() {
        assertTrue(StringConversions.toBoolean("t", mockConverter));
    }

    @Test
    void toBoolean_singleLetterT_CaseInsensitive() {
        assertTrue(StringConversions.toBoolean("T", mockConverter));
    }

    @Test
    void toBoolean_one() {
        assertTrue(StringConversions.toBoolean("1", mockConverter));
    }

    @Test
    void toBoolean_yesLetterY() {
        assertTrue(StringConversions.toBoolean("y", mockConverter));
    }

    @Test
    void toBoolean_yesLetterY_CaseInsensitive() {
        assertTrue(StringConversions.toBoolean("Y", mockConverter));
    }

    @Test
    void toBoolean_quotedTrue() {
        assertTrue(StringConversions.toBoolean("\"true\"", mockConverter));
    }

    @Test
    void toBoolean_quotedTrueCaseInsensitive() {
        assertTrue(StringConversions.toBoolean("\"TRUE\"", mockConverter));
    }

    @Test
    void toBoolean_falseLiteral() {
        assertFalse(StringConversions.toBoolean("false", mockConverter));
    }

    @Test
    void toBoolean_falseLiteralCaseInsensitive() {
        assertFalse(StringConversions.toBoolean("FALSE", mockConverter));
    }

    @Test
    void toBoolean_randomString() {
        assertFalse(StringConversions.toBoolean("random", mockConverter));
    }

    @Test
    void toBoolean_zero() {
        assertFalse(StringConversions.toBoolean("0", mockConverter));
    }

    @Test
    void toBoolean_no() {
        assertFalse(StringConversions.toBoolean("no", mockConverter));
    }

    @Test
    void toBoolean_emptyString() {
        assertFalse(StringConversions.toBoolean("", mockConverter));
    }

    @Test
    void toBoolean_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> StringConversions.toBoolean(null, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] true value: \"{0}\"")
    @MethodSource("trueValuesProvider")
    void toBoolean_trueValues(String input, Converter converter) {
        assertTrue(StringConversions.toBoolean(input, converter), () -> "Expected true for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] false value: \"{0}\"")
    @MethodSource("falseValuesProvider")
    void toBoolean_falseValues(String input, Converter converter) {
        assertFalse(StringConversions.toBoolean(input, converter), () -> "Expected false for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] non‑String input class: {0}")
    @MethodSource("classCastExceptionProvider")
    void toBoolean_nonStringInputs(Object input, Converter converter) {
        assertThrows(ClassCastException.class, () -> StringConversions.toBoolean(input, converter), () -> "Expected ClassCastException for input of type " + (input == null ? "null" : input.getClass()));
    }
}