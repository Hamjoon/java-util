package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class UUIDConversions_toBigInteger_Test {

    /**
     * The Converter instance required by the method under test.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter constructor needs a ConverterOptions instance.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> nullInputProvider() {
        return Stream.of(// both arguments null
        arguments(null, null), // only 'from' is null, 'converter' may be null at this point (that's fine for the test)
        arguments(null, converter));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> invalidHexProvider() {
        return Stream.of(// contains non‑hex letters G,H,I,X,Y,Z
        arguments("GHI-1234-XYZ"));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> emptyAfterHyphenRemovalProvider() {
        return Stream.of(// three hyphens -> empty string
        arguments("---"));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> validUuidStringProvider() {
        return Stream.of(arguments("123e4567-e89b-12d3-a456-426655440000"));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> validHexWithoutHyphensProvider() {
        return Stream.of(arguments("deadbeef"));
    }

    @Test
    void toBigInteger_givenUuidStringWithHyphens_returnsCorrectBigInteger() {
        // GIVEN
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        // contains hyphens
        String uuidString = uuid.toString();
        // WHEN
        BigInteger result = UUIDConversions.toBigInteger(uuidString, converter);
        // THEN
        // The expected value is the UUID's 128‑bit integer representation.
        // Build it manually by removing hyphens and parsing as base‑16.
        String expectedHex = uuidString.replace("-", "");
        BigInteger expected = new BigInteger(expectedHex, 16);
        assertEquals(expected, result, "BigInteger conversion of UUID string is incorrect");
    }

    @Test
    void toBigInteger_givenUuidObject_returnsCorrectBigInteger() {
        // GIVEN
        UUID uuid = UUID.fromString("deadbeef-dead-beef-dead-beefdeadbeef");
        // WHEN
        BigInteger result = UUIDConversions.toBigInteger(uuid, converter);
        // THEN
        String expectedHex = uuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(expectedHex, 16);
        assertEquals(expected, result, "BigInteger conversion of UUID object is incorrect");
    }

    @Test
    void toBigInteger_givenNonUuidString_returnsParsedBigInteger() {
        // GIVEN
        // 32‑char hex (128‑bit)
        String hexString = "0123456789abcdef0123456789abcdef";
        // No hyphens, but the method will still work.
        // WHEN
        BigInteger result = UUIDConversions.toBigInteger(hexString, converter);
        // THEN
        BigInteger expected = new BigInteger(hexString, 16);
        assertEquals(expected, result);
    }

    @Test
    void toBigInteger_givenNullThrowsNPE() {
        // GIVEN
        Object nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> UUIDConversions.toBigInteger(nullObject, converter), "Calling toBigInteger with a null source should throw NPE");
    }

    /**
     * Verifies that a {@code null} source argument causes a {@link NullPointerException}.
     * The {@code converter} argument is irrelevant for this method, but we test both
     * a non‑null and a {@code null} converter to confirm that only the {@code from}
     * parameter triggers the exception.
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("nullInputProvider")
    void test_toBigInteger_nullInput(Object from, Converter conv) {
        assertThrows(NullPointerException.class, () -> UUIDConversions.toBigInteger(from, conv), "Calling toBigInteger with a null 'from' argument should throw NullPointerException");
    }

    /**
     * The input string contains characters that are not valid hexadecimal digits.
     * After hyphens are stripped, {@link BigInteger#BigInteger(String, int)} should
     * throw a {@link NumberFormatException}.
     */
    @ParameterizedTest(name = "[{index}] from=\"{0}\"")
    @MethodSource("invalidHexProvider")
    void test_toBigInteger_invalidHexCharacters(String from) {
        assertThrows(NumberFormatException.class, () -> UUIDConversions.toBigInteger(from, converter), "Invalid hex characters should cause NumberFormatException");
    }

    /**
     * Input consists solely of hyphens. After {@code replace("-", "")} the string
     * becomes empty, which the {@link BigInteger} constructor does not accept.
     */
    @ParameterizedTest(name = "[{index}] from=\"{0}\"")
    @MethodSource("emptyAfterHyphenRemovalProvider")
    void test_toBigInteger_emptyStringAfterHyphenRemoval(String from) {
        assertThrows(NumberFormatException.class, () -> UUIDConversions.toBigInteger(from, converter), "Empty string after hyphen removal should cause NumberFormatException");
    }

    /**
     * A well‑formed UUID string is converted to its 128‑bit integer representation.
     * The expected value is obtained by stripping hyphens and parsing the hex.
     */
    @ParameterizedTest(name = "[{index}] uuid=\"{0}\"")
    @MethodSource("validUuidStringProvider")
    void test_toBigInteger_validUUIDString(String uuidString) {
        // WHEN
        BigInteger result = UUIDConversions.toBigInteger(uuidString, converter);
        // THEN
        String expectedHex = uuidString.replace("-", "");
        BigInteger expected = new BigInteger(expectedHex, 16);
        assertEquals(expected, result, "Conversion of a valid UUID string should match the expected BigInteger");
    }

    /**
     * A plain hexadecimal string without hyphens should be parsed directly.
     */
    @ParameterizedTest(name = "[{index}] hex=\"{0}\"")
    @MethodSource("validHexWithoutHyphensProvider")
    void test_toBigInteger_validHexWithoutHyphens(String hex) {
        // WHEN
        BigInteger result = UUIDConversions.toBigInteger(hex, converter);
        // THEN
        BigInteger expected = new BigInteger(hex, 16);
        assertEquals(expected, result, "Conversion of a plain hex string should produce the correct BigInteger");
    }

    /**
     * The string \"0\" represents zero in hexadecimal; the method should return
     * {@link BigInteger#ZERO}.
     */
    @Test
    void test_toBigInteger_zeroValue() {
        // GIVEN
        String zero = "0";
        // WHEN
        BigInteger result = UUIDConversions.toBigInteger(zero, converter);
        // THEN
        assertEquals(BigInteger.ZERO, result, "Conversion of \"0\" should yield BigInteger.ZERO");
    }
}
