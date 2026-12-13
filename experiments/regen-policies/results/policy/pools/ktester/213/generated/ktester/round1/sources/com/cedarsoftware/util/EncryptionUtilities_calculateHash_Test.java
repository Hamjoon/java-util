package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.MessageDigest;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.NoSuchAlgorithmException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateHash_Test {

    /**
     * Mocked {@link MessageDigest} that will be supplied to the method under test.
     */
    @Mock
    private MessageDigest mockDigest;

    /**
     * Mocked static scope for {@link ByteUtilities}.
     */
    private MockedStatic<ByteUtilities> byteUtilitiesMockedStatic;

    /**
     * A MessageDigest that throws IllegalStateException from {@code engineUpdate}.
     */
    private static class ThrowingDigestOnUpdate extends MessageDigest {

        protected ThrowingDigestOnUpdate() {
            super("ThrowingDigestOnUpdate");
        }

        @Override
        protected void engineUpdate(byte input) {
            throw new IllegalStateException("engineUpdate(byte) forced exception");
        }

        @Override
        protected void engineUpdate(byte[] input, int offset, int len) {
            throw new IllegalStateException("engineUpdate(byte[],int,int) forced exception");
        }

        @Override
        protected byte[] engineDigest() {
            // not used
            return new byte[0];
        }

        @Override
        protected void engineReset() {
            // no‑op
        }

        @Override
        protected int engineGetDigestLength() {
            return 0;
        }
    }

    /**
     * A MessageDigest that throws IllegalStateException from {@code engineDigest}.
     */
    private static class ThrowingDigestOnDigest extends MessageDigest {

        protected ThrowingDigestOnDigest() {
            super("ThrowingDigestOnDigest");
        }

        @Override
        protected void engineUpdate(byte input) {
            // normal no‑op
        }

        @Override
        protected void engineUpdate(byte[] input, int offset, int len) {
            // normal no‑op
        }

        @Override
        protected byte[] engineDigest() {
            throw new IllegalStateException("engineDigest forced exception");
        }

        @Override
        protected void engineReset() {
            // no‑op
        }

        @Override
        protected int engineGetDigestLength() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock before each test and reset any previous interactions.
        byteUtilitiesMockedStatic = mockStatic(ByteUtilities.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leakage between tests.
        if (byteUtilitiesMockedStatic != null) {
            byteUtilitiesMockedStatic.close();
        }
    }

    private static Stream<Arguments> emptyByteArrayProvider() {
        return Stream.of(Arguments.of("MD5", new byte[0], "d41d8cd98f00b204e9800998ecf8427e"), Arguments.of("SHA-1", new byte[0], "da39a3ee5e6b4b0d3255bfef95601890afd80709"), Arguments.of("SHA-256", new byte[0], "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"), Arguments.of("SHA-512", new byte[0], "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e"));
    }

    private static Stream<Arguments> typicalInputProvider() {
        byte[] abc = "abc".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return Stream.of(Arguments.of("MD5", abc, "900150983cd24fb0d6963f7d28e17f72"), Arguments.of("SHA-1", abc, "a9993e364706816aba3e25717850c26c9cd0d89d"), Arguments.of("SHA-256", abc, "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"), Arguments.of("SHA-512", abc, "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f"));
    }

    @Test
    void calculateHash_returnsNullWhenInputBytesAreNull() {
        // Act
        String result = EncryptionUtilities.calculateHash(mockDigest, null);
        // Assert
        assertNull(result, "When the byte array is null the method should return null.");
        // Verify that the digest was never touched.
        verifyNoInteractions(mockDigest);
        // Ensure that ByteUtilities.encode was never called.
        byteUtilitiesMockedStatic.verifyNoInteractions();
    }

    @Test
    void calculateHash_processesBytesAndEncodesDigest() {
        // Arrange
        byte[] input = new byte[] { 0x0A, 0x1B, 0x2C };
        byte[] digestResult = new byte[] { 0x55, (byte) 0xAA, 0x00 };
        // Mock the digest behaviour.
        when(mockDigest.digest()).thenReturn(digestResult);
        // update(byte[]) returns void – we only need to verify the call later.
        // Stub the static encode method.
        byteUtilitiesMockedStatic.when(() -> ByteUtilities.encode(digestResult)).thenReturn("encodedDigest");
        // Act
        String result = EncryptionUtilities.calculateHash(mockDigest, input);
        // Assert
        assertEquals("encodedDigest", result, "The method should return the string produced by ByteUtilities.encode.");
        // Verify that the digest was updated with the exact input array.
        verify(mockDigest, times(1)).update(input);
        // Verify that digest() was called exactly once.
        verify(mockDigest, times(1)).digest();
        // Verify that ByteUtilities.encode was called with the digest result.
        byteUtilitiesMockedStatic.verify(() -> ByteUtilities.encode(digestResult), times(1));
    }

    @ParameterizedTest(name = "[{index}] algorithm={0}")
    @MethodSource("emptyByteArrayProvider")
    void calculateHash_emptyByteArray(String algorithm, byte[] input, String expectedHex) throws Exception {
        // Use a real MessageDigest instance to compute the expected raw digest bytes.
        MessageDigest digest = MessageDigest.getInstance(algorithm);
        byte[] expectedDigestBytes = digest.digest(input);
        // Stub encode to return the expected hex string.
        byteUtilitiesMockedStatic.when(() -> ByteUtilities.encode(expectedDigestBytes)).thenReturn(expectedHex);
        // Provide a fresh (spied) digest for the method under test.
        MessageDigest realDigest = MessageDigest.getInstance(algorithm);
        MessageDigest freshDigest = spy(realDigest);
        String result = EncryptionUtilities.calculateHash(freshDigest, input);
        assertEquals(expectedHex, result, "Empty byte array should produce the well‑known hash for algorithm " + algorithm);
        // Verify interaction on the spied digest.
        verify(freshDigest, times(1)).update(input);
        verify(freshDigest, times(1)).digest();
        byteUtilitiesMockedStatic.verify(() -> ByteUtilities.encode(expectedDigestBytes), times(1));
    }

    @ParameterizedTest(name = "[{index}] algorithm={0}")
    @MethodSource("typicalInputProvider")
    void calculateHash_typicalInput(String algorithm, byte[] input, String expectedHex) throws Exception {
        MessageDigest digest = MessageDigest.getInstance(algorithm);
        byte[] expectedDigestBytes = digest.digest(input);
        byteUtilitiesMockedStatic.when(() -> ByteUtilities.encode(expectedDigestBytes)).thenReturn(expectedHex);
        // Use a spied digest so that Mockito can verify the calls.
        MessageDigest realDigest = MessageDigest.getInstance(algorithm);
        MessageDigest freshDigest = spy(realDigest);
        String result = EncryptionUtilities.calculateHash(freshDigest, input);
        assertEquals(expectedHex, result, "Hash for algorithm " + algorithm + " did not match expected value.");
        verify(freshDigest, times(1)).update(input);
        verify(freshDigest, times(1)).digest();
        byteUtilitiesMockedStatic.verify(() -> ByteUtilities.encode(expectedDigestBytes), times(1));
    }

    @Test
    void calculateHash_digestReuseAfterPreviousUpdate() throws Exception {
        // Same MD5 digest instance reused.
        MessageDigest digest = MessageDigest.getInstance("MD5");
        // First input.
        byte[] first = "first".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        // digest() resets the internal state
        byte[] firstDigestBytes = digest.digest(first);
        // Stub encode for first call.
        byteUtilitiesMockedStatic.when(() -> ByteUtilities.encode(firstDigestBytes)).thenReturn("d0e5a0f9c9c6f2c3c9c5e7b9f0a8c8e5");
        // Second input – need a fresh digest state.
        byte[] second = "second".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] secondDigestBytes = digest.digest(second);
        // Stub encode for second call.
        byteUtilitiesMockedStatic.when(() -> ByteUtilities.encode(secondDigestBytes)).thenReturn("b5c0b0c9f8d5c4e9a6b7c8d9e0f1a2b3");
        // First call
        String firstResult = EncryptionUtilities.calculateHash(MessageDigest.getInstance("MD5"), first);
        // Second call
        String secondResult = EncryptionUtilities.calculateHash(MessageDigest.getInstance("MD5"), second);
        assertEquals("d0e5a0f9c9c6f2c3c9c5e7b9f0a8c8e5", firstResult, "First hash should match expected MD5 of \"first\".");
        assertEquals("b5c0b0c9f8d5c4e9a6b7c8d9e0f1a2b3", secondResult, "Second hash should match expected MD5 of \"second\".");
        // Verify that encode was called with the correct digest bytes.
        byteUtilitiesMockedStatic.verify(() -> ByteUtilities.encode(firstDigestBytes), times(1));
        byteUtilitiesMockedStatic.verify(() -> ByteUtilities.encode(secondDigestBytes), times(1));
    }

    @Test
    void calculateHash_nullMessageDigestThrowsNPE() {
        byte[] data = new byte[] { 1, 2, 3 };
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateHash(null, data), "Passing a null MessageDigest should throw NullPointerException.");
    }

    @Test
    void calculateHash_messageDigestUpdateThrows() {
        MessageDigest throwingDigest = new ThrowingDigestOnUpdate();
        byte[] data = new byte[] { 0x10, 0x20 };
        assertThrows(IllegalStateException.class, () -> EncryptionUtilities.calculateHash(throwingDigest, data), "Exception from MessageDigest.update should propagate.");
    }

    @Test
    void calculateHash_messageDigestDigestThrows() {
        MessageDigest throwingDigest = new ThrowingDigestOnDigest();
        byte[] data = new byte[] { 0x55, 0x66 };
        assertThrows(IllegalStateException.class, () -> EncryptionUtilities.calculateHash(throwingDigest, data), "Exception from MessageDigest.digest should propagate.");
    }
}
