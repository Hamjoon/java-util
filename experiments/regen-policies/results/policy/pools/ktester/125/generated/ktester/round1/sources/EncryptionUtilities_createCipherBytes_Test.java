package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_createCipherBytes_Test {

    /**
     * Provides a stream of valid arguments: key, bitsNeeded and the expected byte array.
     */
    private static Stream<Arguments> validCreateCipherBytesProvider() {
        return Stream.of(// bitsNeeded = 0 → empty array
        Arguments.of("test", 0, new byte[0]), // bitsNeeded = 8 (1 byte) → first char of MD5("test") = '0' (0x30)
        Arguments.of("test", 8, new byte[] { 0x30 }), // bitsNeeded = 12 (still 1 byte because of integer division)
        Arguments.of("test", 12, new byte[] { 0x30 }), // bitsNeeded = 20 → 2 bytes: "09"
        Arguments.of("test", 20, new byte[] { 0x30, 0x39 }), // bitsNeeded = 24 → 3 bytes: "098"
        Arguments.of("test", 24, new byte[] { 0x30, 0x39, 0x38 }), // bitsNeeded = 128 → first 16 chars of MD5("test")
        Arguments.of("test", 128, "098f6bcd4621d373".getBytes(StandardCharsets.UTF_8)), // bitsNeeded = 255 → 31 bytes (255/8 = 31) – first 31 chars of MD5("test")
        Arguments.of("test", 255, "098f6bcd4621d373cade4e832627b4".getBytes(StandardCharsets.UTF_8)), // bitsNeeded = 256 with empty key → full 32‑char MD5 of empty string
        Arguments.of("", 256, "d41d8cd98f00b204e9800998ecf8427e".getBytes(StandardCharsets.UTF_8)), // bitsNeeded = 1 → integer division yields 0 → empty array
        Arguments.of("test", 1, new byte[0]));
    }

    private static Stream<Arguments> exceptionCreateCipherBytesProvider() {
        return Stream.of(// null key → NPE
        Arguments.of(null, 8, NullPointerException.class), // negative bits that lead to a negative substring end index
        Arguments.of("test", -9, StringIndexOutOfBoundsException.class), // bits exceeding MD5 length (264 bits → 33 chars)
        Arguments.of("test", 264, StringIndexOutOfBoundsException.class));
    }

    /* --------------------------------------------------------------------- *
     *  Test: typical usage – 128 bits (16 bytes)                           *
     * --------------------------------------------------------------------- */
    @Test
    void createCipherBytes_128Bits_ReturnsFirst16BytesOfMD5() {
        // given
        String key = "mySecretPassword";
        // 16 bytes
        int bitsNeeded = 128;
        // when
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        // then
        String md5 = EncryptionUtilities.calculateMD5Hash(key.getBytes(StandardCharsets.UTF_8));
        String expectedString = md5.substring(0, bitsNeeded / 8);
        byte[] expected = expectedString.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, actual, "The returned byte array should be the first 16 bytes of the MD5 hash of the key");
    }

    /* --------------------------------------------------------------------- *
     *  Test: smaller size – 64 bits (8 bytes)                               *
     * --------------------------------------------------------------------- */
    @Test
    void createCipherBytes_64Bits_ReturnsFirst8BytesOfMD5() {
        // given
        String key = "anotherKey";
        // 8 bytes
        int bitsNeeded = 64;
        // when
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        // then
        String md5 = EncryptionUtilities.calculateMD5Hash(key.getBytes(StandardCharsets.UTF_8));
        String expectedString = md5.substring(0, bitsNeeded / 8);
        byte[] expected = expectedString.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, actual, "The returned byte array should be the first 8 bytes of the MD5 hash of the key");
    }

    /* --------------------------------------------------------------------- *
     *  Test: zero bits – should return an empty array                         *
     * --------------------------------------------------------------------- */
    @Test
    void createCipherBytes_ZeroBits_ReturnsEmptyArray() {
        // given
        String key = "anyKey";
        int bitsNeeded = 0;
        // when
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        // then
        assertEquals(0, actual.length, "Zero bits requested should result in an empty byte array");
    }

    /* --------------------------------------------------------------------- *
     *  Test: request more bits than MD5 provides – expect exception           *
     * --------------------------------------------------------------------- */
    @Test
    void createCipherBytes_TooManyBits_ThrowsStringIndexOutOfBoundsException() {
        // given
        String key = "short";
        // MD5 is only 128 bits (16 bytes)
        int bitsNeeded = 256;
        // when / then
        assertThrows(StringIndexOutOfBoundsException.class, () -> EncryptionUtilities.createCipherBytes(key, bitsNeeded), "Requesting more bits than the MD5 hash length should throw an exception");
    }

    @ParameterizedTest(name = "createCipherBytes(key=''{0}'', bitsNeeded={1}) → expected length {2}")
    @MethodSource("validCreateCipherBytesProvider")
    void createCipherBytes_ValidScenarios_ReturnsExpectedBytes(String key, int bitsNeeded, byte[] expected) {
        // when
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        // then
        assertArrayEquals(expected, actual, () -> String.format("Unexpected result for key='%s', bitsNeeded=%d", key, bitsNeeded));
    }

    @ParameterizedTest(name = "createCipherBytes(key=''{0}'', bitsNeeded={1}) throws {2}")
    @MethodSource("exceptionCreateCipherBytesProvider")
    void createCipherBytes_ExceptionScenarios_ThrowExpected(String key, int bitsNeeded, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> EncryptionUtilities.createCipherBytes(key, bitsNeeded), () -> String.format("Expected %s for key='%s', bitsNeeded=%d", expectedException.getSimpleName(), key, bitsNeeded));
    }
}
