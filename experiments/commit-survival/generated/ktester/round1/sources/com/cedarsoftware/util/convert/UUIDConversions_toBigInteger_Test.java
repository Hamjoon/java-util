package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class UUIDConversions_toBigInteger_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh mock before each test.
        converter = mock(Converter.class);
    }

    private static Stream<Arguments> validConversionProvider() {
        Converter mockConverter = mock(Converter.class);
        // UUID object conversion
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        String uuidHex = uuid.toString().replace("-", "");
        BigInteger uuidBigInt = new BigInteger(uuidHex, 16);
        // UUID string with hyphens conversion
        String hyphenated = "f81d4fae-7dec-11d0-a765-00a0c91e6bf6";
        String hyphenatedHex = hyphenated.replace("-", "");
        BigInteger hyphenatedBigInt = new BigInteger(hyphenatedHex, 16);
        // UUID string without hyphens conversion
        String hyphenless = "f81d4fae7dec11d0a76500a0c91e6bf6";
        BigInteger hyphenlessBigInt = new BigInteger(hyphenless, 16);
        return Stream.of(Arguments.of("UUID object conversion", uuid, mockConverter, uuidBigInt), Arguments.of("UUID string with hyphens conversion", hyphenated, mockConverter, hyphenatedBigInt), Arguments.of("UUID hyphen‑less string conversion", hyphenless, mockConverter, hyphenlessBigInt));
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(Arguments.of("Null `from` argument should throw NullPointerException", null, null, NullPointerException.class), Arguments.of("Empty string cannot be parsed as hexadecimal", "", null, NumberFormatException.class), Arguments.of("String containing non‑hex character 'g' should throw NumberFormatException", "g12345", null, NumberFormatException.class), Arguments.of("String with surrounding whitespace after hyphen removal is invalid", " 123e4567-e89b-12d3-a456-426655440000 ", null, NumberFormatException.class), Arguments.of("String consisting solely of hyphens becomes empty and throws NumberFormatException", "---", null, NumberFormatException.class), Arguments.of("Hyphen surrounded by spaces results in a space character after removal, causing NumberFormatException", " - ", null, NumberFormatException.class), Arguments.of("Decimal point in string makes it invalid for radix‑16 parsing", "123.45", null, NumberFormatException.class), Arguments.of("Object with toString() returning null should cause NullPointerException", new Object() {

            @Override
            public String toString() {
                return null;
            }
        }, null, NullPointerException.class));
    }

    @Test
    void toBigInteger_fromUuidObject_returnsCorrectBigInteger() {
        // Given
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        String hex = uuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(hex, 16);
        // When
        BigInteger actual = UUIDConversions.toBigInteger(uuid, converter);
        // Then
        assertEquals(expected, actual, "BigInteger conversion from UUID object is incorrect");
    }

    @Test
    void toBigInteger_fromUuidString_returnsCorrectBigInteger() {
        // Given
        String uuidStr = "f81d4fae-7dec-11d0-a765-00a0c91e6bf6";
        String hex = uuidStr.replace("-", "");
        BigInteger expected = new BigInteger(hex, 16);
        // When
        BigInteger actual = UUIDConversions.toBigInteger(uuidStr, converter);
        // Then
        assertEquals(expected, actual, "BigInteger conversion from UUID string is incorrect");
    }

    @Test
    void toBigInteger_fromHyphenlessString_returnsCorrectBigInteger() {
        // Given
        // same UUID as above, hyphens removed
        String uuidStr = "f81d4fae7dec11d0a76500a0c91e6bf6";
        BigInteger expected = new BigInteger(uuidStr, 16);
        // When
        BigInteger actual = UUIDConversions.toBigInteger(uuidStr, converter);
        // Then
        assertEquals(expected, actual, "BigInteger conversion from hyphen‑less string is incorrect");
    }

    @Test
    void toBigInteger_nullInput_throwsNullPointerException() {
        // When / Then
        assertThrows(NullPointerException.class, () -> UUIDConversions.toBigInteger(null, converter), "Expected NullPointerException when source is null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toBigInteger_validConversions(String description, Object from, Converter conv, BigInteger expected) {
        BigInteger actual = UUIDConversions.toBigInteger(from, conv);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionConversionProvider")
    void toBigInteger_invalidConversions(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> UUIDConversions.toBigInteger(from, conv), description);
    }
}
