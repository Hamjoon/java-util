package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringConversions_toBoolean_Test {

    /**
     * Shared mock Converter – the method under test does not use it, but we verify that.
     */
    private static Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock Converter that can be reused across tests.
        mockConverter = mock(Converter.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock interactions before each test to keep verification clean.
        reset(mockConverter);
    }

    private static Stream<Arguments> provideTrueCases() {
        return Stream.of(Arguments.of("Exact match \"true\"", "true"), Arguments.of("Exact match \"TRUE\" (case‑insensitive)", "TRUE"), Arguments.of("Mixed case \"TrUe\"", "TrUe"), Arguments.of("Single‑letter lower‑case \"t\"", "t"), Arguments.of("Single‑letter upper‑case \"T\"", "T"), Arguments.of("Numeric true literal \"1\"", "1"), Arguments.of("Letter y lower‑case \"y\"", "y"), Arguments.of("Letter Y upper‑case \"Y\"", "Y"), Arguments.of("Quoted true literal \"\\\"true\\\"\"", "\"true\""), Arguments.of("Quoted true literal upper‑case \"\\\"TRUE\\\"\"", "\"TRUE\""));
    }

    private static Stream<Arguments> provideFalseCases() {
        return Stream.of(Arguments.of("Upper‑case false literal \"FALSE\"", "FALSE"), Arguments.of("Capitalised false literal \"False\"", "False"), Arguments.of("Empty string", ""), Arguments.of("Zero literal \"0\"", "0"), Arguments.of("String \"yes\" (not single‑letter y)", "yes"), Arguments.of("String with surrounding whitespace \" true \"", " true "), Arguments.of("Mismatched quote \"\\\"true\" (missing closing)", "\"true"));
    }

    @Test
    void toBoolean_trueLiteral_returnsTrue() {
        assertTrue(StringConversions.toBoolean("true", mockConverter));
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBoolean_falseLiteral_returnsFalse() {
        assertFalse(StringConversions.toBoolean("false", mockConverter));
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBoolean_trueIgnoreCase_returnsTrue() {
        assertTrue(StringConversions.toBoolean("TRUE", mockConverter));
        assertTrue(StringConversions.toBoolean("TrUe", mockConverter));
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBoolean_singleLetterTrue_returnsTrue() {
        assertTrue(StringConversions.toBoolean("t", mockConverter));
        assertTrue(StringConversions.toBoolean("T", mockConverter));
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBoolean_oneString_returnsTrue() {
        assertTrue(StringConversions.toBoolean("1", mockConverter));
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBoolean_yLetter_returnsTrue() {
        assertTrue(StringConversions.toBoolean("y", mockConverter));
        assertTrue(StringConversions.toBoolean("Y", mockConverter));
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBoolean_quotedTrue_returnsTrue() {
        assertTrue(StringConversions.toBoolean("\"true\"", mockConverter));
        assertTrue(StringConversions.toBoolean("\"TRUE\"", mockConverter));
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBoolean_unrecognizedString_returnsFalse() {
        List<String> notTrue = List.of("yes", "no", "falsee", "0", "", "  ", "tru", "f", "null", "Truee");
        for (String s : notTrue) {
            assertFalse(StringConversions.toBoolean(s, mockConverter), "Expected false for input: [" + s + "]");
        }
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBoolean_nullInput_throwsNPE() {
        // The implementation casts the argument to String, so a null leads to NPE.
        assertThrows(NullPointerException.class, () -> StringConversions.toBoolean(null, mockConverter));
        // The method never reaches the converter, so no interaction.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBoolean_nonStringInput_throwsClassCastException() {
        // Passing an Integer forces the (String) cast to fail.
        assertThrows(ClassCastException.class, () -> StringConversions.toBoolean(123, mockConverter));
        verifyNoInteractions(mockConverter);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideTrueCases")
    void toBoolean_parameterizedTrueCases(String description, String input) {
        assertTrue(StringConversions.toBoolean(input, mockConverter), description);
        verifyNoInteractions(mockConverter);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideFalseCases")
    void toBoolean_parameterizedFalseCases(String description, String input) {
        assertFalse(StringConversions.toBoolean(input, mockConverter), description);
        verifyNoInteractions(mockConverter);
    }
}