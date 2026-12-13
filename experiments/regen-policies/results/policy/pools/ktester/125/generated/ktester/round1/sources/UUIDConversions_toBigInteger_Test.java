package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import java.util.UUID;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
// <-- added import for Mockito
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class UUIDConversions_toBigInteger_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The method under test does not actually use the Converter,
        // but we need a non‑null instance.  Using a Mockito mock avoids
        // having to construct a real Converter (which requires ConverterOptions).
        converter = Mockito.mock(Converter.class);
    }

    /**
     * Provides a comprehensive set of inputs together with the expected
     * outcome (either a hex string that can be parsed to the expected
     * {@link BigInteger} or the exception type that should be thrown).
     */
    private static Stream<Arguments> provideToBigIntegerCases() {
        return Stream.of(// valid UUID string with hyphens
        Arguments.of("123e4567-e89b-12d3-a456-426655440000", null, "123e4567e89b12d3a456426655440000"), // valid UUID string without hyphens
        Arguments.of("123e4567e89b12d3a456426655440000", null, "123e4567e89b12d3a456426655440000"), // UUID object as input
        Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426655440000"), null, "123e4567e89b12d3a456426655440000"), // uppercase hex characters
        Arguments.of("ABCDEF12-3456-7890-ABCD-EF1234567890", null, "ABCDEF1234567890ABCDEF1234567890"), // leading zeros produce small value (result should be 1)
        Arguments.of("0000-0000-0000-0000-000000000001", null, "1"), // hex string longer than a standard UUID (33 hex digits)
        Arguments.of("FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF", null, "FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF"), // null input object
        Arguments.of(null, NullPointerException.class, null), // empty string input
        Arguments.of("", NumberFormatException.class, null), // non‑hex characters cause parsing failure
        Arguments.of("g123-4567-89ab-cdef-0123456789ab", NumberFormatException.class, null), // string with only hyphens
        Arguments.of("----", NumberFormatException.class, null), // toString returns null
        Arguments.of(new Object() {

            @Override
            public String toString() {
                return null;
            }
        }, NullPointerException.class, null), // toString throws exception
        Arguments.of(new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("toString failure");
            }
        }, IllegalStateException.class, null), // string with plus sign
        Arguments.of("+123e4567-e89b-12d3-a456-426655440000", NumberFormatException.class, null), // string with whitespace characters
        Arguments.of("123e4567 e89b 12d3 a456 426655440000", NumberFormatException.class, null));
    }

    @Test
    void toBigInteger_fromUuidString_returnsCorrectBigInteger() {
        // given
        String uuidString = "123e4567-e89b-12d3-a456-426655440000";
        String hex = uuidString.replace("-", "");
        BigInteger expected = new BigInteger(hex, 16);
        // when
        BigInteger actual = UUIDConversions.toBigInteger(uuidString, converter);
        // then
        assertEquals(expected, actual, "BigInteger conversion from UUID string is incorrect");
    }

    @Test
    void toBigInteger_fromUuidObject_returnsCorrectBigInteger() {
        // given
        String uuidString = "123e4567-e89b-12d3-a456-426655440000";
        UUID uuid = UUID.fromString(uuidString);
        String hex = uuidString.replace("-", "");
        BigInteger expected = new BigInteger(hex, 16);
        // when
        BigInteger actual = UUIDConversions.toBigInteger(uuid, converter);
        // then
        assertEquals(expected, actual, "BigInteger conversion from UUID object is incorrect");
    }

    @Test
    void toBigInteger_invalidHexString_throwsNumberFormatException() {
        // given
        String invalid = "not-a-hex-string";
        // when / then
        assertThrows(NumberFormatException.class, () -> UUIDConversions.toBigInteger(invalid, converter), "Expected NumberFormatException for non‑hex input");
    }

    @Test
    void toBigInteger_nullInput_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> UUIDConversions.toBigInteger(nullObj, converter), "Expected NullPointerException when input is null");
    }

    /**
     * Executes the matrix defined in {@link #provideToBigIntegerCases()}.
     *
     * @param from            the input object passed to {@code toBigInteger}
     * @param expectedException the exception type expected, or {@code null} if a value is expected
     * @param expectedHex     the hexadecimal representation of the expected {@link BigInteger},
     *                         ignored when an exception is expected
     */
    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("provideToBigIntegerCases")
    void toBigInteger_parameterized(Object from, Class<? extends Throwable> expectedException, String expectedHex) {
        if (expectedException != null) {
            // The method should propagate the expected exception unchanged.
            assertThrows(expectedException, () -> UUIDConversions.toBigInteger(from, null), () -> "Expected exception " + expectedException.getSimpleName() + " for input: " + from);
        } else {
            // Normal conversion – compare the actual BigInteger with the expected one.
            BigInteger actual = UUIDConversions.toBigInteger(from, null);
            BigInteger expected = new BigInteger(expectedHex, 16);
            assertEquals(expected, actual, () -> "Conversion result mismatch for input: " + from);
        }
    }
}
