package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toBoolean_Test {

    @Mock
    private Converter // mock – no behavior needed
    converter;

    static Stream<Arguments> exactTrueLiterals() {
        return Stream.of(// case‑sensitive exact match
        arguments("true"));
    }

    static Stream<Arguments> exactFalseLiterals() {
        return Stream.of(// case‑sensitive exact match
        arguments("false"));
    }

    static Stream<Arguments> caseInsensitiveTrueValues() {
        return Stream.of(arguments("TRUE"), arguments("t"), arguments("T"), arguments("y"), arguments("Y"), arguments("1"), arguments("\"true\""), arguments("\"TRUE\""), arguments("\"True\""), arguments("\"TRUE\""));
    }

    static Stream<Arguments> nonTrueValues() {
        return Stream.of(// generic non‑true strings
        arguments("no"), arguments("maybe"), arguments("nottrue"), arguments("yes"), arguments("on"), // false literal variations (case‑sensitive false only matches exact "false")
        arguments("FALSE"), arguments("False"), arguments("false "), arguments(" false"), // whitespace only or surrounding spaces
        arguments(" true"), arguments("true "), arguments("   "), // empty and numeric strings other than "1"
        arguments(""), arguments("0"), arguments("2"), // other unrelated words
        arguments("random"));
    }

    static Stream<Arguments> whitespaceValues() {
        return Stream.of(arguments(" true"), arguments("true "), arguments("   "));
    }

    static Stream<Arguments> emptyAndNumericValues() {
        return Stream.of(arguments(""), arguments("0"), arguments("2"));
    }

    static Stream<Arguments> quotedTrueValues() {
        return Stream.of(arguments("\"true\""), arguments("\"TRUE\""), arguments("\"True\""), arguments("\"TRUE\""));
    }

    static Stream<Arguments> converterIgnoredValues() {
        return Stream.of(arguments("true", true), arguments("false", false));
    }

    static Stream<Arguments> exceptionCases() {
        return Stream.of(// Null input causes NPE because of the unchecked cast to String
        arguments(null, NullPointerException.class), // Non‑String input causes ClassCastException on the cast
        arguments(12345, ClassCastException.class));
    }

    @Test
    void shouldReturnTrueForExactTrue() {
        assertTrue(StringConversions.toBoolean("true", converter));
    }

    @Test
    void shouldReturnTrueForExactTrueCaseInsensitive() {
        assertTrue(StringConversions.toBoolean("TRUE", converter));
    }

    @Test
    void shouldReturnTrueForSingleLetterT() {
        assertTrue(StringConversions.toBoolean("t", converter));
    }

    @Test
    void shouldReturnTrueForSingleLetterTUpperCase() {
        assertTrue(StringConversions.toBoolean("T", converter));
    }

    @Test
    void shouldReturnTrueForNumericOne() {
        assertTrue(StringConversions.toBoolean("1", converter));
    }

    @Test
    void shouldReturnTrueForLetterY() {
        assertTrue(StringConversions.toBoolean("y", converter));
    }

    @Test
    void shouldReturnTrueForLetterYUpperCase() {
        assertTrue(StringConversions.toBoolean("Y", converter));
    }

    @Test
    void shouldReturnTrueForQuotedTrue() {
        assertTrue(StringConversions.toBoolean("\"true\"", converter));
    }

    @Test
    void shouldReturnTrueForQuotedTrueCaseInsensitive() {
        assertTrue(StringConversions.toBoolean("\"TRUE\"", converter));
    }

    @Test
    void shouldReturnFalseForExactFalse() {
        assertFalse(StringConversions.toBoolean("false", converter));
    }

    @Test
    void shouldReturnFalseForExactFalseCaseInsensitive() {
        assertFalse(StringConversions.toBoolean("FALSE", converter));
    }

    @Test
    void shouldReturnFalseForUnrelatedString() {
        assertFalse(StringConversions.toBoolean("maybe", converter));
    }

    @Test
    void shouldReturnFalseForNumericZero() {
        assertFalse(StringConversions.toBoolean("0", converter));
    }

    @Test
    void shouldReturnFalseForEmptyString() {
        assertFalse(StringConversions.toBoolean("", converter));
    }

    @Test
    void shouldReturnFalseForStringWithSpaces() {
        assertFalse(StringConversions.toBoolean(" true ", converter));
    }

    @Test
    void shouldReturnFalseForNullStringThrowsNPE() {
        // The method casts the input to String without a null‑check, so a NPE is expected.
        assertThrows(NullPointerException.class, () -> StringConversions.toBoolean(null, converter));
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → true")
    @MethodSource("exactTrueLiterals")
    void shouldReturnTrueForExactTrueLiterals(Object from) {
        assertTrue(StringConversions.toBoolean(from, converter), () -> "Expected true for input: " + from);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → false")
    @MethodSource("exactFalseLiterals")
    void shouldReturnFalseForExactFalseLiterals(Object from) {
        assertFalse(StringConversions.toBoolean(from, converter), () -> "Expected false for input: " + from);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → true")
    @MethodSource("caseInsensitiveTrueValues")
    void shouldReturnTrueForCaseInsensitiveTrueEquivalents(Object from) {
        assertTrue(StringConversions.toBoolean(from, converter), () -> "Expected true for input: " + from);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → false")
    @MethodSource("nonTrueValues")
    void shouldReturnFalseForNonTrueValues(Object from) {
        assertFalse(StringConversions.toBoolean(from, converter), () -> "Expected false for input: " + from);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → false (whitespace)")
    @MethodSource("whitespaceValues")
    void shouldReturnFalseForWhitespaceStrings(Object from) {
        assertFalse(StringConversions.toBoolean(from, converter), () -> "Expected false for whitespace input: " + from);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → false (numeric/empty)")
    @MethodSource("emptyAndNumericValues")
    void shouldReturnFalseForEmptyAndNonTrueNumericStrings(Object from) {
        assertFalse(StringConversions.toBoolean(from, converter), () -> "Expected false for input: " + from);
    }

    @ParameterizedTest(name = "[{index}] from={0} → true (quoted)")
    @MethodSource("quotedTrueValues")
    void shouldReturnTrueForQuotedTrueStrings(Object from) {
        assertTrue(StringConversions.toBoolean(from, converter), () -> "Expected true for quoted input: " + from);
    }

    @ParameterizedTest(name = "[{index}] from={0} with dummy converter → {1}")
    @MethodSource("converterIgnoredValues")
    void shouldIgnoreConverterArgument(Object from, Boolean expected) {
        // Using the same mock – the implementation never touches it.
        assertEquals(expected, StringConversions.toBoolean(from, converter), () -> "Converter argument should be ignored for input: " + from);
    }

    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("exceptionCases")
    void shouldThrowForInvalidInput(Object from, Class<? extends Throwable> exception) {
        assertThrows(exception, () -> StringConversions.toBoolean(from, converter), () -> "Expected " + exception.getSimpleName() + " for input: " + from);
    }
}
