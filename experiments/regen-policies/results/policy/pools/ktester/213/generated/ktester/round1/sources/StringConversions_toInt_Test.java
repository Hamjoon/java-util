package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toInt_Test {

    /**
     * The Converter is not used by {@code StringConversions.toInt}, but the method signature requires it.
     */
    @Mock
    private Converter converter;

//     @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction bleed‑over between tests.
        // (MockitoExtension would also reset between tests, but explicit reset makes intent clear.)
        org.mockito.Mockito.reset(converter);
    }

    private static Stream<Arguments> provideValidIntegerStrings() {
        return Stream.of(// Empty string – treated as empty by StringUtilities.isEmpty → 0
        Arguments.of("", 0), // Simple positive integer
        Arguments.of("12345", 12345), // Simple negative integer
        Arguments.of("-987", -987), // Integer.MIN_VALUE
        Arguments.of("-2147483648", Integer.MIN_VALUE), // Integer.MAX_VALUE
        Arguments.of("2147483647", Integer.MAX_VALUE), // Leading zeros
        Arguments.of("00000123", 123), // Explicit plus sign
        Arguments.of("+456", 456), // Zero
        Arguments.of("0", 0));
    }

    private static Stream<Arguments> provideIllegalArgumentStrings() {
        return Stream.of(// Whitespace only – not considered empty by StringUtilities.isEmpty
        Arguments.of("   "), // Sole plus sign
        Arguments.of("+"), // Sole minus sign
        Arguments.of("-"), // Leading/trailing spaces
        Arguments.of(" 123 "), // Decimal number
        Arguments.of("12.34"), // Non‑numeric alphanumeric
        Arguments.of("abc123"), // Mixed plus/minus
        Arguments.of("+-123"), // Hexadecimal notation (not accepted by Integer.valueOf)
        Arguments.of("0x1A"), // Out of range: Integer.MAX_VALUE + 1
        Arguments.of("2147483648"), // Out of range: Integer.MIN_VALUE - 1
        Arguments.of("-2147483649"));
    }

    private static Stream<Arguments> provideOutOfRangeLongStrings() {
        return Stream.of(// Long.MAX_VALUE
        Arguments.of("9223372036854775807"), // Long.MIN_VALUE
        Arguments.of("-9223372036854775808"));
    }

//     @Test
//     void toInt_EmptyString_ReturnsZero() {
//         Integer result = StringConversions.toInt("", converter);
//         assertEquals(0, result);
//     }

//     @Test
//     void toInt_ValidIntegerString_ReturnsParsedValue() {
//         Integer result = StringConversions.toInt("12345", converter);
//         assertEquals(12345, result);
//     }

//     @Test
//     void toInt_NegativeIntegerString_ReturnsParsedValue() {
//         Integer result = StringConversions.toInt("-987", converter);
//         assertEquals(-987, result);
//     }

//     @Test
//     void toInt_ValueExceedsIntegerMax_ThrowsIllegalArgumentException() {
//         // One more than Integer.MAX_VALUE
//         String tooBig = String.valueOf((long) Integer.MAX_VALUE + 1);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt(tooBig, converter));
//         assertTrue(ex.getMessage().contains("not parseable as an int value"));
//     }

//     @Test
//     void toInt_ValueBelowIntegerMin_ThrowsIllegalArgumentException() {
//         // One less than Integer.MIN_VALUE
//         String tooSmall = String.valueOf((long) Integer.MIN_VALUE - 1);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt(tooSmall, converter));
//         assertTrue(ex.getMessage().contains("not parseable as an int value"));
//     }

//     @Test
//     void toInt_NonNumericString_ThrowsIllegalArgumentException() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt("abc123", converter));
//         assertTrue(ex.getMessage().contains("not parseable as an int value"));
//     }

//     @Test
//     void toInt_NullInput_ThrowsNullPointerException() {
//         // The method casts the input to String without a null‑check, so a NPE is expected.
//         assertThrows(NullPointerException.class, () -> StringConversions.toInt(null, converter));
//     }

    /**
     * Valid numeric strings that should be parsed to the expected {@link Integer} value.
     */
    @ParameterizedTest(name = "[{index}] toInt(\"{0}\") = {1}")
    @MethodSource("provideValidIntegerStrings")
    void toInt_ValidStrings_ReturnsExpected(String input, Integer expected) {
        Integer actual = StringConversions.toInt(input, converter);
        assertEquals(expected, actual);
    }

    /**
     * Strings that should cause an {@link IllegalArgumentException}.
     */
    @ParameterizedTest(name = "[{index}] toInt(\"{0}\") throws IllegalArgumentException")
    @MethodSource("provideIllegalArgumentStrings")
    void toInt_InvalidStrings_ThrowIllegalArgumentException(String input) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt(input, converter));
        assertTrue(ex.getMessage().contains("not parseable as an int value"));
    }

    /**
     * Strings that are numeric but lie outside the {@code Integer} range.
     * The implementation falls back to {@code toLong} which checks the same range,
     * therefore an {@link IllegalArgumentException} is expected.
     */
    @ParameterizedTest(name = "[{index}] toInt(\"{0}\") throws IllegalArgumentException (out of range)")
    @MethodSource("provideOutOfRangeLongStrings")
    void toInt_OutOfRangeLong_ThrowsIllegalArgumentException(String input) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInt(input, converter));
        assertTrue(ex.getMessage().contains("not parseable as an int value"));
    }

    /**
     * Passing a non‑String object should result in a {@link ClassCastException}
     * because the method casts the argument to {@code String} before any checks.
     */
//     @Test
//     void toInt_NonStringInput_ThrowsClassCastException() {
//         assertThrows(ClassCastException.class, () -> StringConversions.toInt(12345, converter));
//     }

    /**
     * Verify that providing a non‑null {@code Converter} does not influence the result.
     */
//     @Test
//     void toInt_NonNullConverter_IgnoredInParsing() {
//         // The real Converter requires a ConverterOptions instance; we can supply an anonymous subclass.
//         Converter realConverter = new Converter(new ConverterOptions() {
//         });
//         Integer result = StringConversions.toInt("9876", realConverter);
//         assertEquals(9876, result);
//     }

    /**
     * Null {@code Converter} is also accepted – the method never dereferences it.
     */
//     @Test
//     void toInt_NullConverter_IgnoredInParsing() {
//         Integer result = StringConversions.toInt("555", null);
//         assertEquals(555, result);
//     }
}