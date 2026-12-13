package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringConversions_toBigDecimal_Test {

    @Mock
    private Converter // not used by the method but required for the signature
    mockConverter;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito session.
        mocks.close();
    }

    private static Stream<Arguments> validNumberProvider() {
        return Stream.of(// simple decimal
        Arguments.of("123.45", new BigDecimal("123.45")), // negative integer
        Arguments.of("-9876543210", new BigDecimal("-9876543210")), // zero
        Arguments.of("0", BigDecimal.ZERO), // very large integer
        Arguments.of("9999999999999999999999999999", new BigDecimal("9999999999999999999999999999")), // explicit plus sign
        Arguments.of("+123.45", new BigDecimal("+123.45")), // lower‑case scientific notation
        Arguments.of("1.23e4", new BigDecimal("1.23e4")), // upper‑case scientific notation with negative exponent
        Arguments.of("1.23E-4", new BigDecimal("1.23E-4")), // leading and trailing zeros
        Arguments.of("0000123.4500", new BigDecimal("0000123.4500")), // decimal without leading digit
        Arguments.of(".5", new BigDecimal(".5")), // decimal without trailing digit
        Arguments.of("5.", new BigDecimal("5.")));
    }

    private static Stream<Arguments> invalidNumberProvider() {
        return Stream.of(Arguments.of("abc"), Arguments.of("12.34.56"), // leading whitespace
        Arguments.of("  10"), // trailing whitespace
        Arguments.of("10 "), // sign alone
        Arguments.of("-"), // underscore not allowed
        Arguments.of("1_000"), // only whitespace (not empty)
        Arguments.of("   "));
    }

    private static Stream<Arguments> nonStringProvider() {
        return Stream.of(Arguments.of(123, Integer.class), Arguments.of(true, Boolean.class), Arguments.of(new StringBuilder("123"), StringBuilder.class), Arguments.of(new Object(), Object.class));
    }

    @Test
    void toBigDecimal_EmptyString_ReturnsZero() {
        // GIVEN
        String empty = "";
        // WHEN
        BigDecimal result = StringConversions.toBigDecimal(empty, mockConverter);
        // THEN
        assertEquals(BigDecimal.ZERO, result, "Empty string should be converted to BigDecimal.ZERO");
    }

    @Test
    void toBigDecimal_NullString_ReturnsZero() {
        // GIVEN
        String nullStr = null;
        // WHEN
        BigDecimal result = StringConversions.toBigDecimal(nullStr, mockConverter);
        // THEN
        assertEquals(BigDecimal.ZERO, result, "Null string should be treated as empty and return BigDecimal.ZERO");
    }

    @Test
    void toBigDecimal_ValidNumberString_ReturnsCorrectBigDecimal() {
        // GIVEN
        String number = "12345.6789";
        BigDecimal expected = new BigDecimal(number);
        // WHEN
        BigDecimal result = StringConversions.toBigDecimal(number, mockConverter);
        // THEN
        assertEquals(expected, result, "The method should correctly parse a valid numeric string");
    }

    @Test
    void toBigDecimal_InvalidNumberString_ThrowsIllegalArgumentException() {
        // GIVEN
        String badNumber = "12.34.56";
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toBigDecimal(badNumber, mockConverter), "An invalid numeric string should cause IllegalArgumentException");
        // Verify that the cause is a NumberFormatException and the message contains the original value.
        assertTrue(ex.getCause() instanceof NumberFormatException, "Cause of the IllegalArgumentException should be NumberFormatException");
        assertTrue(ex.getMessage().contains(badNumber), "Exception message should contain the offending value");
    }

    @Test
    void toBigDecimal_NonStringObject_ThrowsClassCastException() {
        // GIVEN
        // Integer, not a String
        Object notAString = 12345;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> StringConversions.toBigDecimal(notAString, mockConverter), "Passing a non‑String object should result in a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → expected={1}")
    @MethodSource("validNumberProvider")
    void toBigDecimal_ValidNumbers_ReturnsExpected(String input, BigDecimal expected) {
        // WHEN
        BigDecimal result = StringConversions.toBigDecimal(input, mockConverter);
        // THEN
        assertEquals(0, expected.compareTo(result), () -> "Expected BigDecimal value " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" → IllegalArgumentException")
    @MethodSource("invalidNumberProvider")
    void toBigDecimal_InvalidNumbers_ThrowsIllegalArgumentException(String input) {
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toBigDecimal(input, mockConverter), () -> "Input \"" + input + "\" should cause IllegalArgumentException");
        // Verify that the cause is a NumberFormatException and the message contains the original value.
        assertTrue(ex.getCause() instanceof NumberFormatException, "Cause of the IllegalArgumentException should be NumberFormatException");
        assertTrue(ex.getMessage().contains(input), "Exception message should contain the offending value");
    }

    @ParameterizedTest(name = "[{index}] from={0} (type {1}) → ClassCastException")
    @MethodSource("nonStringProvider")
    void toBigDecimal_NonStringInputs_ThrowClassCastException(Object input, Class<?> type) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> StringConversions.toBigDecimal(input, mockConverter), () -> "Passing a non‑String (" + type.getSimpleName() + ") should throw ClassCastException");
    }
}
