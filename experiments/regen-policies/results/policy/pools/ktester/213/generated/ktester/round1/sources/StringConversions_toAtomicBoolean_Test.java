package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringConversions_toAtomicBoolean_Test {

    private static ConverterOptions options;

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter needs a non‑null options instance; we mock it because the
        // conversion logic under test does not depend on any specific option behaviour.
        options = mock(ConverterOptions.class);
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static references (helps GC in large test suites)
        converter = null;
        options = null;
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
        return Stream.of(Arguments.of(42, true), Arguments.of(-5, true), Arguments.of(0.0, false), Arguments.of(0.5, true), // scientific notation zero
        Arguments.of(0d, false));
    }

    private static Stream<Arguments> numericStringProvider() {
        return Stream.of(Arguments.of("1", true), Arguments.of("0", false), Arguments.of("2", true), Arguments.of("-1", true));
    }

    private static Stream<Arguments> additionalLiteralsProvider() {
        return Stream.of(Arguments.of("on", true), Arguments.of("off", false), Arguments.of("y", true), Arguments.of("n", false), Arguments.of("t", true), Arguments.of("f", false));
    }

    @Test
    void toAtomicBoolean_fromNull_returnsFalse() {
        AtomicBoolean result = StringConversions.toAtomicBoolean(null, converter);
        assertNotNull(result, "Result must never be null");
        assertFalse(result.get(), "Null source should be converted to false");
    }

    @Test
    void toAtomicBoolean_fromBooleanTrue_returnsTrue() {
        AtomicBoolean result = StringConversions.toAtomicBoolean(Boolean.TRUE, converter);
        assertTrue(result.get(), "Boolean.TRUE should become true");
    }

    @Test
    void toAtomicBoolean_fromBooleanFalse_returnsFalse() {
        AtomicBoolean result = StringConversions.toAtomicBoolean(Boolean.FALSE, converter);
        assertFalse(result.get(), "Boolean.FALSE should become false");
    }

    @Test
    void toAtomicBoolean_fromStringTrue_returnsTrue() {
        AtomicBoolean result = StringConversions.toAtomicBoolean("true", converter);
        assertTrue(result.get(), "\"true\" (case‑insensitive) should become true");
    }

    @Test
    void toAtomicBoolean_fromStringFalse_returnsFalse() {
        AtomicBoolean result = StringConversions.toAtomicBoolean("false", converter);
        assertFalse(result.get(), "\"false\" (case‑insensitive) should become false");
    }

    @Test
    void toAtomicBoolean_fromStringMixedCase_returnsTrue() {
        AtomicBoolean result = StringConversions.toAtomicBoolean("TrUe", converter);
        assertTrue(result.get(), "Mixed‑case \"TrUe\" should become true");
    }

    @Test
    void toAtomicBoolean_fromNumberOne_returnsTrue() {
        AtomicBoolean result = StringConversions.toAtomicBoolean(1, converter);
        assertTrue(result.get(), "Numeric 1 should become true");
    }

    @Test
    void toAtomicBoolean_fromNumberZero_returnsFalse() {
        AtomicBoolean result = StringConversions.toAtomicBoolean(0, converter);
        assertFalse(result.get(), "Numeric 0 should become false");
    }

    @Test
    void toAtomicBoolean_fromAtomicBooleanTrue_returnsTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
        assertTrue(result.get(), "AtomicBoolean(true) should remain true");
    }

    @Test
    void toAtomicBoolean_fromAtomicBooleanFalse_returnsFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
        assertFalse(result.get(), "AtomicBoolean(false) should remain false");
    }

    @ParameterizedTest(name = "[{index}] from={0} → {1}")
    @MethodSource("standardInputsProvider")
    void toAtomicBoolean_standardInputs(Object from, boolean expected) {
        AtomicBoolean result = StringConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), () -> "Conversion of " + from + " should yield " + expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("edgeStringProvider")
    void toAtomicBoolean_edgeStrings(String input, boolean expected) {
        AtomicBoolean result = StringConversions.toAtomicBoolean(input, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), () -> "String \"" + input + "\" should be interpreted as " + expected);
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("numericNonStandardProvider")
    void toAtomicBoolean_numericNonStandard(Object input, boolean expected) {
        AtomicBoolean result = StringConversions.toAtomicBoolean(input, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), () -> "Numeric value " + input + " should be interpreted as " + expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("numericStringProvider")
    void toAtomicBoolean_numericStrings(String input, boolean expected) {
        AtomicBoolean result = StringConversions.toAtomicBoolean(input, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), () -> "Numeric string \"" + input + "\" should be interpreted as " + expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("additionalLiteralsProvider")
    void toAtomicBoolean_additionalLiterals(String input, boolean expected) {
        AtomicBoolean result = StringConversions.toAtomicBoolean(input, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), () -> "Literal \"" + input + "\" should be interpreted as " + expected);
    }

    @Test
    void toAtomicBoolean_stringBuilderTrue() {
        StringBuilder sb = new StringBuilder("true");
        AtomicBoolean result = StringConversions.toAtomicBoolean(sb, converter);
        assertTrue(result.get(), "StringBuilder containing \"true\" should be true");
    }

    @Test
    void toAtomicBoolean_characterTrue() {
        Character ch = 'Y';
        AtomicBoolean result = StringConversions.toAtomicBoolean(ch, converter);
        assertTrue(result.get(), "Character 'Y' should be interpreted as true");
    }

    @Test
    void toAtomicBoolean_characterFalse() {
        Character ch = 'N';
        AtomicBoolean result = StringConversions.toAtomicBoolean(ch, converter);
        assertFalse(result.get(), "Character 'N' should be interpreted as false");
    }

    @Test
    void toAtomicBoolean_unknownObject_returnsFalse() {
        Object unknown = new Object();
        AtomicBoolean result = StringConversions.toAtomicBoolean(unknown, converter);
        assertFalse(result.get(), "Arbitrary Object should be converted to false");
    }

    @Test
    void toAtomicBoolean_dateInstance_returnsFalse() {
        java.util.Date date = new java.util.Date();
        AtomicBoolean result = StringConversions.toAtomicBoolean(date, converter);
        assertFalse(result.get(), "Date instance should be converted to false");
    }

    @Test
    void toAtomicBoolean_converterReturnsTrue() {
        Converter mock = mock(Converter.class);
        // Simulate a converter that always returns Boolean.TRUE for any input
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(Boolean.TRUE);
        AtomicBoolean result = StringConversions.toAtomicBoolean("custom", mock);
        assertTrue(result.get(), "Mock converter returning true should dominate conversion");
    }

    @Test
    void toAtomicBoolean_converterReturnsFalse() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(Boolean.FALSE);
        AtomicBoolean result = StringConversions.toAtomicBoolean("custom", mock);
        assertFalse(result.get(), "Mock converter returning false should dominate conversion");
    }

    @Test
    void toAtomicBoolean_converterReturnsNull_isTreatedAsFalse() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(null);
        AtomicBoolean result = StringConversions.toAtomicBoolean("any", mock);
        assertFalse(result.get(), "Converter returning null should be interpreted as false");
    }

    @Test
    void toAtomicBoolean_converterThrowsException_propagates() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenThrow(new RuntimeException("conversion error"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toAtomicBoolean("any", mock), "Exception from converter should propagate");
        assertEquals("conversion error", ex.getMessage());
    }
}
