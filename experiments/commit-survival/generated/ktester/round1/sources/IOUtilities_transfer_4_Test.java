package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_4_Test {

    /**
     * Supplies test arguments for successful transfer scenarios.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the {@link InputStream} to read from</li>
     *   <li>the destination byte array</li>
     *   <li>the expected content of the destination array after the call</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulTransferProvider() {
        return Stream.of(// Case 1: InputStream provides exactly the same number of bytes as the array length.
        org.junit.jupiter.params.provider.Arguments.of(new ByteArrayInputStream(new byte[] { 1, 2, 3, 4, 5 }), new byte[5], new byte[] { 1, 2, 3, 4, 5 }), // Case 2: InputStream provides more bytes than needed; excess should be ignored.
        org.junit.jupiter.params.provider.Arguments.of(new ByteArrayInputStream(new byte[] { 9, 8, 7, 6, 5, 4, 3 }), new byte[4], new byte[] { 9, 8, 7, 6 }), // Case 3: Wrapped BufferedInputStream; should behave identically.
        org.junit.jupiter.params.provider.Arguments.of(new BufferedInputStream(new ByteArrayInputStream(new byte[] { 10, 20, 30, 40, 50 })), new byte[5], new byte[] { 10, 20, 30, 40, 50 }));
    }

    @Test
    @DisplayName("transfer reads the exact number of bytes without throwing")
    void testTransferExactRead() throws IOException {
        // GIVEN
        byte[] source = new byte[] { 10, 20, 30, 40, 50 };
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length];
        // WHEN
        IOUtilities.transfer(in, target);
        // THEN
        assertArrayEquals(source, target, "The bytes transferred should match the source bytes");
    }

    @Test
    @DisplayName("transfer throws IOException when fewer bytes are available than the buffer size")
    void testTransferInsufficientDataThrows() {
        // GIVEN
        // only 3 bytes
        byte[] source = new byte[] { 1, 2, 3 };
        InputStream in = new ByteArrayInputStream(source);
        // request 5 bytes
        byte[] buffer = new byte[5];
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(in, buffer), "Expected an IOException because not all bytes could be read");
        assertTrue(ex.getMessage().contains("Retry"), "Exception message should contain the word 'Retry'");
    }

    @ParameterizedTest(name = "[{index}] Successful transfer with {0}")
    @MethodSource("successfulTransferProvider")
    @DisplayName("Successful transfer scenarios")
    void testSuccessfulTransfers(InputStream in, byte[] target, byte[] expected) throws IOException {
        // WHEN
        IOUtilities.transfer(in, target);
        // THEN
        assertArrayEquals(expected, target, () -> "Target array should contain the expected bytes after transfer");
    }

    @Test
    @DisplayName("transfer throws NullPointerException when InputStream is null")
    void testTransferNullInputStream() {
        // GIVEN
        InputStream in = null;
        byte[] buffer = new byte[3];
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(in, buffer), "Calling transfer with a null InputStream should throw NullPointerException");
    }
}