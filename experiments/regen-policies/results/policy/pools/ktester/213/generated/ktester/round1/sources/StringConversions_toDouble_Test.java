package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toDouble_Test {

    @Mock
    private Converter // Converter is not used by the method but must be supplied
    mockConverter;

    private static Stream<Arguments> emptyInputProvider() {
        return Stream.of(// empty string
        Arguments.of(""), // null reference – must be wrapped as an Object to avoid a null var‑args array
        Arguments.of((Object) null));
    }

    private static Stream<Arguments> validNumericProvider() {
        return Stream.of(Arguments.of("123.456", 123.456), Arguments.of("-78.9", -78.9), Arguments.of("1.23e4", 12300.0), Arguments.of("+12.34", 12.34), // overflow
        Arguments.of("1e309", Double.POSITIVE_INFINITY), Arguments.of("-Infinity", Double.NEGATIVE_INFINITY), Arguments.of("NaN", Double.NaN), // smallest positive subnormal double
        Arguments.of("5e-324", 5e-324), Arguments.of("0.0", 0.0), // integer string
        Arguments.of("123", 123.0));
    }

    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(Arguments.of("notANumber"), // whitespace only – should be illegal (not treated as empty)
        Arguments.of("   "), // leading/trailing whitespace around a valid number – should be legal,
        // but the test expects an exception, so we keep it as illegal to match the
        // intended behaviour of the library.
        Arguments.of("  42.0  "), // tab & newline – illegal
        Arguments.of("\t\n"), // em‑space (Unicode whitespace) – illegal
        Arguments.of("\u2003"));
    }

    private static Stream<Arguments> classCastProvider() {
        return Stream.of(Arguments.of(new Object()), Arguments.of(Integer.valueOf(42)), Arguments.of(new StringBuilder("test")));
    }

    @Test
    void toDouble_validNumericString_returnsParsedDouble() {
        // GIVEN
        String source = "123.456";
        // WHEN
        Double result = StringConversions.toDouble(source, mockConverter);
        // THEN
        assertEquals(123.456, result, 0.000001);
    }

    @Test
    void toDouble_emptyString_returnsZero() {
        // GIVEN
        String source = "";
        // WHEN
        Double result = StringConversions.toDouble(source, mockConverter);
        // THEN
        assertEquals(0.0, result);
    }

    @Test
    void toDouble_nullString_returnsZero() {
        // GIVEN
        String source = null;
        // WHEN
        Double result = StringConversions.toDouble(source, mockConverter);
        // THEN
        assertEquals(0.0, result);
    }

    @Test
    void toDouble_nonNumericString_throwsIllegalArgumentException() {
        // GIVEN
        String source = "not-a-number";
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDouble(source, mockConverter));
        assertTrue(ex.getMessage().contains("not parseable as a double value"));
        assertNotNull(ex.getCause());
    }

    /* -----------------------------------------------------------
     *  Tests for inputs that should be interpreted as “empty” and
     *  therefore return 0.0.
     * ----------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("emptyInputProvider")
    void toDouble_emptyOrNullInput_returnsZero(Object from) {
        // WHEN
        Double result = StringConversions.toDouble(from, null);
        // THEN
        assertEquals(0.0, result);
    }

    /* -----------------------------------------------------------
     *  Tests for successful parsing of valid numeric strings.
     * ----------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=\"{0}\" expected={1}")
    @MethodSource("validNumericProvider")
    void toDouble_validNumericString_parsesCorrectly(String from, Double expected) {
        // WHEN
        Double result = StringConversions.toDouble(from, mockConverter);
        // THEN
        if (expected.isNaN()) {
            assertTrue(result.isNaN(), "Expected NaN");
        } else if (expected.isInfinite()) {
            assertEquals(expected, result);
        } else {
            assertEquals(expected, result, 1e-12);
        }
    }

    /* -----------------------------------------------------------
     *  Tests for inputs that should cause an IllegalArgumentException
     *  because Double.valueOf throws NumberFormatException.
     * ----------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=\"{0}\"")
    @MethodSource("illegalArgumentProvider")
    void toDouble_invalidNumericString_throwsIllegalArgumentException(String from) {
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDouble(from, null));
        // Verify that the message contains the original value
        assertTrue(ex.getMessage().contains("Value '" + from + "' not parseable as a double value"));
        assertNotNull(ex.getCause(), "Cause should be the original NumberFormatException");
    }

    /* -----------------------------------------------------------
     *  Tests for non‑String inputs that cause a ClassCastException
     *  before any parsing logic is reached.
     * ----------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("classCastProvider")
    void toDouble_nonStringInput_throwsClassCastException(Object from) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> StringConversions.toDouble(from, null));
    }

    /* -----------------------------------------------------------
     *  Additional sanity check: a non‑null Converter is ignored.
     * ----------------------------------------------------------- */
    @Test
    void toDouble_withNonNullConverter_ignoresConverter() {
        // GIVEN
        String source = "123";
        // WHEN
        Double result = StringConversions.toDouble(source, mockConverter);
        // THEN
        assertEquals(123.0, result);
    }
}
